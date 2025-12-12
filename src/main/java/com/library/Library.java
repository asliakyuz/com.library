package main.java.com.library;

import java.util.*;

public class Library {

    private int nextBookId = 1;
    private int nextMemberId = 1;

    private final AVLTree<Book> booksByTitle = new AVLTree<>();
    private final Map<Integer, Book> booksById = new HashMap<>();
    private final Map<Integer, Member> membersById = new HashMap<>();
    private final Map<Integer, Loan> loans = new HashMap<>();

    public Book addBook(String title, String author, int year) {
        Book b = new Book(nextBookId++, title, author, year, true);
        booksByTitle.insert(b);
        booksById.put(b.getId(), b);
        return b;
    }

    public boolean removeBookById(int id) {
        Book b = booksById.get(id);
        if (b == null) return false;
        booksByTitle.delete(b);
        booksById.remove(id);
        loans.remove(id);
        return true;
    }

    public Book getBookById(int id) {
        return booksById.get(id);
    }

    public void updateBook(int id, String title, String author, int year) {
        Book b = booksById.get(id);
        if (b != null) {
            booksByTitle.delete(b);
            b.setTitle(title);
            b.setAuthor(author);
            b.setYear(year);
            booksByTitle.insert(b);
        }
    }

    public Member addMember(String name, String email) {
        Member m = new Member(nextMemberId++, name, email);
        membersById.put(m.getId(), m);
        return m;
    }

    public Member getMemberById(int id) {
        return membersById.get(id);
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(membersById.values());
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(booksById.values());
    }

    public List<Book> searchByTitle(String title) {
        return booksByTitle.searchByPredicate(b -> b.getTitle().toLowerCase().contains(title.toLowerCase()));
    }

    public List<Book> searchByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book b : booksById.values()) {
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase())) result.add(b);
        }
        return result;
    }

    public List<Book> searchByYear(int year) {
        List<Book> result = new ArrayList<>();
        for (Book b : booksById.values()) {
            if (b.getYear() == year) result.add(b);
        }
        return result;
    }

    public String loanBook(int bookId, int memberId) {
        Book b = getBookById(bookId);
        Member m = getMemberById(memberId);
        if (b == null) return "Kitap bulunamadı.";
        if (m == null) return "Üye bulunamadı.";
        if (!b.isAvailable()) return "Kitap zaten ödünçte.";
        b.setAvailable(false);
        loans.put(bookId, new Loan(bookId, memberId));
        return "Kitap ödünç verildi.";
    }

    public String returnBook(int bookId) {
        Book b = getBookById(bookId);
        if (b == null) return "Kitap bulunamadı.";
        if (b.isAvailable()) return "Kitap zaten iade edilmiş.";
        b.setAvailable(true);
        loans.remove(bookId);
        return "Kitap iade alındı.";
    }

    public Loan getLoanByBookId(int bookId) {
        return loans.get(bookId);
    }

    public List<Loan> getLoans() {
        return new ArrayList<>(loans.values());
    }

    public List<Integer> findShortestPath(int startBookId, int targetBookId) {
        return new ArrayList<>(); // Örnek boş implementasyon
    }

    // ---------- AVLTree for Books ----------
    public static class AVLTree<T extends Comparable<T>> {
        private class Node {
            T key;
            Node left, right;
            int height;
            Node(T key) { this.key = key; height = 1; }
        }
        private Node root;

        public void insert(T key) { root = insert(root, key); }
        private Node insert(Node node, T key) {
            if (node == null) return new Node(key);
            if (key.compareTo(node.key) < 0) node.left = insert(node.left, key);
            else node.right = insert(node.right, key);
            node.height = 1 + Math.max(height(node.left), height(node.right));
            return balance(node);
        }

        public void delete(T key) { root = delete(root, key); }
        private Node delete(Node node, T key) {
            if (node == null) return null;
            if (key.compareTo(node.key) < 0) node.left = delete(node.left, key);
            else if (key.compareTo(node.key) > 0) node.right = delete(node.right, key);
            else {
                if (node.left == null) return node.right;
                if (node.right == null) return node.left;
                Node min = minValueNode(node.right);
                node.key = min.key;
                node.right = delete(node.right, min.key);
            }
            node.height = 1 + Math.max(height(node.left), height(node.right));
            return balance(node);
        }

        private Node minValueNode(Node node) {
            Node current = node;
            while (current.left != null) current = current.left;
            return current;
        }

        private int height(Node n) { return n == null ? 0 : n.height; }

        private int getBalance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

        private Node balance(Node n) {
            int balance = getBalance(n);
            if (balance > 1) {
                if (getBalance(n.left) < 0) n.left = rotateLeft(n.left);
                return rotateRight(n);
            }
            if (balance < -1) {
                if (getBalance(n.right) > 0) n.right = rotateRight(n.right);
                return rotateLeft(n);
            }
            return n;
        }

        private Node rotateRight(Node y) {
            Node x = y.left;
            Node T2 = x.right;
            x.right = y; y.left = T2;
            y.height = 1 + Math.max(height(y.left), height(y.right));
            x.height = 1 + Math.max(height(x.left), height(x.right));
            return x;
        }

        private Node rotateLeft(Node x) {
            Node y = x.right;
            Node T2 = y.left;
            y.left = x; x.right = T2;
            x.height = 1 + Math.max(height(x.left), height(x.right));
            y.height = 1 + Math.max(height(y.left), height(y.right));
            return y;
        }

        public List<T> inOrder() {
            List<T> list = new ArrayList<>();
            inOrder(root, list);
            return list;
        }

        private void inOrder(Node node, List<T> list) {
            if (node != null) {
                inOrder(node.left, list);
                list.add(node.key);
                inOrder(node.right, list);
            }
        }

        public List<T> searchByPredicate(java.util.function.Predicate<T> pred) {
            List<T> list = new ArrayList<>();
            searchByPredicate(root, list, pred);
            return list;
        }

        private void searchByPredicate(Node node, List<T> list, java.util.function.Predicate<T> pred) {
            if (node != null) {
                searchByPredicate(node.left, list, pred);
                if (pred.test(node.key)) list.add(node.key);
                searchByPredicate(node.right, list, pred);
            }
        }
    }
}
