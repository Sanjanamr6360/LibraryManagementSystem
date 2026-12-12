package app;

import exceptions.*;
import model.LibraryItem;
import service.*;
import util.InputHelper;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Entry point: menu-driven Library Management System (Sringeri Public Library). */
public class Main {

    private static final String DATA_FILE = "data/library.txt";
    private static final String BACKUP_DIR = "data/backup";
    private static final int AUTO_SAVE_SECONDS = 20;

    private static final LibraryService service = new LibraryService();
    private static final FileManager files = new FileManager(DATA_FILE, BACKUP_DIR);

    public static void main(String[] args) {
        service.loadAll(files.load());

        AutoSaveTask autoSave = new AutoSaveTask(service, files, AUTO_SAVE_SECONDS);
        Thread autoSaveThread = new Thread(autoSave, "AutoSaveThread");
        autoSaveThread.setDaemon(true);
        autoSaveThread.start();

        System.out.println("==============================================");
        System.out.println("   SRINGERI PUBLIC LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        System.out.println(service.count() + " item(s) loaded from " + DATA_FILE);

        try {
            boolean running = true;
            while (running) {
                showMenu();
                int choice = InputHelper.readInt("Enter your choice: ", 0, 9);
                System.out.println();
                switch (choice) {
                    case 1: addItem(); break;
                    case 2: viewAll(); break;
                    case 3: searchItem(); break;
                    case 4: updateItem(); break;
                    case 5: deleteItem(); break;
                    case 6: issueItem(); break;
                    case 7: returnItem(); break;
                    case 8: reports(); break;
                    case 9: backup(); break;
                    case 0: running = false; break;
                    default: break;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Saving and exiting...");
        } finally {
            autoSave.stop();
            try {
                files.save(service.snapshot());
                System.out.println("Data saved to " + DATA_FILE + " (" + service.count() + " record(s)).");
            } catch (java.io.IOException e) {
                System.out.println("Could not save data: " + e.getMessage());
            }
            System.out.println("Thank you for using the Library Management System. Goodbye!");
        }
    }

    private static void showMenu() {
        System.out.println("\n-------------------- MAIN MENU --------------------");
        System.out.println(" 1. Add Item            6. Issue Item");
        System.out.println(" 2. View All Items      7. Return Item (with fine)");
        System.out.println(" 3. Search Item         8. Categories & Reports");
        System.out.println(" 4. Update Item         9. Backup Data");
        System.out.println(" 5. Delete Item         0. Exit");
        System.out.println("---------------------------------------------------");
    }

    private static void addItem() {
        System.out.println("--- Add New Item ---");
        int id = InputHelper.readInt("Item ID (e.g. 209): ", 1, 99999);
        if (service.exists(id)) {
            System.out.println("Error: Item ID " + id + " already exists.");
            return;
        }
        int t = InputHelper.readInt("Type (1 = Book, 2 = Magazine): ", 1, 2);
        String title = InputHelper.readText("Title: ");
        String author = InputHelper.readText("Author / Publisher: ");
        String category = InputHelper.readText("Category: ");
        int year = InputHelper.readInt("Year: ", 1000, 9999);
        try {
            LibraryItem item = LibraryItem.create(t == 1 ? "BOOK" : "MAGAZINE", id, title, author, category, year);
            service.add(item);
            System.out.println("Item added successfully: " + item.getType() + " '" + item.getTitle() + "'");
        } catch (DuplicateItemException | InvalidInputException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void viewAll() {
        List<LibraryItem> list = service.viewAll();
        if (list.isEmpty()) {
            System.out.println("The library has no items.");
            return;
        }
        System.out.println("--- All Items (" + list.size() + ") ---");
        System.out.println(LibraryItem.tableHeader());
        System.out.println("-".repeat(LibraryItem.tableHeader().length()));
        for (LibraryItem i : list) System.out.println(i.toTableRow());
    }

    private static void printDetails(LibraryItem i) {
        LocalDate today = LocalDate.now();
        System.out.println("  ID         : " + i.getItemId());
        System.out.println("  Type       : " + i.getType() + " (loan " + i.getLoanDays() + " days, fine Rs." + i.getFinePerDay() + "/day)");
        System.out.println("  Title      : " + i.getTitle());
        System.out.println("  Author     : " + i.getAuthor());
        System.out.println("  Category   : " + i.getCategory());
        System.out.println("  Year       : " + i.getYear());
        if (i.isIssued()) {
            System.out.println("  Status     : Issued to " + i.getIssuedTo() + " on " + i.getIssueDate());
            System.out.println("  Due date   : " + i.getDueDate()
                    + (i.getOverdueDays(today) > 0 ? "  (OVERDUE by " + i.getOverdueDays(today) + " day(s))" : ""));
        } else {
            System.out.println("  Status     : Available");
        }
    }

    private static void searchItem() {
        System.out.println("--- Search ---");
        int mode = InputHelper.readInt("Search by (1 = ID, 2 = Title/Author keyword): ", 1, 2);
        if (mode == 1) {
            int id = InputHelper.readInt("Enter Item ID: ", 1, 99999);
            try {
                printDetails(service.search(id));
            } catch (ItemNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else {
            String key = InputHelper.readText("Enter keyword: ");
            List<LibraryItem> found = service.search(key);
            if (found.isEmpty()) {
                System.out.println("No items match '" + key + "'.");
            } else {
                System.out.println(found.size() + " item(s) found:");
                System.out.println(LibraryItem.tableHeader());
                for (LibraryItem i : found) System.out.println(i.toTableRow());
            }
        }
    }

    private static void updateItem() {
        System.out.println("--- Update Item ---");
        int id = InputHelper.readInt("Enter Item ID to update: ", 1, 99999);
        try {
            LibraryItem item = service.search(id);
            System.out.println("Current record:");
            System.out.println(LibraryItem.tableHeader());
            System.out.println(item.toTableRow());
            int f = InputHelper.readInt("Update (1 = Title, 2 = Author, 3 = Category, 4 = Year): ", 1, 4);
            try {
                switch (f) {
                    case 1: item.setTitle(InputHelper.readText("New title: ")); break;
                    case 2: item.setAuthor(InputHelper.readText("New author: ")); break;
                    case 3: item.setCategory(InputHelper.readText("New category: ")); break;
                    default: item.setYear(InputHelper.readInt("New year: ", 1000, 9999)); break;
                }
                service.update(item);
                System.out.println("Item updated successfully:");
                System.out.println(item.toTableRow());
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } catch (ItemNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteItem() {
        System.out.println("--- Delete Item ---");
        int id = InputHelper.readInt("Enter Item ID to delete: ", 1, 99999);
        try {
            LibraryItem item = service.search(id);
            System.out.println(item.toTableRow());
            if (InputHelper.confirm("Are you sure you want to delete this item")) {
                service.delete(id);
                System.out.println("Item deleted successfully.");
            } else {
                System.out.println("Delete cancelled.");
            }
        } catch (ItemNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void issueItem() {
        System.out.println("--- Issue Item ---");
        int id = InputHelper.readInt("Enter Item ID to issue: ", 1, 99999);
        String member = InputHelper.readText("Member name: ");
        try {
            service.issueItem(id, member, LocalDate.now());
            LibraryItem item = service.search(id);
            System.out.println("Issued '" + item.getTitle() + "' to " + member + ".");
            System.out.println("Due date: " + item.getDueDate() + " (" + item.getLoanDays() + " days)");
        } catch (ItemNotFoundException | ItemNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void returnItem() {
        System.out.println("--- Return Item ---");
        int id = InputHelper.readInt("Enter Item ID to return: ", 1, 99999);
        try {
            LibraryItem item = service.search(id);
            long late = item.getOverdueDays(LocalDate.now());
            double fine = service.returnItem(id, LocalDate.now());
            System.out.println("'" + item.getTitle() + "' returned successfully.");
            if (fine > 0) {
                System.out.println("Late by " + late + " day(s). Fine to pay: Rs." + String.format("%.2f", fine));
            } else {
                System.out.println("Returned on time. No fine.");
            }
        } catch (ItemNotFoundException | ItemNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void reports() {
        System.out.println("--- Categories & Reports ---");
        System.out.println("Unique categories (HashSet): " + service.getUniqueCategories());
        System.out.println("\nItems per category (HashMap):");
        for (Map.Entry<String, Integer> e : service.countByCategory().entrySet()) {
            System.out.printf("  %-14s : %d%n", e.getKey(), e.getValue());
        }
        System.out.println("\nTotal items     : " + service.count());
        System.out.println("Issued items    : " + service.countIssued());
        System.out.println("Available items : " + (service.count() - service.countIssued()));
        System.out.println("Objects created : " + LibraryItem.getObjectsCreated() + " (static counter)");
        List<LibraryItem> overdue = service.getOverdue(LocalDate.now());
        System.out.println("\nOverdue items   : " + overdue.size());
        for (LibraryItem i : overdue) {
            System.out.printf("  #%d %-24s %-14s %d day(s) late, fine Rs.%.2f%n", i.getItemId(), i.getTitle(),
                    i.getIssuedTo(), i.getOverdueDays(LocalDate.now()), i.calculateFine(LocalDate.now()));
        }
    }

    private static void backup() {
        System.out.println("--- Backup Data ---");
        BackupThread t = new BackupThread(service, files);
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (t.getResult() != null) {
            System.out.println("Backup file: " + t.getResult());
        } else {
            System.out.println("Backup failed: " + t.getError());
        }
    }
}
