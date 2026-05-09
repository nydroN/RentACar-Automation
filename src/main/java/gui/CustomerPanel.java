package gui;

import dao.CustomerDAO;
import models.Customer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private CustomerDAO customerDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private final Color bgColor = new Color(30, 30, 30);
    private final Color fgColor = new Color(220, 220, 220);
    private final Color inputBg = new Color(60, 60, 60);

    private JTextField txtTcNo, txtAdSoyad, txtTelefon;
    private JComboBox<String> cbEhliyet;
    private JCheckBox chkKaraListe;

    public CustomerPanel() {
        customerDAO = new CustomerDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(bgColor);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. ÜST KISIM: Form
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBackground(bgColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(fgColor), "Yeni Müşteri Ekle", 0, 0, null, fgColor));

        txtTcNo = createTextField();
        txtAdSoyad = createTextField();
        txtTelefon = createTextField();
        cbEhliyet = new JComboBox<>(new String[]{"A", "A1", "A2", "B", "B1", "C", "D", "E"});

        chkKaraListe = new JCheckBox("Kara Listede Mi?");
        chkKaraListe.setBackground(bgColor);
        chkKaraListe.setForeground(Color.RED);
        chkKaraListe.setFocusPainted(false);

        formPanel.add(createLabel("TC/Pasaport No:")); formPanel.add(txtTcNo);
        formPanel.add(createLabel("Ad Soyad:")); formPanel.add(txtAdSoyad);
        formPanel.add(createLabel("Telefon:")); formPanel.add(txtTelefon);
        formPanel.add(createLabel("Ehliyet Sınıfı:")); formPanel.add(cbEhliyet);
        formPanel.add(chkKaraListe);
        formPanel.add(new JLabel(""));

        JButton btnKaydet = new JButton("Müşteri Kaydet");
        btnKaydet.setBackground(new Color(46, 139, 87));
        btnKaydet.setForeground(Color.WHITE);
        btnKaydet.setFocusPainted(false);
        btnKaydet.addActionListener(e -> musteriKaydet());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(bgColor);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnKaydet, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // 2. ORTA KISIM: Arama ve Tablo
        JPanel aramaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaPaneli.setBackground(bgColor);

        JLabel lblAra = createLabel("Tabloda Ara (İsim, TC vb.): ");
        lblAra.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField txtArama = createTextField();
        txtArama.setPreferredSize(new Dimension(250, 30));

        aramaPaneli.add(lblAra);
        aramaPaneli.add(txtArama);

        String[] columns = {"ID", "TC/Pasaport", "Ad Soyad", "Telefon", "Ehliyet Sınıfı", "Kara Liste"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        table.setBackground(inputBg);
        table.setForeground(fgColor);
        table.getTableHeader().setBackground(new Color(45, 45, 45));
        table.getTableHeader().setForeground(Color.WHITE);

        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrele(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrele(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrele(); }

            private void filtrele() {
                String metin = txtArama.getText();
                if (metin.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + metin));
                }
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(bgColor);
        centerPanel.add(aramaPaneli, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER); // Ana ekrana ekledik
        tabloyuDoldur();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(fgColor);
        return lbl;
    }

    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setBackground(inputBg);
        txt.setForeground(fgColor);
        txt.setCaretColor(Color.WHITE);
        return txt;
    }

    private void musteriKaydet() {
        String tcNo = txtTcNo.getText();
        String adSoyad = txtAdSoyad.getText();
        String telefon = txtTelefon.getText();
        String ehliyet = cbEhliyet.getSelectedItem().toString();
        boolean karaListe = chkKaraListe.isSelected();

        if(tcNo.isEmpty() || adSoyad.isEmpty() || telefon.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Customer yeniMusteri = new Customer(tcNo, adSoyad, telefon, ehliyet, karaListe);

        if (customerDAO.addCustomer(yeniMusteri)) {
            JOptionPane.showMessageDialog(this, "Müşteri başarıyla eklendi!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            tabloyuDoldur();
            formuTemizle();
        } else {
            JOptionPane.showMessageDialog(this, "TC No sistemde kayıtlı olabilir.", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tabloyuDoldur() {
        tableModel.setRowCount(0);
        List<Customer> musteriler = customerDAO.getAllCustomers();
        for (Customer c : musteriler) {
            Object[] row = {
                    c.getCustomerId(),
                    c.getNationalId(),
                    c.getFullName(),
                    c.getPhoneNumber(),
                    c.getDriverLicenseClass(),
                    c.isBlacklisted() ? "Evet" : "Hayır"
            };
            tableModel.addRow(row);
        }
    }

    private void formuTemizle() {
        txtTcNo.setText("");
        txtAdSoyad.setText("");
        txtTelefon.setText("");
        chkKaraListe.setSelected(false);
    }
}