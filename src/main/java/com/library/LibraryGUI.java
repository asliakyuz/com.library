package com.library;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LibraryGUI extends JFrame {

    private final LibraryManager manager = new LibraryManager();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea infoArea;
    private final JTextField searchField;

    public LibraryGUI() {
        setTitle("Kütüphane Yönetimi (AVL, Merge/Quick Sort, BFS, Stack/Queue)");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Üst panel: Arama ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(30);
        JButton btnTitle = new JButton("Başlığa Göre Ara (AVL)");
        JButton btnAuthor = new JButton("Yazara Göre Ara");
        JButton btnYear = new JButton("Yıla Göre Ara");
        JButton btnShowAll = new JButton("Tümünü Göster");

        top.add(new JLabel("Ara:"));
        top.add(searchField);
        top.add(btnTitle);
        top.add(btnAuthor);
        top.add(btnYear);
        top.add(btnShowAll);
        add(top, BorderLayout.NORTH);

        // --- Ortadaki tablo ---
        String[] cols = {"ID", "Başlık", "Yazar", "Yıl", "Durum"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Sol menü ---
        JPanel left = new JPanel(new GridLayout(0, 1, 6, 6));
        JButton btnAdd = new JButton("Kitap Ekle");
        JButton btnUpdate = new JButton("Güncelle");
        JButton btnDelete = new JButton("Sil");
        JButton btnLoan = new JButton("Kitap Ödünç Ver");
        JButton btnReturn = new JButton("Kitap İade Al");
        JButton btnAddMember = new JButton("Üye Ekle");
        JButton btnListMembers = new JButton("Üyeleri Göster");
        JButton btnUndo = new JButton("Geri Al (Stack)");
        JButton btnRedo = new JButton("Yinele (Stack)");
        JButton btnSortTitle = new JButton("Başlığa Göre Sırala (MergeSort)");
        JButton btnSortAuthor = new JButton("Yazara Göre Sırala (MergeSort)");
        JButton btnSortYear = new JButton("Yıla Göre Sırala (QuickSort)");
        JButton btnShowLoans = new JButton("Ödünçteki Kitaplar");
        JButton btnFindPath = new JButton("En Kısa Kitap Yolu (BFS)");
        JButton btnBinarySearch = new JButton("Başlığa Göre İkili Ara (Binary Search)");
        JButton btnShowAnalysis = new JButton("Uzay/Zaman Analizi Göster");

        left.add(btnAdd); left.add(btnUpdate); left.add(btnDelete);
        left.add(btnLoan); left.add(btnReturn); left.add(btnAddMember);
        left.add(btnListMembers); left.add(new JSeparator());
        left.add(btnUndo); left.add(btnRedo); left.add(new JSeparator());
        left.add(btnSortTitle); left.add(btnSortAuthor); left.add(btnSortYear);
        left.add(btnShowLoans); left.add(btnFindPath);
        left.add(btnBinarySearch);
        left.add(btnShowAnalysis);

        add(left, BorderLayout.WEST);

        // --- Alt panel: Bilgi alanı ---
        infoArea = new JTextArea(4, 80);
        infoArea.setEditable(false);
        add(new JScrollPane(infoArea), BorderLayout.SOUTH);

        // --- Başlangıçta tabloyu doldur ---
        refreshTable(manager.getAllBooksSortedByTitle());
        infoArea.setText("Kütüphane Sistemi Başlatıldı. Toplam " + manager.getAllBooksSortedByTitle().size() + " kitap yüklendi.");

        // --- Listenerlar ---
        btnShowAll.addActionListener(e -> {
            refreshTable(manager.getAllBooksSortedByTitle());
            infoArea.setText("Tüm kitaplar gösterildi.");
        });

        btnTitle.addActionListener(e -> {
            List<Book> res = manager.searchByTitle(searchField.getText());
            refreshTable(res);
            infoArea.setText("Başlığa göre arandı (AVL Traversal): " + searchField.getText());
        });

        btnAuthor.addActionListener(e -> {
            List<Book> res = manager.searchByAuthor(searchField.getText());
            refreshTable(res);
            infoArea.setText("Yazara göre arandı: " + searchField.getText());
        });

        btnYear.addActionListener(e -> {
            try {
                int year = Integer.parseInt(searchField.getText().trim());
                List<Book> res = manager.searchByYear(year);
                refreshTable(res);
                infoArea.setText("Yıla göre arandı: " + year);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçerli bir yıl girin.");
            }
        });

        btnAdd.addActionListener(e -> {
            Book b = addBookDialog();
            if (b != null) {
                manager.addBook(b.getTitle(), b.getAuthor(), b.getYear());
                refreshTable(manager.getAllBooksSortedByTitle());
                infoArea.setText("Kitap eklendi: " + b.getTitle());
            }
        });

        btnUpdate.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel == -1) { JOptionPane.showMessageDialog(this, "Güncellemek için satır seçin."); return; }
            try {
                int id = (int) tableModel.getValueAt(sel, 0);
                Book existing = manager.getBookById(id);
                Book updated = updateBookDialog(existing);
                if (updated != null) {
                    manager.updateBook(id, updated.getTitle(), updated.getAuthor(), updated.getYear());
                    refreshTable(manager.getAllBooksSortedByTitle());
                    infoArea.setText("Güncellendi: ID " + id);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hatalı satır seçimi.");
            }
        });

        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel == -1) { JOptionPane.showMessageDialog(this, "Silmek için satır seçin."); return; }
            try {
                int id = (int) tableModel.getValueAt(sel, 0);
                if (JOptionPane.showConfirmDialog(this, "ID " + id + " silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    manager.removeBookById(id);
                    refreshTable(manager.getAllBooksSortedByTitle());
                    infoArea.setText("Silindi: ID " + id);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hatalı satır seçimi.");
            }
        });

        btnLoan.addActionListener(e -> {
            try {
                int bid = Integer.parseInt(JOptionPane.showInputDialog(this, "Ödünç alınacak kitap ID:"));
                int mid = Integer.parseInt(JOptionPane.showInputDialog(this, "Üye ID:"));
                String res = manager.loanBook(bid, mid);
                refreshTable(manager.getAllBooksSortedByTitle());
                infoArea.setText(res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçersiz ID girildi.");
            }
        });

        btnReturn.addActionListener(e -> {
            try {
                int bid = Integer.parseInt(JOptionPane.showInputDialog(this, "İade edilecek kitap ID:"));
                String res = manager.returnBook(bid);
                refreshTable(manager.getAllBooksSortedByTitle());
                infoArea.setText(res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçersiz ID girildi.");
            }
        });

        btnAddMember.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Üye adı:");
            if (name != null && !name.trim().isEmpty()) {
                manager.addMember(name.trim(), "");
                infoArea.setText("Üye eklendi: " + name);
            }
        });

        btnListMembers.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Üyeler:\n");
            for (Member m : manager.getAllMembers()) sb.append(m).append("\n");
            JOptionPane.showMessageDialog(this, sb.length() == 9 ? "Üye yok." : sb.toString());
        });

        btnUndo.addActionListener(e -> {
            if (!manager.canUndo()) { JOptionPane.showMessageDialog(this, "Geri alınacak işlem yok."); return; }
            manager.undo();
            refreshTable(manager.getAllBooksSortedByTitle());
            infoArea.setText("İşlem geri alındı (Stack Pop/Unexecute).");
        });

        btnRedo.addActionListener(e -> {
            if (!manager.canRedo()) { JOptionPane.showMessageDialog(this, "Yinelecek işlem yok."); return; }
            manager.redo();
            refreshTable(manager.getAllBooksSortedByTitle());
            infoArea.setText("İşlem yeniden uygulandı (Stack Pop/Execute).");
        });

        btnSortTitle.addActionListener(e -> {
            refreshTable(manager.getAllBooksSortedByTitle());
            infoArea.setText("Kitaplar ada göre Mergesort ile sıralandı.");
        });

        btnSortAuthor.addActionListener(e -> {
            refreshTable(manager.getAllBooksSortedByAuthor());
            infoArea.setText("Kitaplar yazara göre Mergesort ile sıralandı.");
        });

        btnSortYear.addActionListener(e -> {
            refreshTable(manager.getAllBooksSortedByYear());
            infoArea.setText("Kitaplar yıla göre Quicksort ile sıralandı.");
        });

        btnShowLoans.addActionListener(e -> {
            StringBuilder sb = new StringBuilder("Ödünçteki Kitaplar:\n");
            for (Loan l : manager.getLoans()) {
                Book b = manager.getBookById(l.getBookId());
                Member m = manager.getMemberById(l.getMemberId());
                sb.append(b != null ? b.getTitle() : "Bilinmeyen Kitap")
                    .append(" -> ")
                    .append(m != null ? m.getName() : "Bilinmeyen Üye")
                    .append("\n");
            }
            JOptionPane.showMessageDialog(this, sb.length() == 21 ? "Ödünçte kitap yok." : sb.toString());
        });

        btnFindPath.addActionListener(e -> {
            try {
                int start = Integer.parseInt(JOptionPane.showInputDialog(this, "Başlangıç kitap ID:"));
                int target = Integer.parseInt(JOptionPane.showInputDialog(this, "Hedef kitap ID:"));
                List<Integer> path = manager.findShortestPath(start, target);
                String result = path.isEmpty() ? "Yol bulunamadı." : "En kısa yol: " + path + " (Yazar/Yıl Komşuluğu, BFS)";
                JOptionPane.showMessageDialog(this, result);
                infoArea.setText("BFS ile yol arandı: " + result);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Geçersiz ID.");
            }
        });
        
        btnBinarySearch.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Aranacak Kitap Başlığı:");
            if (title != null && !title.trim().isEmpty()) {
                Book b = manager.binarySearchByTitle(title.trim());
                if (b != null) {
                    refreshTable(List.of(b));
                    infoArea.setText("Başlık Binary Search ile bulundu: " + b.getTitle());
                } else {
                    JOptionPane.showMessageDialog(this, "Kitap bulunamadı.");
                    infoArea.setText("Binary Search: Kitap bulunamadı.");
                }
            }
        });
        
        btnShowAnalysis.addActionListener(e -> {
            String analysis = manager.getAnalysisTable();
            JTextArea textArea = new JTextArea(analysis);
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new java.awt.Dimension(700, 300));
            JOptionPane.showMessageDialog(this, scrollPane, "Zaman/Uzay Karmaşıklığı Analizi", JOptionPane.INFORMATION_MESSAGE);
        });


        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- Dialoglar ---
    private Book addBookDialog() {
        JTextField titleF = new JTextField();
        JTextField authorF = new JTextField();
        JTextField yearF = new JTextField();
        Object[] form = {"Başlık:", titleF, "Yazar:", authorF, "Yıl:", yearF};
        if (JOptionPane.showConfirmDialog(this, form, "Yeni Kitap Ekle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String t = titleF.getText().trim();
                String a = authorF.getText().trim();
                int y = Integer.parseInt(yearF.getText().trim());
                if (t.isEmpty() || a.isEmpty() || y <= 0) throw new IllegalArgumentException();
                return new Book(0, t, a, y);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Geçersiz veri. Başlık, Yazar boş olamaz ve Yıl geçerli bir sayı olmalıdır."); }
        }
        return null;
    }

    private Book updateBookDialog(Book existing) {
        if (existing == null) return null;
        JTextField titleF = new JTextField(existing.getTitle());
        JTextField authorF = new JTextField(existing.getAuthor());
        JTextField yearF = new JTextField(String.valueOf(existing.getYear()));
        Object[] form = {"Başlık:", titleF, "Yazar:", authorF, "Yıl:", yearF};
        if (JOptionPane.showConfirmDialog(this, form, "Kitap Güncelle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                String t = titleF.getText().trim();
                String a = authorF.getText().trim();
                int y = Integer.parseInt(yearF.getText().trim());
                if (t.isEmpty() || a.isEmpty() || y <= 0) throw new IllegalArgumentException();
                return new Book(existing.getId(), t, a, y, existing.isAvailable());
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Geçersiz veri. Başlık, Yazar boş olamaz ve Yıl geçerli bir sayı olmalıdır."); }
        }
        return null;
    }

    private void refreshTable(List<Book> list) {
        tableModel.setRowCount(0);
        for (Book b : list)
            tableModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getYear(), b.isAvailable() ? "Uygun" : "Ödünçte"});
    }
}