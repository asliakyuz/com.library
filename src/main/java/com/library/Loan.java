package main.java.com.library;

public class Loan {
    private final int bookId;
    private final int memberId;

    public Loan(int bookId, int memberId) {
        this.bookId = bookId;
        this.memberId = memberId;
    }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }

    @Override
    public String toString() {
        return "KitapID: " + bookId + " -> ÜyeID: " + memberId;
    }
}
