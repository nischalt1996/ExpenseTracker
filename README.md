Expense Tracker Application (Python & Java)
This is a command-line application to track daily expenses in a simple and organized way.
You can enter your expenditure, categorize them and also view them in a clear format

Features
* Add expenses with date, amount, category, and description
* List all saved expenses
* Filter by category
* Filter by date range
* Show summary by category
* Show total expenditure
* Save expense records so they are available next time
* Exit safely using Q

Project Structure
project-root/

    - RP_Python/
        - main.py
        - expense.py
        - expense_manager.py
        - storage.py
        - data.json (auto-created after running the project)

    - RP_Java/
        -src/com/example/expense/
            - Main.java
            - Expense.java
            - ExpenseManager.java
            - FileHandler.java
        ─ data.csv (auto-created after running the project)

For both Projects, download the project from the provided GitHub link and go to the directory where the project is downloaded.
GitHub Link: (Link will be provide)

How to Run — Python Version

Requirements
Python 3.10 or newer
No extra libraries needed

Steps to run:
    cd RP_Python
    python3 main.py

When you add your first expense, data.json will be created automatically.


How to Run — Java Version

Requirements
Java 17 or newer (because of modern switch/text block usage)

Steps to compile and run:
In VS Code, Main.java filed can be run directly by clicking the run button. 

In terminal, go to the project directory:
cd RP_Java
javac -d out $(find src -name "*.java")
java -cp out com.example.expense.Main

When you add your first expense, data.csv will be created automatically.

Controls
Enter 1–7 to select a feature
Enter Q to quit the program any time
After each operation, the app will ask if you want to continue

Data Persistence

Version	        File Type	        Created When?
-------------------------------------------------------------
Python	        JSON (data.json)	After first expense added
Java	        CSV (data.csv)	    After first expense added
-------------------------------------------------------------

Both files store saved expenses so they remain available for future program runs.
