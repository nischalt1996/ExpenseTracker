package com.example.expense;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

//handler class to load and save the CSV expense data
public class FileHandler {

    //file location where expense details will be saved
    private final Path path;

    //executor used to save data in the background (asynchronous writing)
    private final ExecutorService ioExecutor;

    //constructor initializes file path and creates a background thread for file writing
    public FileHandler(Path path) {
        this.path = path;

        //thread factory to create a single daemon thread called "io-writer"
        this.ioExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "io-writer");
            t.setDaemon(true);  //daemon thread so it does not stop program from closing
            return t;
        });
    }

    //loads all saved expenses from data.csv into a List at startup
    public List<Expense> load() {
        List<Expense> res = new ArrayList<>();

        //if the file does not exist yet, return an empty expense list
        if (!Files.exists(path)) return res;

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;

            //check the first line if it is a header
            br.mark(1024);  //mark so we can rewind if needed
            line = br.readLine();

            //if first line does not start with header "date," then rewind
            if (line != null && !line.startsWith("date,")) {
                br.reset();
            }

            //read every other line and convert into Expense objects
            while ((line = br.readLine()) != null) {
                line = line.trim();

                //ignore empty rows
                if (line.isEmpty()) continue;

                //convert CSV line into Expense object
                res.add(Expense.fromCsv(line));
            }

        } catch (IOException e) {
            System.err.println("Failed to load: " + e.getMessage());
        }

        return res;
    }

    //saves all expenses to data.csv using background thread to keep app fast
    public Future<?> saveAsync(List<Expense> expenses) {
        return ioExecutor.submit(() -> {
            try {

                //if folder does not exist, create it
                if (!Files.exists(path.getParent())) {
                    Files.createDirectories(path.getParent());
                }

                //write header + each expense record to CSV file
                try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    bw.write("date,amount,category,description\n");

                    for (Expense e : expenses) {
                        bw.write(e.toCsv());
                        bw.write("\n");
                    }
                }

            } catch (IOException e) {
                System.err.println("Failed to save: " + e.getMessage());
            }
        });
    }

    //shutdown the background thread when program closes
    public void shutdown() {
        ioExecutor.shutdown();
    }
}
