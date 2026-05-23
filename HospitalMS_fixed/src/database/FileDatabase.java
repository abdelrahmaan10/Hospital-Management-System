package database;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileDatabase — handles ALL file read/write operations.
 * Think of this as our "SQL engine" but for .txt files.
 *
 * It is GENERIC — works with any type (Patient, Doctor, etc.)
 * using Java's interface system.
 */
public class FileDatabase {

    // The folder where all .txt files are stored
    private static final String DATA_FOLDER = "data/";

    // ─────────────────────────────────────────────
    // SETUP — run once when the app starts
    // ─────────────────────────────────────────────

    /**
     * Creates the data/ folder and all .txt files if they don't exist yet.
     * Safe to call every time — it won't overwrite existing files.
     */
    public static void initialize() {
        // Create the data folder
        File folder = new File(DATA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs(); // mkdirs creates parent folders too
            System.out.println("Created data/ folder.");
        }

        // List of all database files we need
        String[] files = {
            "patients.txt",
            "doctors.txt",
            "appointments.txt",
            "medical_records.txt",
            "bills.txt",
            "rooms.txt",
            "id_counters.txt",   // tracks auto-increment IDs
            "users.txt",
            "prescriptions.txt"
        };

        for (String fileName : files) {
            File f = new File(DATA_FOLDER + fileName);
            if (!f.exists()) {
                try {
                    f.createNewFile();
                    System.out.println("Created: " + fileName);
                } catch (IOException e) {
                    System.err.println("ERROR creating " + fileName + ": " + e.getMessage());
                }
            }
        }

        // Seed some default rooms if rooms.txt is empty
        seedRoomsIfEmpty();
        // Seed default admin user
        seedUsersIfEmpty();
    }

    // ─────────────────────────────────────────────
    // CORE FILE OPERATIONS
    // ─────────────────────────────────────────────

    /**
     * READ ALL LINES from a file.
     * Returns a List of strings (one per record).
     * Skips blank lines automatically.
     */
    public static List<String> readAllLines(String fileName) {
        List<String> lines = new ArrayList<>();
        File file = new File(DATA_FOLDER + fileName);

        // If file doesn't exist yet, return empty list
        if (!file.exists()) return lines;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {   // skip blank lines
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("ERROR reading " + fileName + ": " + e.getMessage());
        }

        return lines;
    }

