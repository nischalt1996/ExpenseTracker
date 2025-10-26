package com.example.expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

//model class that represents each expense entry
public class Expense {

    //date formatting pattern used throughout the program (MM-DD-YY)
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd-yy");

    //expense details stored as properties
    private LocalDate date;
    private BigDecimal amount;
    private String category;
    private String description;

    //constructor to initialize a new expense record
    public Expense(LocalDate date, BigDecimal amount, String category, String description) {
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    //getter methods to access private fields safely
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }

    //converts an expense object into a CSV formatted string for saving to file
    public String toCsv() {
        //replace quotes to avoid breaking CSV format
        String safeDesc = description.replace("\"", "\"\"");
        String safeCat  = category.replace("\"", "\"\"");

        return String.join(",",
                date.format(FMT),
                amount.toPlainString(),   //store exact value without scientific notation
                "\"" + safeCat + "\"",
                "\"" + safeDesc + "\"");
    }

    //creates an Expense object back from a CSV line when loading from file
    public static Expense fromCsv(String line) {
        //CSV expects: date,amount,"category","description"

        //extract date and amount first by locating commas
        int first = line.indexOf(',');
        int second = line.indexOf(',', first + 1);

        String dateStr = line.substring(0, first);
        String amountStr = line.substring(first + 1, second);

        //get remaining text for category + description
        String rest = line.substring(second + 1).trim();

        //extract category which is wrapped in quotes
        int q1 = rest.indexOf('"');
        int q2 = rest.indexOf('"', q1 + 1);
        String cat = rest.substring(q1 + 1, q2).replace("\"\"", "\"");

        //move past the comma after category to reach description
        String afterCat = rest.substring(q2 + 2);

        //extract description wrapped in quotes
        int q3 = afterCat.indexOf('"');
        int q4 = afterCat.lastIndexOf('"');
        String desc = afterCat.substring(q3 + 1, q4).replace("\"\"", "\"");

        //return new Expense using parsed values
        return new Expense(
                LocalDate.parse(dateStr, FMT),
                new BigDecimal(amountStr),
                cat,
                desc
        );
    }

    //display expense nicely formatted when printing in the menu
    @Override
    public String toString() {
        return date.format(FMT) + " | $" + amount + " | " + category + " | " + description;
    }
}
