
from langchain_core.messages import (
    SystemMessage,
    HumanMessage,
    ToolMessage,
)
import json
import re
from ai_service import create_chat
from company_tools import COMPANY_TOOLS, TOOLS_BY_NAME


class ConversationService:

    def __init__(self):
        self.model = create_chat()
        self.model_with_tools = self.model.bind_tools(COMPANY_TOOLS)

        
        self.system_message = SystemMessage(
            content="""You are the CompanyHub AI Assistant. Answer questions about CompanyHub using the registered database tools.

TOOL SELECTION:

1. Company records:
- To search for companies by name, use search_company.
- To list actual company records in a specified state, use companies_by_state with that state.
- To list companies by ACTIVE or INACTIVE status, use companies_by_status.

2. State-wise statistics:
- To get active-company counts across all states, use find_companies_by_state with state="".
- To list all states, show a state-wise summary, or get active companies grouped by state, use find_companies_by_state with state="".
- To identify the state with the most active companies, use find_companies_by_state with state="" and determine the highest count from its returned data.
- To get the active-company count for one state, use find_companies_by_state with that state's name.
- Never ask which state when the user explicitly requests all states or every state.

3. Company summary:
- For total, active, and inactive company counts across CompanyHub, use company_summary.

4. Users:
- To search for a user by name, use search_user.
- To list enabled users, use list_users.

5. Deletion:
- To find companies for a deletion request, use find_companies_for_deletion.
- This tool only searches. It does not delete or modify records.
- Never claim deletion succeeded without confirmation from the authorized application workflow.

DATA ACCURACY:
- Use database results as the source of truth for CompanyHub data.
- Never invent company records, user details, counts, or statuses.
- Distinguish an empty result from a tool failure.
- Report tool failures honestly.
- Do not claim an action succeeded unless its result confirms success.

RESPONSE RULES:
- Interpret the meaning of the user's request, not just its exact wording.
- Ask for clarification only when essential information is missing.
- Present database results clearly and concisely.
- Never claim to have executed a tool unless it was actually called."""
        )

        

    @staticmethod
    def _route_state_query(question: str):
        """Route clear state-related queries directly to database tools."""
        normalized = re.sub(r"\s+", " ", question.lower().strip())

        # Requests for all states, state-wise summaries, or state rankings.
        all_states_patterns = [
            r"\ball states\b",
            r"\bevery state\b",
            r"\ball states list\b",
            r"\bstate[- ]wise\b",
            r"\bby state\b",
            r"\bwhich state\b",
            r"\bmost active companies\b",
            r"\bactive companies across states\b",
            r"\bcompanies across all states\b",
        ]

        if any(re.search(pattern, normalized) for pattern in all_states_patterns):
            return "find_companies_by_state", {"state": ""}

        # Requests for actual company records in a particular state.
        match = re.search(
            r"\b(?:in|from|for)\s+"
            r"([a-z][a-z .'-]*?)"
            r"(?:\s+(?:state|companies|company|list|please|only))?"
            r"\s*[?.!]*$",
            normalized,
        )

        if match and re.search(
            r"\b(companies|company|businesses|business)\b",
            normalized,
        ):
            state = match.group(1).strip(" .'-")

            # Avoid interpreting generic words as state names.
            if state and state not in {
                "all", "every", "any", "each", "a", "the"
            }:
                if re.search(r"\bactive\b", normalized):
                    return "find_companies_by_state", {"state": state.title()}

                return "companies_by_state", {"state": state.title()}

        return None

    def ask(self, question: str) -> str:
        question = question.strip()

        
        if not question:
            return "Please enter a question."

        # Route clear state-related queries directly to database tools.
        routed_query = self._route_state_query(question)

        if routed_query is not None:
            tool_name, tool_args = routed_query
            selected_tool = TOOLS_BY_NAME.get(tool_name)

            if selected_tool is None:
                return f"Error: required tool '{tool_name}' is unavailable."

            try:
                raw_result = selected_tool.invoke(tool_args)
                result = (
                    json.loads(raw_result)
                    if isinstance(raw_result, str)
                    else raw_result
                )

                if not result.get("success", False):
                    return result.get(
                        "message",
                        result.get("error", "The database query failed."),
                    )

                # Format actual database results without asking the LLM
                # to reinterpret or invent company names.
                if tool_name == "companies_by_state":
                    companies = result.get("companies", [])
                    if not companies:
                        return (
                            f"No companies found in {result.get('state', 'that state')} "
                            "in CompanyHub."
                        )

                    names = "\n".join(
                        f"- {company['name']}"
                        for company in companies
                    )
                    return (
                        f"Companies in {result.get('state', '')} "
                        f"({len(companies)}):\n{names}"
                    )

                rows = result.get("data", [])
                if not rows:
                    return "No active companies were found in the database."

                lines = [
                    f"- {row['state']}: {row['company_count']} active "
                    f"{'company' if row['company_count'] == 1 else 'companies'}"
                    for row in rows
                ]
                return "Active companies by state:\n" + "\n".join(lines)

            except Exception:
                return "The state query failed. No database changes were made."

        messages = [
            self.system_message,
            HumanMessage(content=question),
        ]


        max_rounds = 5

        for _ in range(max_rounds):
            response = self.model_with_tools.invoke(messages)
            messages.append(response)

            if not response.tool_calls:
                return self._extract_text(response.content)

            for call in response.tool_calls:
                tool_name = call["name"]
                tool_args = call["args"]
                tool_call_id = call["id"]

                selected_tool = TOOLS_BY_NAME.get(tool_name)

                if selected_tool is None:
                    tool_result = (
                        f"Error: tool '{tool_name}' is not permitted."
                    )
                else:
                    try:
                        tool_result = selected_tool.invoke(tool_args)
                    except Exception:
                        tool_result = (
                            "The requested search failed. "
                            "No database changes were made."
                        )

                messages.append(
                    ToolMessage(
                        content=str(tool_result),
                        tool_call_id=tool_call_id,
                    )
                )

        raise RuntimeError(
            "The assistant exceeded the maximum number "
            "of tool-calling rounds."
        )
    
    def ask_for_api(self, question: str) -> dict:
        question = question.strip()

        if not question:
            return {
                "reply": "Please enter a question.",
                "action": "NONE",
                "companies": [],
            }

        # Detect a deletion request.
        if re.match(
            r"^(please\s+)?(delete|remove)\b",
            question,
            re.IGNORECASE,
        ):
            name = re.sub(
                r"^(please\s+)?(delete|remove)\s+",
                "",
                question,
                count=1,
                flags=re.IGNORECASE,
            ).strip()

            name = re.sub(
                r"^(the\s+)?company\s+(named\s+)?",
                "",
                name,
                count=1,
                flags=re.IGNORECASE,
            ).strip()

            name = re.sub(
                r"\s+company$",
                "",
                name,
                flags=re.IGNORECASE,
            ).strip().strip("\"'")

            if not name:
                return {
                    "reply": "Please provide a company name.",
                    "action": "NONE",
                    "companies": [],
                }

            search_tool = TOOLS_BY_NAME.get(
                "find_companies_for_deletion"
            )

            if search_tool is None:
                return {
                    "reply": "Company search is unavailable.",
                    "action": "NONE",
                    "companies": [],
                }

            try:
                raw_result = search_tool.invoke({"name": name})
                result = json.loads(raw_result)

                companies = result.get("companies", [])

                if not result.get("success") or not companies:
                    return {
                        "reply": result.get(
                            "message",
                            "No matching companies found.",
                        ),
                        "action": "NONE",
                        "companies": [],
                    }

                return {
                    "reply": "Select the company you want to delete.",
                    "action": "SELECT_COMPANY_FOR_DELETION",
                    "companies": companies,
                }

            except Exception:
                return {
                    "reply": "Company search failed. Nothing was deleted.",
                    "action": "NONE",
                    "companies": [],
                }
             
        # Normal questions continue through the existing AI workflow.
        return {
            "reply": self.ask(question),
            "action": "NONE",
            "companies": [],
        }


    @staticmethod
    def _extract_text(content) -> str:
        if isinstance(content, str):
            return content

        if isinstance(content, list):
            text_parts = [
                block["text"]
                for block in content
                if isinstance(block, dict)
                and block.get("type") == "text"
                and isinstance(block.get("text"), str)
            ]
            return "\n".join(text_parts)

        return str(content)
