# expense.py
# Model class that represents each expense entry

from dataclasses import dataclass
from datetime import datetime
from typing import Dict, Any

# Date formatting pattern used throughout the Python version (MM-DD-YY)
DATE_FORMAT = "%m-%d-%y"

@dataclass
class Expense:
    # Expense details stored as properties
    date: datetime
    amount: float
    category: str
    description: str

    # Converts an expense into a dictionary for JSON storage
    def to_dict(self) -> Dict[str, Any]:
        return {
            "date": self.date.strftime(DATE_FORMAT),
            "amount": self.amount,
            "category": self.category,
            "description": self.description
        }

    # Converts JSON dictionary back to an Expense object
    @staticmethod
    def from_dict(data: Dict[str, Any]) -> "Expense":
        return Expense(
            date=datetime.strptime(data["date"], DATE_FORMAT),
            amount=float(data["amount"]),
            category=data["category"],
            description=data["description"]
        )

    # Display expense nicely formatted in the menu
    def __str__(self):
        return f"{self.date.strftime(DATE_FORMAT)} | ${self.amount:,.2f} | {self.category} | {self.description}"