    /**
     * APPEND one line to a file (used when adding a new record).
     * Opens the file in append mode so existing data is NOT erased.
     */
    public static void appendLine(String fileName, String line) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(DATA_FOLDER + fileName, true))) { // true = append mode
            writer.write(line);
            writer.newLine(); // go to next line
        } catch (IOException e) {
            System.err.println("ERROR writing to " + fileName + ": " + e.getMessage());
        }
    }

    /**
     * WRITE ALL LINES to a file (overwrites everything).
     * Used after update or delete — we rewrite the whole file.
     */
    public static void writeAllLines(String fileName, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(DATA_FOLDER + fileName, false))) { // false = overwrite
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("ERROR writing " + fileName + ": " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // HIGH-LEVEL CRUD OPERATIONS
    // ─────────────────────────────────────────────

    /**
     * ADD a new record to a file.
     * Just appends one line.
     */
    public static void addRecord(String fileName, String recordLine) {
        appendLine(fileName, recordLine);
    }

    /**
     * DELETE a record by its ID.
     * ID must be the FIRST field in the line (before the first |).
     *
     * How it works:
     * 1. Read all lines
     * 2. Filter out the line whose first field matches the ID
     * 3. Write the remaining lines back
     *
     * Returns true if a record was deleted, false if ID was not found.
     */
    public static boolean deleteRecord(String fileName, String id) {
        List<String> lines    = readAllLines(fileName);
        List<String> filtered = new ArrayList<>();
        boolean      found    = false;

        for (String line : lines) {
            String lineId = line.split("\\|")[0]; // first field = ID
            if (lineId.equals(id)) {
                found = true;  // skip this line (delete it)
            } else {
                filtered.add(line);
            }
        }

        if (found) {
            writeAllLines(fileName, filtered);
        }
        return found;
    }

    /**
     * UPDATE a record by its ID.
     * Replaces the old line with a new line.
     *
     * How it works:
     * 1. Read all lines
     * 2. When we find the matching ID, swap it with newLine
     * 3. Write everything back
     *
     * Returns true if the record was found and updated.
     */
    public static boolean updateRecord(String fileName, String id, String newLine) {
        List<String> lines   = readAllLines(fileName);
        List<String> updated = new ArrayList<>();
        boolean      found   = false;

        for (String line : lines) {
            String lineId = line.split("\\|")[0];
            if (lineId.equals(id)) {
                updated.add(newLine); // replace with new data
                found = true;
            } else {
                updated.add(line);   // keep unchanged
            }
        }

        if (found) {
            writeAllLines(fileName, updated);
        }
        return found;
    }

    /**
     * FIND a single record by its ID.
     * Returns the raw line string, or null if not found.
     */
    public static String findById(String fileName, String id) {
        List<String> lines = readAllLines(fileName);
        for (String line : lines) {
            String lineId = line.split("\\|")[0];
            if (lineId.equals(id)) {
                return line;
            }
        }
        return null; // not found
    }

    /**
     * SEARCH records — finds all lines where ANY field contains the keyword.
     * Case-insensitive search.
     */
    public static List<String> search(String fileName, String keyword) {
        List<String> results = new ArrayList<>();
        List<String> lines   = readAllLines(fileName);
        String       kw      = keyword.toLowerCase();

        for (String line : lines) {
            if (line.toLowerCase().contains(kw)) {
                results.add(line);
            }
        }
        return results;
    }

    // ─────────────────────────────────────────────
    // AUTO-INCREMENT ID GENERATOR
    // ─────────────────────────────────────────────

    /**
     * Generates the next unique ID for a given prefix.
     * Example: getNextId("P") → "P001", "P002", "P003" ...
     *          getNextId("D") → "D001", "D002" ...
     *
     * IDs are stored in id_counters.txt like:
     *   P|5
     *   D|3
     *   A|12
     */
    public static String getNextId(String prefix) {
        List<String> lines   = readAllLines("id_counters.txt");
        List<String> updated = new ArrayList<>();
        int          counter = 1;
        boolean      found   = false;

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts[0].equals(prefix)) {
                counter = Integer.parseInt(parts[1]) + 1; // increment
                updated.add(prefix + "|" + counter);
                found = true;
            } else {
                updated.add(line);
            }
        }

        // First time this prefix is used
        if (!found) {
            updated.add(prefix + "|" + counter);
        }

        writeAllLines("id_counters.txt", updated);

        // Format: P001, D003, A012 — always 3 digits
        return prefix + String.format("%03d", counter);
    }

    // ─────────────────────────────────────────────
    // SEED DEFAULT DATA
    // ─────────────────────────────────────────────

    /**
     * Adds default rooms to rooms.txt if the file is empty.
     * This way the system starts with rooms already available.
     */
    private static void seedRoomsIfEmpty() {
        List<String> existing = readAllLines("rooms.txt");
        if (!existing.isEmpty()) return; // already has data

        // Format: roomNumber|type|status|patientId|pricePerDay
        String[] defaultRooms = {
            "101|General|Available||200",
            "102|General|Available||200",
            "103|General|Available||200",
            "201|Private|Available||500",
            "202|Private|Available||500",
            "301|ICU|Available||1500",
            "302|ICU|Available||1500",
            "401|Emergency|Available||1000",
        };

        for (String room : defaultRooms) {
            appendLine("rooms.txt", room);
        }
        System.out.println("Seeded default rooms.");
    }

    /**
     * Adds a default admin account if users.txt is empty.
     */
    private static void seedUsersIfEmpty() {
        List<String> existing = readAllLines("users.txt");
        if (!existing.isEmpty()) return;
        // username|password|role|linkedId
        appendLine("users.txt", "admin|admin123|ADMIN|");
        System.out.println("Seeded default admin user: admin / admin123");
    }

    // ─────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────

    /**
     * Count total records in a file (= number of non-empty lines).
     */
    public static int countRecords(String fileName) {
        return readAllLines(fileName).size();
    }

    /**
     * Check if a file has any records.
     */
    public static boolean isEmpty(String fileName) {
        return readAllLines(fileName).isEmpty();
    }
}