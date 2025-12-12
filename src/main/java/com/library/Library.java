package main.java.com.library;

import java.util.*;

public class Library {

    static class Action {
        String type;
        Object oldValue;
        Object newValue;
        Action(String type, Object oldValue, Object newValue) {
            this.type = type; this.oldValue = oldValue; this.newValue = newValue;
        }
    }

    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    private final Stack<Action> undoStack = new Stack<>();
    private final Stack<Action> redoStack = new Stack<>();
    private boolean recording = true;

    private int nextBookId = 1;
    private int nextMemberId = 1;

    public Library() {
        // Başlangıç kitapları (30)
        String[][] sampleBooks = {
            {"The Hobbit","J.R.R. Tolkien","1937"}, {"Clean Code","Robert C. Martin","2008"},
            {"1984","George Orwell","1949"}, {"Brave New World","Aldous Huxley","1932"},
            {"Harry Potter 1","J.K. Rowling","1997"}, {"Harry Potter 2","J.K. Rowling","1998"},
            {"Lord of the Rings 1","J.R.R. Tolkien","1954"}, {"Lord of the Rings 2","J.R.R. Tolkien","1954"},
            {"The Da Vinci Code","Dan Brown","2003"}, {"Angels & Demons","Dan Brown","2000"},
            {"The Catcher in the Rye","J.D. Salinger","1951"}, {"To Kill a Mockingbird","Harper Lee","1960"},
            {"Pride and Prejudice","Jane Austen","1813"}, {"Wuthering Heights","Emily Bronte","1847"},
            {"The Great Gatsby","F. Scott Fitzgerald","1925"}, {"Moby Dick","Herman Melville","1851"},
            {"War and Peace","Leo Tolstoy","1869"}, {"Anna Karenina","Leo Tolstoy","1877"},
            {"The Alchemist","Paulo Coelho","1988"}, {"The Little Prince","Antoine de Saint-Exupery","1943"},
            {"The Kite Runner","Khaled Hosseini","2003"}, {"Life of Pi","Yann Martel","2001"},
            {"The Hunger Games","Suzanne Collins","2008"}, {"Catching Fire","Suzanne Collins","2009"},
            {"Mockingjay","Suzanne Collins","2010"}, {"Dune","Frank Herbert","1965"},
            {"Foundation","Isaac Asimov","1951"}, {"Neuromancer","William Gibson","1984"},
            {"Snow Crash","Neal Stephenson","1992"}, {"American Gods","Neil Gaiman","2001"},{"The Song o Achilles","Madeline Miller","2011"}
        };
        for(String[] b: sampleBooks) addBook(b[0], b[1], Integer.parseInt(b[2]));

        // Başlangıç üyeleri (10)
        String[] sampleMembers = {"Ahmet Yılmaz","Mehmet Kaya","Ayşe Demir","Fatma Çelik",
                "Ali Can","Zeynep Yıldız","Emre Arslan","Elif Korkmaz","Mert Şahin","Deniz Koç"};
        for(String name: sampleMembers) addMember(name, "");
    }

    // ---------------- Book Operations ----------------
    public Book addBook(String title, String author, int year) {
        Book b = new Book(nextBookId++, title, author, year);
        books.add(b);
        if (recording) { undoStack.push(new Action("addBook", null, copyBook(b))); redoStack.clear(); }
        return b;
    }

    public boolean removeBookById(int id) {
        Book old = getBookById(id);
        if (old == null) return false;
        Book oldCopy = copyBook(old);
        boolean removed = books.removeIf(b -> b.getId() == id);
        loans.removeIf(l -> l.getBookId() == id);
        if (removed && recording) { undoStack.push(new Action("deleteBook", oldCopy, null)); redoStack.clear(); }
        return removed;
    }

    public Book getBookById(int id) { return books.stream().filter(b -> b.getId()==id).findFirst().orElse(null); }

    public boolean updateBook(int id, String title, String author, int year) {
        Book b = getBookById(id);
        if(b==null) return false;
        Book oldCopy = copyBook(b);
        b.setTitle(title); b.setAuthor(author); b.setYear(year);
        if(recording) { undoStack.push(new Action("updateBook", oldCopy, copyBook(b))); redoStack.clear(); }
        return true;
    }

    public List<Book> searchByTitle(String q) {
        if(q==null||q.isBlank()) return new ArrayList<>(books);
        String s = q.toLowerCase();
        List<Book> r = new ArrayList<>();
        for(Book b: books) if(b.getTitle().toLowerCase().contains(s)) r.add(b);
        return r;
    }

    public List<Book> searchByAuthor(String q) {
        if(q==null||q.isBlank()) return new ArrayList<>(books);
        String s = q.toLowerCase();
        List<Book> r = new ArrayList<>();
        for(Book b: books) if(b.getAuthor().toLowerCase().contains(s)) r.add(b);
        return r;
    }

    public List<Book> searchByYear(int year) {
        List<Book> r = new ArrayList<>();
        for(Book b: books) if(b.getYear()==year) r.add(b);
        return r;
    }

    public List<Book> getAllBooks() { return new ArrayList<>(books); }
    public List<Book> getAllBooksSortedByTitle() {
        List<Book> copy = new ArrayList<>(books);
        copy.sort(Comparator.comparing(Book::getTitle,String.CASE_INSENSITIVE_ORDER));
        return copy;
    }
    public List<Book> getAllBooksSortedByAuthor() {
        List<Book> copy = new ArrayList<>(books);
        copy.sort(Comparator.comparing(Book::getAuthor,String.CASE_INSENSITIVE_ORDER));
        return copy;
    }
    public List<Book> getAllBooksSortedByYear() {
        List<Book> copy = new ArrayList<>(books);
        copy.sort(Comparator.comparingInt(Book::getYear));
        return copy;
    }

