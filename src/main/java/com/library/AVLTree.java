package com.library;

import java.util.ArrayList;
import java.util.List;

// Library sınıfında iç içe sınıf olarak kullanıldığı için burayı basitleştirilmiş ve sadece interface'i bırakıyorum.
// Library sınıfı içindeki AVLTree implementasyonunu kullanacağız.
// Bu dosya, Library sınıfındaki iç içe sınıf ile çakışmayı önlemek için orijinal haliyle bırakıldı.
// Ancak Library sınıfındaki implementasyon, LibraryManager'ın ihtiyacı olan `searchByPredicate` metodunu içeriyor.
// Bu nedenle, main programda kullanılan *gerçek* AVLTree implementasyonu aşağıdaki Library.java içindeki olacaktır.

public class AVLTree<T extends Comparable<T>> {

    class Node {
        T data;
        Node left, right;
        int height;

        Node(T data) {
            this.data = data;
            height = 1;
        }
    }

    private Node root;

    public void insert(T data) {
        root = insert(root, data);
    }

    public void delete(T data) {
        root = delete(root, data);
    }

    public T search(T data) {
        Node n = searchNode(root, data);
        return n == null ? null : n.data;
    }

    public List<T> inOrder() {
        List<T> list = new ArrayList<>();
        inOrder(root, list);
        return list;
    }

    // Arama predicate'i eklenmiş hali (Library.AVLTree ile uyumlu olması için)
    public List<T> searchByPredicate(java.util.function.Predicate<T> pred) {
        List<T> list = new ArrayList<>();
        searchByPredicate(root, list, pred);
        return list;
    }

    private void searchByPredicate(Node node, List<T> list, java.util.function.Predicate<T> pred) {
        if (node != null) {
            searchByPredicate(node.left, list, pred);
            if (pred.test(node.data)) list.add(node.data);
            searchByPredicate(node.right, list, pred);
        }
    }

    // ---------- AVL Internal Methods (Orijinal hali) ----------
    private Node insert(Node node, T data) {
        if (node == null) return new Node(data);
        int cmp = data.compareTo(node.data);
        if (cmp < 0) node.left = insert(node.left, data);
        else if (cmp > 0) node.right = insert(node.right, data);
        else return node;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        return balance(node);
    }

    private Node delete(Node node, T data) {
        if (node == null) return null;
        int cmp = data.compareTo(node.data);
        if (cmp < 0) node.left = delete(node.left, data);
        else if (cmp > 0) node.right = delete(node.right, data);
        else {
            if (node.left == null) return node.right;
            else if (node.right == null) return node.left;
            Node minNode = minValueNode(node.right);
            node.data = minNode.data;
            node.right = delete(node.right, minNode.data);
        }
        
        if (node == null) return null; // Silme sonrası null kontrolü

        node.height = 1 + Math.max(height(node.left), height(node.right));
        return balance(node);
    }

    private Node searchNode(Node node, T data) {
        if (node == null) return null;
        int cmp = data.compareTo(node.data);
        if (cmp == 0) return node;
        else if (cmp < 0) return searchNode(node.left, data);
        else return searchNode(node.right, data);
    }

    private void inOrder(Node node, List<T> list) {
        if (node == null) return;
        inOrder(node.left, list);
        list.add(node.data);
        inOrder(node.right, list);
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    private int height(Node node) { return node == null ? 0 : node.height; }
    private int getBalance(Node node) { return node == null ? 0 : height(node.left) - height(node.right); }

    private Node balance(Node node) {
        int balance = getBalance(node);
        if (balance > 1) {
            if (getBalance(node.left) < 0) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1) {
            if (getBalance(node.right) > 0) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = 1 + Math.max(height(y.left), height(y.right));
        x.height = 1 + Math.max(height(x.left), height(x.right));
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = 1 + Math.max(height(x.left), height(x.right));
        y.height = 1 + Math.max(height(y.left), height(y.right));
        return y;
    }
}