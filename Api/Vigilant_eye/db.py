# # Vigilant_eye/db.py
# from pydoc import text
#
# from flask import Flask
# from flask_sqlalchemy import SQLAlchemy
# from sqlalchemy.engine import URL
#
# app = Flask(__name__)
#
# connection_url = URL.create(
#     "mssql+pyodbc",
#     username="sa",
#     password="123",
#     host="localhost\SQLEXPRESS",
#     database="VIGILANT_EYE",
#     query={
#         "driver": "ODBC Driver 17 for SQL Server",
#         "Encrypt": "no",
#         "TrustServerCertificate": "yes"
#     }
# )
#
# app.config["SQLALCHEMY_DATABASE_URI"] = connection_url
# app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False
#
# db = SQLAlchemy(app)
#
#
# # ✅ Connection check function
# def check_db_connection():
#     try:
#         with app.app_context():
#             db.session.execute(text)
#             print("✅ Database Connected Successfully!")
#     except Exception as e:
#         print("❌ Database Connection Failed!")
#         print("Error:", e)
#
# # Call the function
# check_db_connection()

from flask import Flask
from flask_sqlalchemy import SQLAlchemy
from sqlalchemy.engine import URL
from sqlalchemy import text

app = Flask(__name__)

connection_url = URL.create(
    "mssql+pyodbc",
    host="localhost\\SQLEXPRESS",
    database="VIGILANT_EYE",
    query={
        "driver": "ODBC Driver 17 for SQL Server",
        "trusted_connection": "yes",
        "TrustServerCertificate": "yes"
    }
)

app.config["SQLALCHEMY_DATABASE_URI"] = connection_url
app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False

db = SQLAlchemy(app)

# ==========================
# DB CONNECTION TEST
# ==========================
def check_db_connection():

    try:

        with app.app_context():

            db.session.execute(
                text("SELECT 1")
            )

            print("✅ Database Connected Successfully!")

    except Exception as e:

        print("❌ Database Connection Failed!")
        print("ERROR:", e)

check_db_connection()