
import json

from langchain_core.tools import tool

from database_service import (
    get_company_summary,
    search_companies,
    get_companies_by_status,
    search_user as db_search_users,
)


@tool
def company_summary() -> str:
    """Get the current total, active, and inactive company counts in CompanyHub."""
    result = get_company_summary()
    return json.dumps(result, default=str)


@tool
def search_company(name: str) -> str:
    """Search for non-deleted CompanyHub companies by name."""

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
    result = get_companies_by_status(status)
    return json.dumps(result, default=str)


@tool
def search_user(name: str) -> str:
    """Search enabled CompanyHub users by their name."""

    if not isinstance(name, str) or not name.strip():
        return "Please provide a user name to search for."

    result = db_search_users(name.strip())
    return json.dumps(result, default=str)


@tool
def find_companies_for_deletion(name: str) -> str:
    """Search for companies that the user may want to delete.
    This tool only searches; it never deletes or modifies a company.
    """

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

def find_companies_by_state(name:str)->str:
    {
        
    }


COMPANY_TOOLS = [

    company_summary,
    search_company,
    companies_by_status,
    search_user,
    find_companies_for_deletion,
]

TOOLS_BY_NAME = {
    selected_tool.name: selected_tool
    for selected_tool in COMPANY_TOOLS
}
