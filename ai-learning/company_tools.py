import json

from langchain_core.tools import tool

from database_service import (
    get_company_summary,
    search_companies,
    get_companies_by_status,
    search_user as db_search_users,
    get_all_users,
    get_companies_by_state,
    get_company_by_state,
)


@tool
def company_summary() -> str:
    """Get the current total, active, and inactive company counts in CompanyHub."""
    try:
        result = get_company_summary()
        return json.dumps(result, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "error": "Unable to retrieve the company summary.",
        })


@tool
def search_company(name: str) -> str:
    """Search for non-deleted CompanyHub companies by company name."""
    if not isinstance(name, str) or not name.strip():
        return json.dumps({
            "success": False,
            "error": "A valid company name is required.",
        })

    try:
        result = search_companies(name.strip())
        return json.dumps({
            "success": True,
            "data": result,
            "count": len(result),
        }, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "error": "Company search failed. No result is available.",
        })


@tool
def companies_by_status(status: str) -> str:
    """List non-deleted CompanyHub companies with status ACTIVE or INACTIVE."""
    try:
        result = get_companies_by_status(status.strip())
        return json.dumps(result, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "error": "Unable to retrieve companies by status.",
        })


@tool
def search_user(name: str) -> str:
    """Search enabled CompanyHub users by their name."""
    if not isinstance(name, str) or not name.strip():
        return json.dumps({
            "success": False,
            "message": "Please provide a user name to search for.",
        })

    try:
        result = db_search_users(name.strip())
        return json.dumps(result, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "error": "User search failed.",
        })


@tool
def list_users() -> str:
    """List all enabled CompanyHub users, returning their IDs, names, and emails."""
    try:
        users = get_all_users()
        return json.dumps({
            "success": True,
            "count": len(users),
            "users": users,
        }, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "error": "Unable to retrieve CompanyHub users.",
            "users": [],
        })


@tool
def find_companies_for_deletion(name: str) -> str:
    """Search for companies the user may want to delete. This tool only searches and never deletes or modifies a company."""
    if not isinstance(name, str) or not name.strip():
        return json.dumps({
            "success": False,
            "message": "Please provide a company name to search.",
            "companies": [],
        })

    try:
        results = search_companies(name.strip())
        return json.dumps({
            "success": True,
            "message": (
                "Matching companies found. No deletion has occurred."
                if results
                else "No matching companies found."
            ),
            "count": len(results),
            "companies": results,
        }, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "message": "Company search failed. No company was deleted.",
            "companies": [],
        })


@tool
def companies_by_state(state: str) -> str:
    """List actual non-deleted CompanyHub companies in a specified state , such as Karnataka."""
    if not isinstance(state, str) or not state.strip():
        return json.dumps({
            "success": False,
            "message": "Please provide a state name.",
            "companies": [],
        })

    try:
        companies = get_company_by_state(state.strip())

        return json.dumps({
            "success": True,
            "state": state.strip(),
            "count": len(companies),
            "companies": companies,
            "message": (
                "Companies retrieved successfully."
                if companies
                else "No companies found for this state in CompanyHub."
            ),
        }, default=str)
    except Exception:
        return json.dumps({
            "success": False,
            "message": "Company search failed. No records were returned.",
            "companies": [],
        })


@tool
def find_companies_by_state(state: str = "") -> str:
    """Analyze active CompanyHub companies by state. Use an empty state to find the state with the most active companies, or provide a state name to get its active-company count."""
    try:
        state = state.strip() if isinstance(state, str) else ""

        rows = get_companies_by_state(
            state=state or None,
            status="ACTIVE",
        )

        if state:
            count = rows[0]["company_count"] if rows else 0

            return json.dumps({
                "success": True,
                "state": state,
                "active_company_count": count,
                "data": rows,
            }, default=str)

        return json.dumps({
            "success": True,
            "top_state": rows[0] if rows else None,
            "state_count": len(rows),
            "data": rows,
        }, default=str)

    except Exception:
        return json.dumps({
            "success": False,
            "error": "Failed to retrieve active company counts by state.",
        })


# Register every tool exactly once.
COMPANY_TOOLS = [
    company_summary,
    search_company,
    companies_by_status,
    search_user,
    list_users,
    find_companies_for_deletion,
    companies_by_state,
    find_companies_by_state,
]

TOOLS_BY_NAME = {
    selected_tool.name: selected_tool
    for selected_tool in COMPANY_TOOLS
}
