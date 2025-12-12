package com.library;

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

    // Geri alma/yineleme (Undo/Redo) için tam kopya oluşturucu
    public Book(Book other) {
        this(other.id, other.title, other.author, other.year, other.available);
    }

    // Yalnızca veri kopyası (ID olmadan, özellikle updateBook geri alma için)
    public Book(String title, String author, int year) {
        this(0, title, author, year, true);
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