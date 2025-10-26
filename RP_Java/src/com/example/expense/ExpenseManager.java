package com.example.expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

//class used to store and manage all expense-related operations
public class ExpenseManager {

    //list that keeps all expense records in memory
    private final List<Expense> expenses;

    //fileHandler to load and save expenses to CSV file
    private final FileHandler fileHandler;

    //constructor loads previously saved expenses when program starts
    public ExpenseManager(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.expenses = new ArrayList<>(fileHandler.load());
    }

    //method to add a new expense into the list and save it to the file
    public Expense add(LocalDate date, BigDecimal amount, String category, String description) {
        Expense e = new Expense(date, amount, category.trim(), description.trim());
        expenses.add(e);

        //save changes to CSV file in the background
        fileHandler.saveAsync(expenses);
        return e;
    }

    //method to list all expenses sorted by date (earliest first)
    public List<Expense> listAll() {
        return expenses.stream()
                .sorted(Comparator.comparing(Expense::getDate))
                .collect(Collectors.toList());
    }

    //method to filter expenses by a specific category
    public List<Expense> filterByCategory(String category) {
        String c = category.toLowerCase(Locale.ROOT).trim();

        return expenses.stream()
                .filter(e -> e.getCategory().toLowerCase(Locale.ROOT).equals(c))
                .sorted(Comparator.comparing(Expense::getDate))
                .collect(Collectors.toList());
    }

    //method to filter expenses by a date range
    //if start or end is null → treat them as open range
    public List<Expense> filterByDateRange(LocalDate start, LocalDate end) {
        return expenses.stream()
                .filter(e -> (start == null || !e.getDate().isBefore(start)) &&
                             (end == null || !e.getDate().isAfter(end)))
                .sorted(Comparator.comparing(Expense::getDate))
                .collect(Collectors.toList());
    }

    //method to calculate total spending for each category
    public Map<String, BigDecimal> summaryByCategory() {
        Map<String, BigDecimal> m = new HashMap<>();

        //add and group amount values by category
        for (Expense e : expenses) {
            m.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        }

        //sort categories in descending order of spending
        return m.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey, 
                        Map.Entry::getValue,
                        (x, y) -> x, 
                        LinkedHashMap::new));
    }

    //method to get total expenses amount of everything combined
    public BigDecimal total() {
        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    //when application closes → safely stop file saving thread
    public void shutdown() {
        fileHandler.shutdown();
    }
}