    // ---------------- Member Operations ----------------
    public Member addMember(String name, String phone) {
        Member m = new Member(nextMemberId++, name, phone);
        members.add(m);
        if(recording) { undoStack.push(new Action("addMember", null, copyMember(m))); redoStack.clear(); }
        return m;
    }

    public boolean removeMemberById(int id) {
        Member old = getMemberById(id);
        if(old==null) return false;
        boolean removed = members.removeIf(m->m.getId()==id);
        if(removed && recording) { undoStack.push(new Action("deleteMember", copyMember(old), null)); redoStack.clear(); }
        return removed;
    }

    public Member getMemberById(int id) { return members.stream().filter(m->m.getId()==id).findFirst().orElse(null); }
    public List<Member> getMembers() { return new ArrayList<>(members); }
    public List<Member> getMembersSortedByName() {
        List<Member> copy = new ArrayList<>(members);
        copy.sort(Comparator.comparing(Member::getName,String.CASE_INSENSITIVE_ORDER));
        return copy;
    }

    // ---------------- Loan Operations ----------------
    public String loanBook(int bookId,int memberId) {
        Book b = getBookById(bookId);
        if(b==null) return "Kitap bulunamadı.";
        Member m = getMemberById(memberId);
        if(m==null) return "Üye bulunamadı.";
        if(!b.isAvailable()) return "Kitap zaten ödünçte.";

        b.setAvailable(false);
        Loan loan = new Loan(bookId, memberId);
        loans.add(loan);

        if(recording) { undoStack.push(new Action("borrow", null, loan)); redoStack.clear(); }

        return "Kitap ödünç verildi.";
    }

    public String returnBook(int bookId) {
        Book b = getBookById(bookId);
        if(b==null) return "Kitap bulunamadı.";
        if(b.isAvailable()) return "Kitap zaten iade edilmiş.";

        Loan found = loans.stream().filter(l->l.getBookId()==bookId).findFirst().orElse(null);
        loans.removeIf(l->l.getBookId()==bookId);
        b.setAvailable(true);

        if(recording) { undoStack.push(new Action("return", found, null)); redoStack.clear(); }

        return "Kitap iade alındı.";
    }

    public List<Loan> getLoans() { return new ArrayList<>(loans); }

    // ---------------- Undo/Redo ----------------
    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    public void undo() {
        if(!canUndo()) return;
        Action a = undoStack.pop();
        recording=false;
        try {
            switch(a.type){
                case "addBook": Book added=(Book)a.newValue; if(added!=null) removeBookById(added.getId()); break;
                case "deleteBook": Book oldB=(Book)a.oldValue; if(oldB!=null) addBook(oldB.getTitle(),oldB.getAuthor(),oldB.getYear()); break;
                case "updateBook": Book oldU=(Book)a.oldValue; if(oldU!=null) updateBook(oldU.getId(),oldU.getTitle(),oldU.getAuthor(),oldU.getYear()); break;
                case "addMember": Member addedM=(Member)a.newValue; if(addedM!=null) removeMemberById(addedM.getId()); break;
                case "deleteMember": Member oldM=(Member)a.oldValue; if(oldM!=null) addMember(oldM.getName(),oldM.getPhone()); break;
                case "borrow": Loan loan=(Loan)a.newValue; if(loan!=null){ Book bl=getBookById(loan.getBookId()); if(bl!=null) bl.setAvailable(true); loans.remove(loan); } break;
                case "return": Loan lR=(Loan)a.oldValue; if(lR!=null){ Book bR=getBookById(lR.getBookId()); if(bR!=null) bR.setAvailable(false); loans.add(lR); } break;
            }
        } finally { recording=true; }
        redoStack.push(a);
    }

    public void redo() {
        if(!canRedo()) return;
        Action a = redoStack.pop();
        recording=false;
        try {
            switch(a.type){
                case "addBook": Book b=(Book)a.newValue; if(b!=null) addBook(b.getTitle(),b.getAuthor(),b.getYear()); break;
                case "deleteBook": Book oldB=(Book)a.oldValue; if(oldB!=null) removeBookById(oldB.getId()); break;
                case "updateBook": Book newB=(Book)a.newValue; if(newB!=null) updateBook(newB.getId(),newB.getTitle(),newB.getAuthor(),newB.getYear()); break;
                case "addMember": Member m=(Member)a.newValue; if(m!=null) addMember(m.getName(),m.getPhone()); break;
                case "deleteMember": Member oldM=(Member)a.oldValue; if(oldM!=null) removeMemberById(oldM.getId()); break;
                case "borrow": Loan loan=(Loan)a.newValue; if(loan!=null){ Book bl=getBookById(loan.getBookId()); if(bl!=null) bl.setAvailable(false); loans.add(loan); } break;
                case "return": Loan lR=(Loan)a.oldValue; if(lR!=null){ Book bR=getBookById(lR.getBookId()); if(bR!=null) bR.setAvailable(true); loans.remove(lR); } break;
            }
        } finally { recording=true; }
        undoStack.push(a);
    }

    // ---------------- Helpers ----------------
    private Book copyBook(Book b) { return b==null?null:new Book(b); }
    private Member copyMember(Member m) { return m==null?null:new Member(m); }
}
