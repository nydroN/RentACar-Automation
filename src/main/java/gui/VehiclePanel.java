package gui;

import dao.VehicleDAO;
import models.Vehicle;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class VehiclePanel extends JPanel {

    private VehicleDAO vehicleDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter; // ARAMA İÇİN EKLENDİ

    // Renk Paleti (Dark Mode)
    private final Color bgColor = new Color(30, 30, 30);
    private final Color fgColor = new Color(220, 220, 220);
    private final Color inputBg = new Color(60, 60, 60);

    // Form Elemanları
    private JTextField txtPlaka, txtMarka, txtModel, txtYil, txtFiyat;
    private JComboBox<String> cbVites, cbYakit, cbDurum;

    public VehiclePanel() {
        vehicleDAO = new VehicleDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(bgColor);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. ÜST KISIM: Araç Ekleme Formu
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        formPanel.setBackground(bgColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(fgColor), "Yeni Araç Ekle", 0, 0, null, fgColor));

        txtPlaka = createTextField();
        txtMarka = createTextField();
        txtModel = createTextField();
        txtYil = createTextField();
        txtFiyat = createTextField();

        cbVites = new JComboBox<>(new String[]{"Manuel", "Otomatik"});
        cbYakit = new JComboBox<>(new String[]{"Benzin", "Dizel", "Elektrik", "Hibrit"});
        cbDurum = new JComboBox<>(new String[]{"Available", "Rented", "Maintenance"});

        formPanel.add(createLabel("Plaka:")); formPanel.add(txtPlaka);
        formPanel.add(createLabel("Marka:")); formPanel.add(txtMarka);
        formPanel.add(createLabel("Model:")); formPanel.add(txtModel);
        formPanel.add(createLabel("Yıl:")); formPanel.add(txtYil);
        formPanel.add(createLabel("Vites:")); formPanel.add(cbVites);
        formPanel.add(createLabel("Yakıt:")); formPanel.add(cbYakit);
        formPanel.add(createLabel("Günlük Fiyat:")); formPanel.add(txtFiyat);
        formPanel.add(createLabel("Durum:")); formPanel.add(cbDurum);

        JButton btnKaydet = new JButton("Araç Kaydet");
        btnKaydet.setBackground(new Color(46, 139, 87));
        btnKaydet.setForeground(Color.WHITE);
        btnKaydet.setFocusPainted(false);
        btnKaydet.addActionListener(e -> araciKaydet());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(bgColor);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnKaydet, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // --- YENİ EKLENEN KISIM: ARAMA ÇUBUĞU (SEARCH BAR) ---
        JPanel aramaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaPaneli.setBackground(bgColor);

        JLabel lblAra = createLabel("Tabloda Ara (Plaka, Marka vb.): ");
        lblAra.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField txtArama = createTextField();
        txtArama.setPreferredSize(new Dimension(250, 30));

        aramaPaneli.add(lblAra);
        aramaPaneli.add(txtArama);
        // -----------------------------------------------------

        // 2. ORTA KISIM: Veri Tablosu (JTable)
        String[] columns = {"ID", "Plaka", "Marka", "Model", "Yıl", "Vites", "Yakıt", "Fiyat", "Durum"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        // Tablo Sorter (Filtreleme) Ayarı
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        table.setBackground(inputBg);
        table.setForeground(fgColor);
        table.getTableHeader().setBackground(new Color(45, 45, 45));
        table.getTableHeader().setForeground(Color.WHITE);

        // Arama kutusuna yazı yazıldıkça tabloyu anında filtreleyen dinleyici (Listener)
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrele(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrele(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrele(); }

            private void filtrele() {
                String metin = txtArama.getText();
                if (metin.trim().length() == 0) {
                    rowSorter.setRowFilter(null); // Kutu boşsa tüm tabloyu göster
                } else {
                    // (?i) komutu büyük/küçük harf duyarlılığını ortadan kaldırır
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + metin));
                }
            }
        });

        // Arama paneli ve Tabloyu birleştirip ekranın ortasına ekleme
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(bgColor);
        centerPanel.add(aramaPaneli, BorderLayout.NORTH); // Arama çubuğu tablonun üstünde
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER); // Tablo altta

        add(centerPanel, BorderLayout.CENTER);

        // Tabloyu veritabanından doldur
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

    private void araciKaydet() {
        try {
            String plaka = txtPlaka.getText();
            String marka = txtMarka.getText();
            String model = txtModel.getText();
            int yil = Integer.parseInt(txtYil.getText());
            String vites = cbVites.getSelectedItem().toString();
            String yakit = cbYakit.getSelectedItem().toString();
            double fiyat = Double.parseDouble(txtFiyat.getText());
            String durum = cbDurum.getSelectedItem().toString();

            Vehicle yeniArac = new Vehicle(plaka, marka, model, yil, vites, yakit, fiyat, durum) {};

            if (vehicleDAO.addVehicle(yeniArac)) {
                JOptionPane.showMessageDialog(this, "Araç başarıyla eklendi!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                tabloyuDoldur();
                formuTemizle();
            } else {
                JOptionPane.showMessageDialog(this, "Araç eklenemedi! Plakayı kontrol edin.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen Yıl ve Fiyat alanlarına sadece sayı giriniz!", "Hata", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tabloyuDoldur() {
        tableModel.setRowCount(0);
        List<Vehicle> araclar = vehicleDAO.getAllVehicles();
        for (Vehicle v : araclar) {
            Object[] row = {
                    v.getVehicleId(), v.getLicensePlate(), v.getBrand(), v.getModel(),
                    v.getManufactureYear(), v.getTransmissionType(), v.getFuelType(),
                    v.getDailyPrice(), v.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void formuTemizle() {
        txtPlaka.setText(""); txtMarka.setText(""); txtModel.setText("");
        txtYil.setText(""); txtFiyat.setText("");
    }
}