
import os

import mysql.connector
from dotenv import load_dotenv

load_dotenv()


def get_db_connection():
    required_settings = [
        "DB_HOST",
        "DB_PORT",
        "DB_NAME",
        "DB_USER",
        "DB_PASSWORD",
    ]

    missing = [
        key for key in required_settings
        if not os.getenv(key)
    ]

    if missing:
        raise RuntimeError(
            f"Missing database settings in .env: {', '.join(missing)}"
        )

    return mysql.connector.connect(
        host=os.environ["DB_HOST"],
        port=int(os.environ["DB_PORT"]),
        database=os.environ["DB_NAME"],
        user=os.environ["DB_USER"],
        password=os.environ["DB_PASSWORD"],
        connection_timeout=5,
    )


def get_company_summary():
    sql = """
        SELECT
            COUNT(*) AS total_companies,
            COALESCE(
                SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END),
                0
            ) AS active_companies,
            COALESCE(
                SUM(CASE WHEN status = 'INACTIVE' THEN 1 ELSE 0 END),
                0
            ) AS inactive_companies
        FROM companies
        WHERE is_deleted = 0
    """

    connection = get_db_connection()

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql)
        return cursor.fetchone()
    finally:
        cursor.close()
        connection.close()

def search_companies(name):
    sql = """
        SELECT
            id,
            name,
            legal_name,
            gstin,
            state,
            status
        FROM companies
        WHERE is_deleted = 0
          AND name LIKE %s
        ORDER BY name
        LIMIT 10
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql, (f"%{name}%",))
        return cursor.fetchall()
    finally:
        if cursor is not None:
            cursor.close()
        connection.close()


def get_companies_by_status(status):
    status = status.strip().upper()

    # Allow only the statuses our application supports.
    if status not in {"ACTIVE", "INACTIVE"}:
        raise ValueError("Status must be ACTIVE or INACTIVE")

    sql = """
        SELECT
            id,
            name,
            legal_name,
            gstin,
            state,
            status
        FROM companies
        WHERE is_deleted = 0
          AND UPPER(status) = %s
        ORDER BY name
        LIMIT 50
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql, (status,))
        return cursor.fetchall()
    finally:
        if cursor is not None:
            cursor.close()
        connection.close()

def search_user(name:str):
    name=name.strip()
    sql = """
            SELECT
                id,
                name,
               email
               
            FROM users
            WHERE enabled = true
              AND name LIKE %s
            ORDER BY name
            LIMIT 10
        """
    connection = get_db_connection()
    cursor = None
    try:
            cursor = connection.cursor(dictionary=True)
            cursor.execute(sql, (f"%{name}%",))
            return cursor.fetchall()
    finally:
            if cursor is not None:
                cursor.close()
            connection.close()





def delete_company(company_id: int):
    """Soft-delete a company by its ID."""

    if (
        isinstance(company_id, bool)
        or not isinstance(company_id, int)
        or company_id <= 0
    ):
        raise ValueError("A valid positive company ID is required.")

    sql = """
        UPDATE companies
        SET is_deleted = 1
        WHERE id = %s
          AND is_deleted = 0
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor()
        cursor.execute(sql, (company_id,))

        if cursor.rowcount != 1:
            connection.rollback()
            return {
                "success": False,
                "message": "Company not found or already deleted."
            }

        connection.commit()

        return {
            "success": True,
            "company_id": company_id,
            "message": "Company marked as deleted."
        }

    except Exception:
        connection.rollback()
        raise

    finally:
        if cursor is not None:
            cursor.close()
        connection.close()

def get_company_by_state(state: str):
    """Return non-deleted companies in a specific state."""

    if not isinstance(state, str) or not state.strip():
        raise ValueError("A valid state name is required.")

    sql = """
        SELECT
            id, name, legal_name, gstin, state, status
        FROM companies
        WHERE is_deleted = 0
          AND LOWER(TRIM(state)) = LOWER(TRIM(%s))
        ORDER BY name
        LIMIT 100
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql, (state.strip(),))
        return cursor.fetchall()
    finally:
        if cursor is not None:
            cursor.close()
        connection.close()

def get_companies_by_state(
    state: str | None = None,
    status: str = "ACTIVE"
):
    """Return company counts by state, ordered from highest to lowest."""

    status = status.strip().upper()

    if status not in {"ACTIVE", "INACTIVE"}:
        raise ValueError("Status must be ACTIVE or INACTIVE")

    sql = """
        SELECT
            COALESCE(NULLIF(TRIM(state), ''), 'Unknown') AS state,
            COUNT(*) AS company_count
        FROM companies
        WHERE is_deleted = 0
          AND UPPER(status) = %s
    """

    params = [status]

    if state and state.strip():
        sql += " AND LOWER(TRIM(state)) = LOWER(TRIM(%s))"
        params.append(state.strip())

    sql += """
        GROUP BY COALESCE(NULLIF(TRIM(state), ''), 'Unknown')
        ORDER BY company_count DESC, state ASC
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql, tuple(params))
        return cursor.fetchall()
    finally:
        if cursor is not None:
            cursor.close()
        connection.close()

def get_all_users():
    """Return all enabled users with non-sensitive fields."""

    sql = """
        SELECT
            id,
            name,
            email
        FROM users
        WHERE enabled = TRUE
        ORDER BY name
    """

    connection = get_db_connection()
    cursor = None

    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute(sql)
        return cursor.fetchall()
    finally:
        if cursor is not None:
            cursor.close()
        connection.close()



     


