package com.library;

public class Main {
    public static void main(String[] args) {
        // Swing GUI'nin güvenli bir şekilde başlatılması
        javax.swing.SwingUtilities.invokeLater(() -> new LibraryGUI());
    }
}