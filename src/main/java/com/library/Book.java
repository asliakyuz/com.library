package main.java.com.library;

public class Book implements Comparable<Book> {
    private int id;
    private String title;
    private String author;
    private int year;
    private boolean available;

    public Book(int id, String title, String author, int year) {
        this(id, title, author, year, true);
    }

    public Book(int id, String title, String author, int year, boolean available) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.author = author == null ? "" : author;
        this.year = year;
        this.available = available;
    }

    public Book(Book other) {
        this(other.id, other.title, other.author, other.year, other.available);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }
    public boolean isAvailable() { return available; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setYear(int year) { this.year = year; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return id + " - " + title + " (" + author + ", " + year + ") " + (available ? "Uygun" : "Ödünçte");
    }

    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}
