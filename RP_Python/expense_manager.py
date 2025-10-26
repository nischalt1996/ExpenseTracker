# expense_manager.py
# Controls adding, listing, filtering, and calculating totals for expenses

from datetime import datetime
from typing import List, Dict
from expense import Expense, DATE_FORMAT
from storage import load_expenses, save_expenses


class ExpenseManager:

    # Load previously saved JSON data into memory
    def __init__(self):
        self.expenses: List[Expense] = load_expenses()

    # Adds a new expense & saves to JSON
    def add_expense(self, date_str: str, amount: float, category: str, description: str) -> Expense:
        date = datetime.strptime(date_str, DATE_FORMAT)
        expense = Expense(date, amount, category.strip(), description.strip())
        self.expenses.append(expense)
        save_expenses(self.expenses)
        return expense

    # Lists all expenses sorted by date
    def list_expenses(self) -> List[Expense]:
        return sorted(self.expenses, key=lambda e: e.date)

    # Filters by matching category
    def filter_by_category(self, category: str) -> List[Expense]:
        c = category.lower().strip()
        return [e for e in self.expenses if e.category.lower() == c]

    # Filters by date range (supports blanks like Java version)
    def filter_by_date_range(self, start: str | None, end: str | None) -> List[Expense]:
        s = datetime.strptime(start, DATE_FORMAT) if start else None
        e = datetime.strptime(end, DATE_FORMAT) if end else None
        
        def in_range(exp: Expense):
            return (s is None or exp.date >= s) and (e is None or exp.date <= e)

        return [exp for exp in self.expenses if in_range(exp)]

    # Summarize spending by category
    def summary_by_category(self) -> Dict[str, float]:
        summary: Dict[str, float] = {}
        for exp in self.expenses:
            summary[exp.category] = summary.get(exp.category, 0.0) + exp.amount
        return dict(sorted(summary.items(), key=lambda x: x[1], reverse=True))

    # Total spending
    def total(self) -> float:
        return sum(exp.amount for exp in self.expenses)
