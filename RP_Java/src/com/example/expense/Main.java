package com.example.expense;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


public class Main {
    private static final Scanner SC = new Scanner(System.in);

    //User menu
    private static String menu() {
        return """

               ==== Your Personal Expense Tracker ===========
               1. Add an Expense
               2. List all Expenses
               3. Filter by Category
               4. Filter by Date Range (MM-DD-YY to MM-DD-YY)
               5. Summary by Category
               6. Total Expenditure
               7. Quick Self-Testing
               ==============================================

               Enter a choice (1-7) or Q to exit:  """;
    }

    //List to hold the values and print it
    private static void printList(List<Expense> list) {
        for (Expense e : list) System.out.println(e);
        System.out.println("\n" + list.size() + " record(s) found!");
    }

    //asking the user if they want to continue using the program
    private static boolean askToContinue() {
        while (true) {
            System.out.println("\n");
            System.out.print("Do you want to continue? (Y/N): ");
            String ans = SC.nextLine().trim();
            if (ans.equalsIgnoreCase("Y")) return true;
            if (ans.equalsIgnoreCase("N")) return false;
            System.out.println("Invalid choice! Please enter Y or N:");
        }
    }

    //main class
    public static void main(String[] args) {
        //filehandler to handle the data entered
        FileHandler filehandler = new FileHandler(Paths.get("RP_Java", "data.csv"));
        ExpenseManager manager = new ExpenseManager(filehandler);

        //loop with all the necessary logics
        while (true) {
            System.out.print(menu());
            String choice = SC.nextLine().trim();

            //if case for the user to continue using the app or not
            if (choice.equalsIgnoreCase("Q")) {
                manager.shutdown();
                System.out.println("\n");
                System.out.println("Thank you for using the Expense Tracker! Have a great day!");
                break;
            }

            try {
                switch (choice) {
                    //to enter the expense data
                    case "1" -> {
                        System.out.println("\n");
                        System.out.print("Date (MM-DD-YY): ");
                        var d = LocalDate.parse(SC.nextLine().trim(), Expense.FMT);
                        System.out.print("Amount (in $): ");
                        var amt = new BigDecimal(SC.nextLine().trim());
                        System.out.print("Category: ");
                        var cat = SC.nextLine().trim();
                        System.out.print("Description: ");
                        var desc = SC.nextLine().trim();
                        var e = manager.add(d, amt, cat, desc);
                        System.out.println("\n"+ "Added Expense!" + "\n" + e);
                    }
                    
                    //prints all the data entered in a list format
                    case "2" -> {
                    //System.out.println("\n");
                    printList(manager.listAll());
                    }
                    
                    //Categorize the list according to the category entered by the user
                    case "3" -> {
                        System.out.println("\n");
                        System.out.print("Enter a Category: ");
                        var cat = SC.nextLine().trim();
                        printList(manager.filterByCategory(cat));
                        //System.out.println("\n");
                    }
                    
                    //prints expenses by date range
                    case "4" -> {
                        System.out.println("\n");
                        System.out.print("Enter Start date (blank for none): ");
                        String s = SC.nextLine().trim();
                        System.out.print("Enter End date (blank for none): ");
                        String e = SC.nextLine().trim();
                        var start = s.isEmpty() ? null : LocalDate.parse(s, Expense.FMT);
                        var end = e.isEmpty() ? null : LocalDate.parse(e, Expense.FMT);
                        printList(manager.filterByDateRange(start, end));
                        //System.out.println("\n");
                    }
                    
                    //lists every category and their expenses
                    case "5" -> {
                        System.out.println("\n");
                        Map<String, BigDecimal> m = manager.summaryByCategory();
                        m.forEach((k, v) -> System.out.println(k + ": $" + v));
                    }
                    
                    //prints the total expenditure
                    case "6" -> System.out.println("\n" + "Total: $" + manager.total());
                    
                    //self test, which basically enters a dummy object in the json 
                    case "7" -> {
                        var before = manager.listAll().size();
                        manager.add(LocalDate.parse("01-01-25", Expense.FMT),
                                new BigDecimal("12.45"),
                                "Test",
                                "Test");
                        var after = manager.listAll().size();
                        System.out.println((after == before + 1) ? "Self-test passed." : "Self-test failed.");
                    }
                    //if the user enters a number not in range, asing user for a correct choice
                    default -> System.out.println("Invalid choice! Enter 1-7 or Q to quit." + "\n");
                }
            } catch (DateTimeParseException dt) {
                //prints exception when the date entered is invalid
                System.out.println("Invalid date format. Use MM-DD-YY.");
                System.out.println("\n");
            } catch (NumberFormatException nf) {
                //prints exception when the amount entered is invalid
                System.out.println("Invalid amount entered.");
                System.out.println("\n");
            } catch (Exception ex) {
                //other errors
                System.out.println("Error: " + ex.getMessage());
                System.out.println("\n");
            }

            //asking the user to continue using the program
            if (!askToContinue()) {
                manager.shutdown();
                System.out.println("Thank you for using the Expense Tracker! Have a great day!");
                System.out.println("\n");
                break;
            }
        }
    }
}
