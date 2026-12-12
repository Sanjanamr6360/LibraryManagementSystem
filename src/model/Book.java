package model;

/** A book: 14 days loan, fine Rs.2 per late day. */
public class Book extends LibraryItem {
    public Book(int id, String title, String author, String category, int year) {
        super(id, title, author, category, year);
    }
    @Override public String getType() { return "BOOK"; }
    @Override public int getLoanDays() { return 14; }
    @Override public double getFinePerDay() { return 2.0; }
}
