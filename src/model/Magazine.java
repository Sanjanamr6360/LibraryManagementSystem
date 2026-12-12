package model;

/** A magazine: only 7 days loan, fine Rs.1 per late day. */
public class Magazine extends LibraryItem {
    public Magazine(int id, String title, String author, String category, int year) {
        super(id, title, author, category, year);
    }
    @Override public String getType() { return "MAGAZINE"; }
    @Override public int getLoanDays() { return 7; }
    @Override public double getFinePerDay() { return 1.0; }
}
