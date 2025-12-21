package com.library;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class LibraryManager {
    private final Library library;
    
    // Command Pattern için arayüz: Stack/Queue Gerçek Kullanım Senaryosu
    private interface Command {
        void execute(); // İleri (Redo) eylemi
        void unexecute(); // Geri (Undo) eylemi
    }
    
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public LibraryManager() {
        library = new Library();
        // --- Başlangıç Kitapları ve Üyeler ---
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
        library.addBook("Cocuklugun Soguk Geceleri", "Tezzer Ozlu", 1973);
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
        library.addBook("Doktor Jivago", "Boris Pasternak", 1957);
        library.addBook("Dönüşüm", "Franz Kafka", 1915);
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

    // --- CRUD ve Durum Yönetimi (Command Pattern) ---

    public Book addBook(String title, String author, int year) {
        Book b = library.addBook(title, author, year);
        
        Command addCommand = new Command() {
            @Override public void execute() { library.addBook(title, author, year); }
            @Override public void unexecute() { library.removeBookById(b.getId()); }
        };
        
        undoStack.push(addCommand);
        redoStack.clear();
        return b;
    }

    public void removeBookById(int id) {
        Book b = library.getBookById(id);
        if (b != null) {
            library.removeBookById(id);
            
            Command removeCommand = new Command() {
                @Override public void execute() { library.removeBookById(id); } 
                @Override public void unexecute() { library.addBook(b.getTitle(), b.getAuthor(), b.getYear()); }
            };

            undoStack.push(removeCommand);
            redoStack.clear();
        }
    }

    public void updateBook(int id, String title, String author, int year) {
        Book oldBook = library.getBookById(id);
        if (oldBook != null) {
            Book copyOld = new Book(oldBook);
            library.updateBook(id, title, author, year);
            
            Command updateCommand = new Command() {
                @Override public void execute() { library.updateBook(id, title, author, year); }
                @Override public void unexecute() { library.updateBook(id, copyOld.getTitle(), copyOld.getAuthor(), copyOld.getYear()); }
            };
            
            undoStack.push(updateCommand);
            redoStack.clear();
        }
    }
    
    public String loanBook(int bookId, int memberId) {
        String res = library.loanBook(bookId, memberId);
        if (res.contains("ödünç verildi")) {
            Command loanCommand = new Command() {
                @Override public void execute() { library.loanBook(bookId, memberId); }
                @Override public void unexecute() { library.returnBook(bookId); }
            };
            undoStack.push(loanCommand);
            redoStack.clear();
        }
        return res;
    }

    public String returnBook(int bookId) {
        Loan loan = library.getLoanByBookId(bookId);
        String res = library.returnBook(bookId);
        if (res.contains("iade alındı") && loan != null) {
            Command returnCommand = new Command() {
                @Override public void execute() { library.returnBook(bookId); }
                @Override public void unexecute() { library.loanBook(bookId, loan.getMemberId()); }
            };
            undoStack.push(returnCommand);
            redoStack.clear();
        }
        return res;
    }
    
    public Member addMember(String name, String email) {
        Member m = library.addMember(name, email);
        
        Command addMemberCommand = new Command() {
            @Override public void execute() { library.addMember(name, email); }
            @Override public void unexecute() { 
                System.out.println("Üye silme işlemi geri alınamadı (Library implementasyonu eksik).");
                library.getAllMembers().remove(m); 
            }
        };
        undoStack.push(addMemberCommand);
        redoStack.clear();
        return m;
    }

    // --- Basit Getter Metotları (Hata Düzeltme için Eklendi) ---

    public Book getBookById(int id) {
        return library.getBookById(id);
    }
    
    public Member getMemberById(int id) {
        return library.getMemberById(id);
    }

    public List<Loan> getLoans() { return library.getLoans(); }
    public List<Member> getAllMembers() { return library.getAllMembers(); }
    
    // --- Sıralama Algoritmaları (MergeSort & QuickSort) ---

    public List<Book> getAllBooksSortedByTitle() {
        List<Book> list = library.getAllBooks();
        mergeSort(list, Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER)); 
        return list;
    }

    public List<Book> getAllBooksSortedByAuthor() {
        List<Book> list = library.getAllBooks();
        mergeSort(list, Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER)); 
        return list;
    }

    public List<Book> getAllBooksSortedByYear() {
        List<Book> list = library.getAllBooks();
        quickSort(list, Comparator.comparingInt(Book::getYear)); 
        return list;
    }

    // --- Mergesort Implementasyonu ---
    private <T> void mergeSort(List<T> list, Comparator<T> c) {
        if (list.size() < 2) return;
        int mid = list.size() / 2;
        List<T> left = new ArrayList<>(list.subList(0, mid));
        List<T> right = new ArrayList<>(list.subList(mid, list.size()));
        
        mergeSort(left, c);
        mergeSort(right, c);
        
        merge(list, left, right, c);
    }
    
    private <T> void merge(List<T> list, List<T> left, List<T> right, Comparator<T> c) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (c.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }
    
    // --- Quicksort Implementasyonu ---
    private <T> void quickSort(List<T> list, Comparator<T> c) {
        quickSort(list, 0, list.size() - 1, c);
    }
    
    private <T> void quickSort(List<T> list, int low, int high, Comparator<T> c) {
        if (low < high) {
            int pi = partition(list, low, high, c);
            quickSort(list, low, pi - 1, c);
            quickSort(list, pi + 1, high, c);
        }
    }
    
    private <T> int partition(List<T> list, int low, int high, Comparator<T> c) {
        T pivot = list.get(high);
        int i = (low - 1); 
        for (int j = low; j < high; j++) {
            if (c.compare(list.get(j), pivot) <= 0) {
                i++;
                Collections.swap(list, i, j);
            }
        }
        Collections.swap(list, i + 1, high);
        return i + 1;
    }

    // --- Binary Search Implementasyonu ---
    public Book binarySearchByTitle(String title) {
        List<Book> sortedList = getAllBooksSortedByTitle(); 
        
        int low = 0;
        int high = sortedList.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Book midBook = sortedList.get(mid);
            int cmp = title.compareToIgnoreCase(midBook.getTitle()); 

            if (cmp == 0) return midBook;
            else if (cmp < 0) high = mid - 1;
            else low = mid + 1;
        }
        return null;
    }

    // --- Arama ve Yol Bulma (BFS) ---
    public List<Book> searchByTitle(String title) { return library.searchByTitle(title); }
    public List<Book> searchByAuthor(String author) { return library.searchByAuthor(author); }
    public List<Book> searchByYear(int year) { return library.searchByYear(year); }
    public List<Integer> findShortestPath(int startBookId, int targetBookId) { return library.findShortestPath(startBookId, targetBookId); }

    // --- Geri Al/Yinele Kontrolleri ---
    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void undo() {
        if (canUndo()) {
            Command action = undoStack.pop();
            action.unexecute();
            redoStack.push(action);
        }
    }

    public void redo() {
        if (canRedo()) {
            Command action = redoStack.pop();
            action.execute();
            undoStack.push(action);
        }
    }
    
    // --- Analiz Tablosu Metodu ---
    public String getAnalysisTable() {
    return "## ⚙️ Algoritma ve Veri Yapısı Analizi (Büyük O)\n\n" +
           "| Operasyon | Veri Yapısı | Zaman (Ortalama) | Uzay (Ek Alan) |\n" +
           "| :--- | :--- | :--- | :--- |\n" +
           "| Kitap Ekle/Sil | AVL Tree | O(log n) | O(1) |\n" +
           "| Başlığa Göre Ara | AVL Tree | O(log n) | O(1) |\n" +
           "| Başlığa Göre İkili Ara | Sıralı Liste | O(log n) | O(1) |\n" +
           "| Merge Sort (Sırala) | Liste | O(n log n) | O(n) |\n" +
           "| Quick Sort (Sırala) | Liste | O(n log n) | O(log n) |\n" +
           "| Undo/Redo (Stack) | Deque (Command) | O(1) | O(1) |\n" +
           "| En Kısa Yol (BFS) | Implicit Graph | O(n^2) | O(n) |\n\n" +
           "n: Kütüphanedeki kitap sayısı veya işlem sayısı.";
}}