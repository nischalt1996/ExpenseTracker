# storage.py
# Handles reading and writing JSON data so expenses remain saved

import json
from pathlib import Path
from typing import List, Dict, Any
from expense import Expense

# JSON file always stored inside the python_version folder
DATA_FILE = Path(__file__).resolve().parent / "data.json"


# Load saved expenses from JSON file when program starts
def load_expenses() -> List[Expense]:
    if not DATA_FILE.exists():
        return []
    try:
        data = json.loads(DATA_FILE.read_text())
        return [Expense.from_dict(item) for item in data]
    except Exception:
        return []


# Save expenses back into JSON after an update
def save_expenses(expenses: List[Expense]) -> None:
    serialized: List[Dict[str, Any]] = [e.to_dict() for e in expenses]
    DATA_FILE.write_text(json.dumps(serialized, indent=2))
