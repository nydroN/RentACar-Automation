package gui;

import dao.CustomerDAO;
import dao.RentalDAO;
import dao.VehicleDAO;
import models.Customer;
import models.Rentals;
import java.time.temporal.ChronoUnit;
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

public class RentalPanel extends JPanel {

    private RentalDAO rentalDAO;
    private VehicleDAO vehicleDAO;
    private CustomerDAO customerDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private final Color bgColor = new Color(30, 30, 30);
    private final Color fgColor = new Color(220, 220, 220);
    private final Color inputBg = new Color(60, 60, 60);

    // Form Elemanları
    private JComboBox<Vehicle> cbAraclar;
    private JComboBox<Customer> cbMusteriler;
    private JTextField txtAlisTarihi, txtTeslimTarihi, txtTutar;
    private JComboBox<String> cbDurum;

    public RentalPanel() {
        rentalDAO = new RentalDAO();
        vehicleDAO = new VehicleDAO();
        customerDAO = new CustomerDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(bgColor);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. ÜST KISIM: Kiralama Formu
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 10));
        formPanel.setBackground(bgColor);
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(fgColor), "Yeni Kiralama İşlemi", 0, 0, null, fgColor));

        cbAraclar = new JComboBox<>();
        cbMusteriler = new JComboBox<>();
        aracVeMusterileriYukle();

        txtAlisTarihi = createTextField();
        txtAlisTarihi.setText(LocalDate.now().toString());

        txtTeslimTarihi = createTextField();
        txtTeslimTarihi.setText(LocalDate.now().plusDays(1).toString());

        txtTutar = createTextField();
        txtTutar.setEditable(false);
        txtTutar.setText("Oto. Hesaplanır");

        cbDurum = new JComboBox<>(new String[]{"Active", "Completed", "Canceled"});

        formPanel.add(createLabel("Müşteri Seç:")); formPanel.add(cbMusteriler);
        formPanel.add(createLabel("Araç Seç:")); formPanel.add(cbAraclar);
        formPanel.add(createLabel("Alış (YYYY-AA-GG):")); formPanel.add(txtAlisTarihi);
        formPanel.add(createLabel("Teslim (YYYY-AA-GG):")); formPanel.add(txtTeslimTarihi);
        formPanel.add(createLabel("Toplam Tutar:")); formPanel.add(txtTutar);
        formPanel.add(createLabel("Durum:")); formPanel.add(cbDurum);

        JButton btnKaydet = new JButton("Kiralama Başlat");
        btnKaydet.setBackground(new Color(46, 139, 87));
        btnKaydet.setForeground(Color.WHITE);
        btnKaydet.setFocusPainted(false);
        btnKaydet.addActionListener(e -> kiralamaYap());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(bgColor);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnKaydet, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // 2. ORTA KISIM: Arama Çubuğu ve Tablo
        JPanel aramaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aramaPaneli.setBackground(bgColor);

        JLabel lblAra = createLabel("Tabloda Ara (Tutar, Tarih vb.): ");
        lblAra.setFont(new Font("Arial", Font.BOLD, 14));

        JTextField txtArama = createTextField();
        txtArama.setPreferredSize(new Dimension(250, 30));

        aramaPaneli.add(lblAra);
        aramaPaneli.add(txtArama);

        // ÖNCE Tabloyu oluşturuyoruz
        String[] columns = {"ID", "Araç ID", "Müşteri ID", "Alış Tarihi", "Teslim Tarihi", "Tutar", "Durum"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        table.setBackground(inputBg);
        table.setForeground(fgColor);
        table.getTableHeader().setBackground(new Color(45, 45, 45));
        table.getTableHeader().setForeground(Color.WHITE);

        // SONRA Sorter'ı ekliyoruz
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

        // Panelleri birleştirip asıl ekrana (CENTER) ekliyoruz
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(bgColor);
        centerPanel.add(aramaPaneli, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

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

    private void aracVeMusterileriYukle() {
        List<Vehicle> araclar = vehicleDAO.getAllVehicles();
        for (Vehicle v : araclar) { cbAraclar.addItem(v); }
        List<Customer> musteriler = customerDAO.getAllCustomers();
        for (Customer c : musteriler) { cbMusteriler.addItem(c); }
    }

    private void kiralamaYap() {
        try {
            Vehicle secilenArac = (Vehicle) cbAraclar.getSelectedItem();
            Customer secilenMusteri = (Customer) cbMusteriler.getSelectedItem();

            if (secilenArac == null || secilenMusteri == null) {
                JOptionPane.showMessageDialog(this, "Lütfen araç ve müşteri seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate alis = LocalDate.parse(txtAlisTarihi.getText());
            LocalDate teslim = LocalDate.parse(txtTeslimTarihi.getText());
            String durum = cbDurum.getSelectedItem().toString();

            long gunSayisi = ChronoUnit.DAYS.between(alis, teslim);
            if (gunSayisi <= 0) gunSayisi = 1;

            double tutar = gunSayisi * secilenArac.getDailyPrice();
            txtTutar.setText(String.valueOf(tutar));

            if (!rentalDAO.isVehicleAvailable(secilenArac.getVehicleId(), alis, teslim)) {
                JOptionPane.showMessageDialog(this, "Bu araç seçtiğiniz tarihler arasında zaten kiralanmış!", "Çakışma Hatası", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Rentals yeniKiralama = new Rentals(secilenArac.getVehicleId(), secilenMusteri.getCustomerId(), alis, teslim, tutar, durum);

            if (rentalDAO.addRental(yeniKiralama)) {
                vehicleDAO.updateVehicleStatus(secilenArac.getVehicleId(), "Rented");
                JOptionPane.showMessageDialog(this, "Kiralama başarıyla kaydedildi!\nToplam Tutar: " + tutar + " TL", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                tabloyuDoldur();
            } else {
                JOptionPane.showMessageDialog(this, "Kiralama başarısız oldu.", "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Tarih formatı YYYY-AA-GG şeklinde olmalıdır!", "Tarih Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tabloyuDoldur() {
        tableModel.setRowCount(0);
        List<Rentals> kiralamalar = rentalDAO.getAllRentals();
        for (Rentals r : kiralamalar) {
            Object[] row = {
                    r.getId(), r.getVehicleId(), r.getCustomerId(),
                    r.getPickupDate(), r.getReturnDate(), r.getTotalAmount(), r.getStatus()
            };
            tableModel.addRow(row);
        }
    }
}