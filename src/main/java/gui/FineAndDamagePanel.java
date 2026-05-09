package gui;

import dao.CustomerDAO;
import dao.FineAndDamageDAO;
import dao.VehicleDAO;
import models.Customer;
import models.FinesAndDamages;
import models.Vehicle;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FineAndDamagePanel extends JPanel {

    private FineAndDamageDAO fineDAO;
    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; // ARAMA İÇİN EKLENDİ

    private final Color bgColor = new Color(30, 30, 30);
    private final Color fgColor = new Color(220, 220, 220);
    private final Color inputBg = new Color(60, 60, 60);

    private JComboBox<Vehicle> cbAraclar;
    private JComboBox<Customer> cbMusteriler;
    private JTextField txtTarih, txtTutar, txtAciklama;
    private JCheckBox chkOdendi;

    public FineAndDamagePanel() {
        fineDAO = new FineAndDamageDAO();
        vehicleDAO = new VehicleDAO();
        customerDAO = new CustomerDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(bgColor);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. ÜST KISIM: Form
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBackground(bgColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(fgColor), "Yeni Ceza veya Hasar Kaydı", 0, 0, null, fgColor));

        cbAraclar = new JComboBox<>();
        cbMusteriler = new JComboBox<>();
        aracVeMusterileriYukle();

        txtTarih = createTextField();
        txtTarih.setText(LocalDate.now().toString());
        txtTutar = createTextField();
        txtAciklama = createTextField();
        chkOdendi = new JCheckBox("Peşin Tahsil Edildi");
        chkOdendi.setBackground(bgColor);
        chkOdendi.setForeground(new Color(46, 139, 87));
        chkOdendi.setFocusPainted(false);

        formPanel.add(createLabel("Müşteri Seç:")); formPanel.add(cbMusteriler);
        formPanel.add(createLabel("Araç Seç:")); formPanel.add(cbAraclar);
        formPanel.add(createLabel("Tarih (YYYY-AA-GG):")); formPanel.add(txtTarih);
        formPanel.add(createLabel("Tutar (TL):")); formPanel.add(txtTutar);
        formPanel.add(createLabel("Açıklama:")); formPanel.add(txtAciklama);
        formPanel.add(chkOdendi);
        formPanel.add(new JLabel(""));

        JButton btnKaydet = new JButton("Kaydı Oluştur");
        btnKaydet.setBackground(new Color(178, 34, 34));
        btnKaydet.setForeground(Color.WHITE);
        btnKaydet.setFocusPainted(false);
        btnKaydet.addActionListener(e -> kayitEkle());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(bgColor);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnKaydet, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // 2. ORTA KISIM: Arama Çubuğu ve Tablo
        JPanel aramaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaPaneli.setBackground(bgColor);

        JLabel lblAra = createLabel("Tabloda Ara (Açıklama, Durum vb.): ");
        lblAra.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField txtArama = createTextField();
        txtArama.setPreferredSize(new Dimension(250, 30));

        aramaPaneli.add(lblAra);
        aramaPaneli.add(txtArama);

        String[] columns = {"ID", "Araç ID", "Müşteri ID", "Tarih", "Tutar", "Açıklama", "Durum"};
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

        add(centerPanel, BorderLayout.CENTER); // Paneli ana ekrana ekledik
        tabloyuDoldur();

        // 3. ALT KISIM: Güncelleme Butonu
        JButton btnOdemeAl = new JButton("Seçili Cezayı 'Ödendi' Olarak İşaretle");
        btnOdemeAl.setBackground(new Color(70, 130, 180));
        btnOdemeAl.setForeground(Color.WHITE);
        btnOdemeAl.setFont(new Font("Arial", Font.BOLD, 14));
        btnOdemeAl.setFocusPainted(false);
        btnOdemeAl.setPreferredSize(new Dimension(100, 40));
        btnOdemeAl.addActionListener(e -> odemeAl());

        add(btnOdemeAl, BorderLayout.SOUTH);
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

    private void aracVeMusterileriYukle() {
        List<Vehicle> araclar = vehicleDAO.getAllVehicles();
        for (Vehicle v : araclar) { cbAraclar.addItem(v); }
        List<Customer> musteriler = customerDAO.getAllCustomers();
        for (Customer c : musteriler) { cbMusteriler.addItem(c); }
    }

    private void kayitEkle() {
        try {
            Vehicle secilenArac = (Vehicle) cbAraclar.getSelectedItem();
            Customer secilenMusteri = (Customer) cbMusteriler.getSelectedItem();

            if (secilenArac == null || secilenMusteri == null) {
                JOptionPane.showMessageDialog(this, "Lütfen araç ve müşteri seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate tarih = LocalDate.parse(txtTarih.getText());
            double tutar = Double.parseDouble(txtTutar.getText());
            String aciklama = txtAciklama.getText();
            boolean odendiMi = chkOdendi.isSelected();

            if(aciklama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen bir açıklama girin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            FinesAndDamages yeniKayit = new FinesAndDamages(secilenArac.getVehicleId(), secilenMusteri.getCustomerId(), tarih, tutar, aciklama, odendiMi);

            if (fineDAO.addRecord(yeniKayit)) {
                JOptionPane.showMessageDialog(this, "Kayıt başarıyla eklendi!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                tabloyuDoldur();
                txtTutar.setText("");
                txtAciklama.setText("");
                chkOdendi.setSelected(false);
            } else {
                JOptionPane.showMessageDialog(this, "Kayıt eklenirken hata oluştu.", "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } catch (DateTimeParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tarih veya tutar formatı hatalı!", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void odemeAl() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tahsil edilecek kaydı seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int recordId = (int) tableModel.getValueAt(selectedRow, 0);
        String durum = (String) tableModel.getValueAt(selectedRow, 6);

        if (durum.equals("Ödendi")) {
            JOptionPane.showMessageDialog(this, "Bu kayıt zaten ödenmiş!", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int onay = JOptionPane.showConfirmDialog(this, "Seçili kaydı 'Ödendi' olarak güncellemek istiyor musunuz?", "Onay", JOptionPane.YES_NO_OPTION);

        if (onay == JOptionPane.YES_OPTION) {
            if (fineDAO.payFine(recordId)) {
                JOptionPane.showMessageDialog(this, "Ödeme kaydedildi!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                tabloyuDoldur();
            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme hatası.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tabloyuDoldur() {
        tableModel.setRowCount(0);
        List<FinesAndDamages> kayitlar = fineDAO.getAllRecords();
        for (FinesAndDamages f : kayitlar) {
            Object[] row = {
                    f.getRecordId(), f.getVehicleId(), f.getCustomerId(),
                    f.getIssueDate(), f.getAmount() + " TL", f.getDescription(),
                    f.isPaid() ? "Ödendi" : "Bekliyor"
            };
            tableModel.addRow(row);
        }
    }
}