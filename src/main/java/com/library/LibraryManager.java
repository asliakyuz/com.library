package main.java.com.library;

import java.util.List;

public class LibraryManager {
    private final Library library = new Library();

    public Library getLibrary() { return library; }

    public Book addBook(String title, String author, int year) { return library.addBook(title, author, year); }
    public boolean removeBookById(int id) { return library.removeBookById(id); }
    public List<Book> searchByTitle(String q) { return library.searchByTitle(q); }
    public List<Book> getAllBooks() { return library.getAllBooks(); }

    public Member addMember(String name, String phone) { return library.addMember(name, phone); }
    public boolean removeMemberById(int id) { return library.removeMemberById(id); }

    public String loanBook(int bookId, int memberId) { return library.loanBook(bookId, memberId); }
    public String returnBook(int bookId) { return library.returnBook(bookId); }

    public void undo() { library.undo(); }
    public void redo() { library.redo(); }
    public boolean canUndo() { return library.canUndo(); }
    public boolean canRedo() { return library.canRedo(); }
}
