#!/usr/bin/env python3

import os
import sys

import mysql.connector
import pandas as pd


def require_environment(name):
    value = os.getenv(name)
    if not value:
        raise RuntimeError(
            "{} is required. Set it in the environment before running reports.".format(
                name
            )
        )
    return value


def generate_reports():
    connection = mysql.connector.connect(
        host=os.getenv("DB_HOST", "127.0.0.1"),
        port=int(os.getenv("DB_PORT", "3307")),
        database=os.getenv("DB_NAME", "flowsuite_db"),
        user=require_environment("DB_USER"),
        password=require_environment("DB_PASSWORD"),
    )

    queries = {
        "projects": """
            SELECT organization_id, name, status, priority, progress, due_date
            FROM projects
        """,
        "tasks": """
            SELECT organization_id, title, status, priority, due_date
            FROM tasks
        """,
        "customers": """
            SELECT organization_id, name, company_name, status
            FROM customers
        """,
    }

    try:
        output_directory = os.getenv("REPORT_OUTPUT_DIR", os.getcwd())
        os.makedirs(output_directory, exist_ok=True)

        for name, query in queries.items():
            frame = pd.read_sql(query, connection)
            output_path = os.path.join(output_directory, "{}_report.csv".format(name))
            frame.to_csv(output_path, index=False)
            print("Created {}".format(output_path))
    finally:
        connection.close()


if __name__ == "__main__":
    try:
        generate_reports()
    except (RuntimeError, mysql.connector.Error, ValueError) as error:
        print("Report generation failed: {}".format(error), file=sys.stderr)
        sys.exit(1)
