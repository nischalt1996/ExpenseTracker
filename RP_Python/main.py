# main.py
# Main menu loop to interact with the expense tracker

from expense_manager import ExpenseManager
from expense import DATE_FORMAT

# Menu for the user to choose actions
MENU = f"""
==== Your Personal Expense Tracker ===========
1. Add an Expense
2. List all Expenses
3. Filter by Category
4. Filter by Date Range (MM-DD-YY to MM-DD-YY)
5. Summary by Category
6. Total Expenditure
==============================================

Enter a choice (1-6) or Q to exit: """

# Ask user if they want to continue program usage
def ask_continue():
    while True:
        ans = input("\nDo you want to continue? (Y/N): ").strip()
        if ans.lower() == "y":
            return True
        if ans.lower() == "n":
            return False
        print("Invalid choice! Please enter Y or N:")


def main():
    manager = ExpenseManager()

    while True:
        choice = input(MENU).strip()

        if choice.lower() == "q":
            print("\nThank you for using the Expense Tracker! Have a great day!\n")
            break

        try:
            if choice == "1":
                print("\n--- Add an Expense ---")
                d = input("Date (MM-DD-YY): ").strip()
                amt = float(input("Amount (in $): ").strip())
                cat = input("Category: ").strip()
                desc = input("Description: ").strip()
                exp = manager.add_expense(d, amt, cat, desc)
                print("\nAdded Expense!\n" + str(exp))

            elif choice == "2":
                print("\n--- All Expenses ---")
                for exp in manager.list_expenses():
                    print(exp)

            elif choice == "3":
                print("\n--- Filter by Category ---")
                cat = input("Enter Category: ").strip()
                result = manager.filter_by_category(cat)
                for exp in result:
                    print(exp)
                print(f"\n{len(result)} record(s) found!")

            elif choice == "4":
                print("\n--- Filter by Date Range ---")
                start = input("Enter Start date (blank for none): ").strip() or None
                end = input("Enter End date (blank for none): ").strip() or None
                result = manager.filter_by_date_range(start, end)
                for exp in result:
                    print(exp)
                print(f"\n{len(result)} record(s) found!")

            elif choice == "5":
                print("\n--- Summary by Category ---")
                summary = manager.summary_by_category()
                for k, v in summary.items():
                    print(f"{k}: ${v:,.2f}")

            elif choice == "6":
                print("\n--- Total Expenditure ---")
                print(f"Total: ${manager.total():,.2f}")

            else:
                print("\nInvalid choice! Enter 1-6 or Q to quit.")

        except Exception as ex:
            print("\nError:", ex)

        if not ask_continue():
            print("\nThank you for using the Expense Tracker! Have a great day!\n")
            break


if __name__ == "__main__":
    main()
