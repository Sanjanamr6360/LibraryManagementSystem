package model;

import exceptions.InvalidInputException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Abstract base class for everything the library lends.
 * Demonstrates: abstraction, encapsulation, constructors, this, static members.
 */
public abstract class LibraryItem {

    private static int objectsCreated = 0;          // static counter

    private int itemId;
    private String title;
    private String author;
    private String category;
    private int year;
    private String issuedTo;                        // null = available
    private LocalDate issueDate;

    protected LibraryItem(int itemId, String title, String author, String category, int year) {
        this.itemId = itemId;
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        setYear(year);
        objectsCreated++;
    }

    // ---- abstract methods: every subclass decides its own rules (polymorphism)
    public abstract String getType();
    public abstract int getLoanDays();
    public abstract double getFinePerDay();

    // ---- validation helper shared by setters
    private static String clean(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(field + " cannot be empty.");
        }
        if (value.contains(",")) {
            throw new InvalidInputException(field + " cannot contain a comma.");
        }
        return value.trim();
    }

    // ---- getters / setters (encapsulation)
    public int getItemId() { return itemId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getYear() { return year; }
    public String getIssuedTo() { return issuedTo; }
    public LocalDate getIssueDate() { return issueDate; }

    public void setTitle(String title) { this.title = clean(title, "Title"); }
    public void setAuthor(String author) { this.author = clean(author, "Author"); }
    public void setCategory(String category) { this.category = clean(category, "Category"); }

    public void setYear(int year) {
        if (year < 1000 || year > LocalDate.now().getYear()) {
            throw new InvalidInputException("Year must be between 1000 and " + LocalDate.now().getYear() + ".");
        }
        this.year = year;
    }

    public static int getObjectsCreated() { return objectsCreated; }

    // ---- issue / return logic
    public boolean isIssued() { return issuedTo != null; }

    public void issue(String memberName, LocalDate date) {
        this.issuedTo = memberName;
        this.issueDate = date;
    }

    public void giveBack() {
        this.issuedTo = null;
        this.issueDate = null;
    }

    public LocalDate getDueDate() {
        return issueDate == null ? null : issueDate.plusDays(getLoanDays());
    }

    public long getOverdueDays(LocalDate today) {
        if (!isIssued()) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(getDueDate(), today));
    }

    public double calculateFine(LocalDate today) {
        return getOverdueDays(today) * getFinePerDay();
    }

    // ---- factory method
    public static LibraryItem create(String type, int id, String title, String author, String category, int year) {
        switch (type.toUpperCase()) {
            case "BOOK":     return new Book(id, title, author, category, year);
            case "MAGAZINE": return new Magazine(id, title, author, category, year);
            default: throw new InvalidInputException("Unknown item type: " + type);
        }
    }

    // ---- file / display helpers
    public String toFileString() {
        return itemId + "," + getType() + "," + title + "," + author + "," + category + "," + year + ","
                + (issuedTo == null ? "-" : issuedTo) + "," + (issueDate == null ? "-" : issueDate);
    }

    public static String tableHeader() {
        return String.format("%-5s %-9s %-26s %-22s %-12s %-5s %-10s",
                "ID", "Type", "Title", "Author", "Category", "Year", "Status");
    }

    private static String cut(String s, int w) {
        return s.length() <= w ? s : s.substring(0, w - 2) + "..";
    }

    public String toTableRow() {
        return String.format("%-5d %-9s %-26s %-22s %-12s %-5d %-10s",
                itemId, getType(), cut(title, 26), cut(author, 22), cut(category, 12), year,
                isIssued() ? "Issued" : "Available");
    }

    @Override
    public String toString() { return toTableRow(); }
}
