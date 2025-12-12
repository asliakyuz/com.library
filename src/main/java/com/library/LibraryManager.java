package main.java.com.library;

import java.util.*;

public class LibraryManager {
    private final Library library;
    private final Deque<Runnable> undoStack;
    private final Deque<Runnable> redoStack;

    public LibraryManager() {
        library = new Library();
        undoStack = new ArrayDeque<>();
        redoStack = new ArrayDeque<>();

        // --- 30 kitap ---
        library.addBook("Sefiller", "Victor Hugo", 1862);
        library.addBook("Suç ve Ceza", "Dostoyevski", 1866);
        library.addBook("Karamazov Kardeşler", "Dostoyevski", 1880);
        library.addBook("Monte Kristo Kontu", "Dumas", 1844);
        library.addBook("1984", "George Orwell", 1949);
        library.addBook("Hayvan Çiftliği", "George Orwell", 1945);
        library.addBook("Fahrenheit 451", "Ray Bradbury", 1953);
        library.addBook("Simyacı", "Paulo Coelho", 1988);
        library.addBook("Küçük Prens", "Antoine de Saint-Exupéry", 1943);
        library.addBook("Anna Karenina", "Tolstoy", 1877);
        library.addBook("Bülbülü Öldürmek", "Harper Lee", 1960);
        library.addBook("Yüzüklerin Efendisi", "J.R.R. Tolkien", 1954);
        library.addBook("Hobbit", "J.R.R. Tolkien", 1937);
        library.addBook("Harry Potter ve Felsefe Taşı", "J.K. Rowling", 1997);
        library.addBook("Harry Potter ve Sırlar Odası", "J.K. Rowling", 1998);
        library.addBook("Harry Potter ve Azkaban Tutsağı", "J.K. Rowling", 1999);
        library.addBook("Harry Potter ve Ateş Kadehi", "J.K. Rowling", 2000);
        library.addBook("Harry Potter ve Zümrüdüanka Yoldaşlığı", "J.K. Rowling", 2003);
        library.addBook("Harry Potter ve Melez Prens", "J.K. Rowling", 2005);
        library.addBook("Harry Potter ve Ölüm Yadigarları", "J.K. Rowling", 2007);
        library.addBook("Körlük", "José Saramago", 1995);
        library.addBook("Ben, Robot", "Isaac Asimov", 1950);
        library.addBook("Vakif", "Isaac Asimov", 1951);
        library.addBook("Dune", "Frank Herbert", 1965);
        library.addBook("Guguk Kuşu", "Ken Kesey", 1962);
        library.addBook("Cesur Yeni Dünya", "Aldous Huxley", 1932);
        library.addBook("Madde 22", "Joseph Heller", 1961);
        library.addBook("Savaş ve Barış", "Tolstoy", 1869);
        library.addBook("Suç ve Ceza", "Dostoyevski", 1866);

        // --- 10 üye ---
        library.addMember("Ali Yılmaz", "ali@example.com");
        library.addMember("Ayşe Demir", "ayse@example.com");
        library.addMember("Mehmet Kaya", "mehmet@example.com");
        library.addMember("Fatma Çelik", "fatma@example.com");
        library.addMember("Ahmet Öz", "ahmet@example.com");
        library.addMember("Elif Şahin", "elif@example.com");
        library.addMember("Mustafa Arslan", "mustafa@example.com");
        library.addMember("Zeynep Koç", "zeynep@example.com");
        library.addMember("Burak Yıldız", "burak@example.com");
        library.addMember("Selin Polat", "selin@example.com");
    }

    public Library getLibrary() { return library; }

    public Book addBook(String title, String author, int year) {
        Book b = library.addBook(title, author, year);
        undoStack.push(() -> library.removeBookById(b.getId()));
        redoStack.clear();
        return b;
    }

    public void removeBookById(int id) {
        Book b = library.getBookById(id);
        if (b != null) {
            library.removeBookById(id);
            undoStack.push(() -> library.addBook(b.getTitle(), b.getAuthor(), b.getYear()));
            redoStack.clear();
        }
    }

    public Book getBookById(int id) {
        return library.getBookById(id);
    }

    public void updateBook(int id, String title, String author, int year) {
        Book oldBook = library.getBookById(id);
        if (oldBook != null) {
            library.updateBook(id, title, author, year);
            Book copyOld = new Book(oldBook.getTitle(), oldBook.getAuthor(), oldBook.getYear());
            undoStack.push(() -> library.updateBook(id, copyOld.getTitle(), copyOld.getAuthor(), copyOld.getYear()));
            redoStack.clear();
        }
    }

    public Member addMember(String name, String email) {
        Member m = library.addMember(name, email);
        undoStack.push(() -> library.getAllMembers().remove(m));
        redoStack.clear();
        return m;
    }

    public Member getMemberById(int id) {
        return library.getMemberById(id);
    }

    public List<Member> getAllMembers() {
        return library.getAllMembers();
    }

    public String loanBook(int bookId, int memberId) {
        String res = library.loanBook(bookId, memberId);
        if (res.contains("ödünç verildi")) {
            undoStack.push(() -> library.returnBook(bookId));
            redoStack.clear();
        }
        return res;
    }

    public String returnBook(int bookId) {
        String res = library.returnBook(bookId);
        if (res.contains("iade alındı")) {
            undoStack.push(() -> {
                Loan loan = library.getLoanByBookId(bookId);
                if (loan != null) library.loanBook(bookId, loan.getMemberId());
            });
            redoStack.clear();
        }
        return res;
    }

    public List<Loan> getLoans() { return library.getLoans(); }

    public List<Book> getAllBooksSortedByTitle() {
        List<Book> list = library.getAllBooks();
        list.sort(Comparator.comparing(Book::getTitle));
        return list;
    }

    public List<Book> getAllBooksSortedByAuthor() {
        List<Book> list = library.getAllBooks();
        list.sort(Comparator.comparing(Book::getAuthor));
        return list;
    }

    public List<Book> getAllBooksSortedByYear() {
        List<Book> list = library.getAllBooks();
        list.sort(Comparator.comparingInt(Book::getYear));
        return list;
    }

    public List<Book> searchByTitle(String title) { return library.searchByTitle(title); }
    public List<Book> searchByAuthor(String author) { return library.searchByAuthor(author); }
    public List<Book> searchByYear(int year) { return library.searchByYear(year); }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void undo() {
        if (canUndo()) {
            Runnable action = undoStack.pop();
            action.run();
            redoStack.push(action);
        }
    }

    public void redo() {
        if (canRedo()) {
            Runnable action = redoStack.pop();
            action.run();
            undoStack.push(action);
        }
    }

    public List<Integer> findShortestPath(int startBookId, int targetBookId) {
        return library.findShortestPath(startBookId, targetBookId);
    }
}
