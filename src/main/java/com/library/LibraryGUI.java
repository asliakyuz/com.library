package main.java.com.library;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LibraryGUI extends JFrame {

    private final Library library = new Library();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea infoArea;
    private final JTextArea historyArea; // Son işlemler
    private final JTextField searchField;

    public LibraryGUI() {
        setTitle("Kütüphane Yönetimi");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top panel
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(30);
        JButton btnTitle = new JButton("Başlığa Göre Ara");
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

        // Center table
        String[] cols = {"ID", "Başlık", "Yazar", "Yıl", "Durum"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Left menu
        JPanel left = new JPanel();
        left.setLayout(new GridLayout(0, 1, 6, 6));
        JButton btnAdd = new JButton("Kitap Ekle");
        JButton btnUpdate = new JButton("Güncelle");
        JButton btnDelete = new JButton("Sil");
        JButton btnLoan = new JButton("Kitap Ödünç Ver");
        JButton btnReturn = new JButton("Kitap İade Al");
        JButton btnAddMember = new JButton("Üye Ekle");
        JButton btnListMembers = new JButton("Üyeleri Göster");
        JButton btnUndo = new JButton("Geri Al");
        JButton btnRedo = new JButton("Yinele");
        JButton btnSortTitle = new JButton("Başlığa Göre Sırala");
        JButton btnSortAuthor = new JButton("Yazara Göre Sırala");
        JButton btnSortYear = new JButton("Yıla Göre Sırala");
        JButton btnShowLoans = new JButton("Ödünçteki Kitaplar");

        left.add(btnAdd); left.add(btnUpdate); left.add(btnDelete);
        left.add(btnLoan); left.add(btnReturn); left.add(btnAddMember);
        left.add(btnListMembers); left.add(new JSeparator());
        left.add(btnUndo); left.add(btnRedo);
        left.add(new JSeparator());
        left.add(btnSortTitle); left.add(btnSortAuthor); left.add(btnSortYear);
        left.add(btnShowLoans);

        add(left, BorderLayout.WEST);

        // Bottom panel
        JPanel bottom = new JPanel(new GridLayout(1, 2));
        infoArea = new JTextArea(4, 50);
        infoArea.setEditable(false);
        historyArea = new JTextArea(4, 50);
        historyArea.setEditable(false);
        JScrollPane infoScroll = new JScrollPane(infoArea);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        infoScroll.setBorder(BorderFactory.createTitledBorder("Bilgi"));
        historyScroll.setBorder(BorderFactory.createTitledBorder("Son İşlemler"));
        bottom.add(infoScroll);
        bottom.add(historyScroll);
        add(bottom, BorderLayout.SOUTH);

        // Initial fill
        refreshTable(library.getAllBooksSortedByTitle());

        // Listeners
        btnShowAll.addActionListener(e -> {
            refreshTable(library.getAllBooksSortedByTitle());
            appendHistory("Tüm kitaplar görüntülendi.");
        });

        btnTitle.addActionListener(e -> {
            List<Book> res = library.searchByTitle(searchField.getText());
            refreshTable(res);
            infoArea.setText("Başlığa göre arandı: " + searchField.getText());
            appendHistory("Başlığa göre arama: " + searchField.getText());
        });

        btnAuthor.addActionListener(e -> {
            List<Book> res = library.searchByAuthor(searchField.getText());
            refreshTable(res);
            infoArea.setText("Yazara göre arandı: " + searchField.getText());
            appendHistory("Yazara göre arama: " + searchField.getText());
        });

        btnYear.addActionListener(e -> {
            String t = searchField.getText().trim();
            try {
                int year = Integer.parseInt(t);
                refreshTable(library.searchByYear(year));
                infoArea.setText("Yıla göre arandı: " + year);
                appendHistory("Yıla göre arama: " + year);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Lütfen geçerli bir yıl girin.");
            }
        });

        // Kitap işlemleri
        btnAdd.addActionListener(e -> {
            Book b = addBookDialog();
            if(b!=null) {
                library.addBook(b.getTitle(), b.getAuthor(), b.getYear());
                refreshTable(library.getAllBooksSortedByTitle());
                infoArea.setText("Kitap eklendi: " + b.getTitle());
                appendHistory("Kitap eklendi: " + b.getTitle());
            }
        });

        btnUpdate.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if(sel==-1){ JOptionPane.showMessageDialog(this,"Güncellemek için satır seçin."); return; }
            int id = (int)tableModel.getValueAt(sel,0);
            Book existing = library.getBookById(id);
            Book updated = updateBookDialog(existing);
            if(updated!=null){
                library.updateBook(id, updated.getTitle(), updated.getAuthor(), updated.getYear());
                refreshTable(library.getAllBooksSortedByTitle());
                infoArea.setText("Güncellendi: ID " + id);
                appendHistory("Kitap güncellendi: ID " + id);
            }
        });

        btnDelete.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if(sel==-1){ JOptionPane.showMessageDialog(this,"Silmek için satır seçin."); return; }
            int id = (int)tableModel.getValueAt(sel,0);
            int ok = JOptionPane.showConfirmDialog(this,"ID "+id+" silinsin mi?","Onay",JOptionPane.YES_NO_OPTION);
            if(ok==JOptionPane.YES_OPTION){
                Book b = library.getBookById(id);
                library.removeBookById(id);
                refreshTable(library.getAllBooksSortedByTitle());
                infoArea.setText("Silindi: ID " + id);
                appendHistory("Kitap silindi: " + (b!=null?b.getTitle():"ID "+id));
            }
        });

        // Ödünç işlemleri
        btnLoan.addActionListener(e -> {
            String b = JOptionPane.showInputDialog(this,"Ödünç alınacak kitap ID:");
            String m = JOptionPane.showInputDialog(this,"Üye ID:");
            try{
                int bid = Integer.parseInt(b);
                int mid = Integer.parseInt(m);
                String res = library.loanBook(bid, mid);
                refreshTable(library.getAllBooksSortedByTitle());
                infoArea.setText(res);
                appendHistory("Ödünç işlemi: KitapID "+bid+" ÜyeID "+mid+" -> "+res);
            } catch(Exception ex){ JOptionPane.showMessageDialog(this,"Geçersiz ID girildi."); }
        });

        btnReturn.addActionListener(e -> {
            String b = JOptionPane.showInputDialog(this,"İade edilecek kitap ID:");
            try{
                int bid = Integer.parseInt(b);
                String res = library.returnBook(bid);
                refreshTable(library.getAllBooksSortedByTitle());
                infoArea.setText(res);
                appendHistory("İade işlemi: KitapID "+bid+" -> "+res);
            } catch(Exception ex){ JOptionPane.showMessageDialog(this,"Geçersiz ID girildi."); }
        });

        // Üye işlemleri
        btnAddMember.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this,"Üye adı:");
            if(name!=null && !name.trim().isEmpty()){
                Member m = library.addMember(name.trim(),"");
                infoArea.setText("Üye eklendi: "+m);
                appendHistory("Üye eklendi: "+m);
            }
        });

        btnListMembers.addActionListener(e -> {
            List<Member> members = library.getMembersSortedByName();
            StringBuilder sb = new StringBuilder();
            for(Member m: members) sb.append(m).append("\n");
            JOptionPane.showMessageDialog(this, sb.length()==0?"Üye yok.":sb.toString());
        });

        // Undo/Redo
        btnUndo.addActionListener(e -> {
            if(!library.canUndo()){ JOptionPane.showMessageDialog(this,"Geri alınacak işlem yok."); return; }
            library.undo();
            refreshTable(library.getAllBooksSortedByTitle());
            infoArea.setText("İşlem geri alındı.");
            appendHistory("İşlem geri alındı.");
        });

        btnRedo.addActionListener(e -> {
            if(!library.canRedo()){ JOptionPane.showMessageDialog(this,"Yinelecek işlem yok."); return; }
            library.redo();
            refreshTable(library.getAllBooksSortedByTitle());
            infoArea.setText("İşlem yeniden uygulandı.");
            appendHistory("İşlem yeniden uygulandı.");
        });

        // Sıralama ve ödünçteki kitaplar
        btnSortTitle.addActionListener(e -> {
            List<Book> sorted = library.getAllBooksSortedByTitle();
            refreshTable(sorted);
            infoArea.setText("Kitaplar ada göre sıralandı.");
            appendHistory("Kitaplar ada göre sıralandı.");
        });

        btnSortAuthor.addActionListener(e -> {
            List<Book> all = library.getAllBooksSortedByAuthor();
            refreshTable(all);
            infoArea.setText("Kitaplar yazara göre sıralandı.");
            appendHistory("Kitaplar yazara göre sıralandı.");
        });

        btnSortYear.addActionListener(e -> {
            List<Book> all = library.getAllBooksSortedByYear();
            refreshTable(all);
            infoArea.setText("Kitaplar yıla göre sıralandı.");
            appendHistory("Kitaplar yıla göre sıralandı.");
        });

        btnShowLoans.addActionListener(e -> {
            List<Loan> loans = library.getLoans();
            if(loans.isEmpty()){ JOptionPane.showMessageDialog(this,"Ödünçte kitap yok."); return; }
            StringBuilder sb = new StringBuilder();
            for(Loan l: loans){
                Book b = library.getBookById(l.getBookId());
                Member m = library.getMemberById(l.getMemberId());
                sb.append(b!=null?b.getTitle():"Bilinmeyen Kitap")
                  .append(" -> ")
                  .append(m!=null?m.getName():"Bilinmeyen Üye")
                  .append("\n");
            }
            JOptionPane.showMessageDialog(this,sb.toString());
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------------- Yardımcı Metodlar ----------------
    private void appendHistory(String text){
        historyArea.append(text+"\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private Book addBookDialog(){
        JTextField titleF = new JTextField();
        JTextField authorF = new JTextField();
        JTextField yearF = new JTextField();
        Object[] form = {"Başlık:",titleF,"Yazar:",authorF,"Yıl:",yearF};
        int res = JOptionPane.showConfirmDialog(this,form,"Yeni Kitap",JOptionPane.OK_CANCEL_OPTION);
        if(res==JOptionPane.OK_OPTION){
            try{
                String t = titleF.getText().trim();
                String a = authorF.getText().trim();
                int y = Integer.parseInt(yearF.getText().trim());
                if(t.isEmpty()||a.isEmpty()) throw new IllegalArgumentException();
                return new Book(0,t,a,y);
            }catch(Exception ex){ JOptionPane.showMessageDialog(this,"Geçersiz veri."); }
        }
        return null;
    }

    private Book updateBookDialog(Book existing){
        if(existing==null) return null;
        JTextField titleF = new JTextField(existing.getTitle());
        JTextField authorF = new JTextField(existing.getAuthor());
        JTextField yearF = new JTextField(String.valueOf(existing.getYear()));
        Object[] form = {"Başlık:",titleF,"Yazar:",authorF,"Yıl:",yearF};
        int res = JOptionPane.showConfirmDialog(this,form,"Kitap Güncelle",JOptionPane.OK_CANCEL_OPTION);
        if(res==JOptionPane.OK_OPTION){
            try{
                String t = titleF.getText().trim();
                String a = authorF.getText().trim();
                int y = Integer.parseInt(yearF.getText().trim());
                if(t.isEmpty()||a.isEmpty()) throw new IllegalArgumentException();
                return new Book(existing.getId(),t,a,y,existing.isAvailable());
            }catch(Exception ex){ JOptionPane.showMessageDialog(this,"Geçersiz veri."); }
        }
        return null;
    }

    private void refreshTable(List<Book> list){
        tableModel.setRowCount(0);
        for(Book b: list){
            tableModel.addRow(new Object[]{b.getId(),b.getTitle(),b.getAuthor(),b.getYear(),b.isAvailable()?"Uygun":"Ödünçte"});
        }
    }
}
