package gui;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    private final Color bgColor = new Color(30, 30, 30);
    private final Color panelColor = new Color(45, 45, 45);
    private final Color textColor = new Color(220, 220, 220);
    private final Color buttonColor = new Color(70, 130, 180); // Çelik mavisi detaylar

    public MainDashboard() {
        setTitle("Rent A Car - Yönetim Paneli");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Ekranın tam ortasında açılsın
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(bgColor);
        mainPanel.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(panelColor);
        headerPanel.setPreferredSize(new Dimension(900, 70));

        JLabel titleLabel = new JLabel("ARAÇ KİRALAMA VE FİLO YÖNETİM SİSTEMİ");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headerPanel.add(titleLabel);

        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(panelColor);
        sidebarPanel.setPreferredSize(new Dimension(200, 600));
        sidebarPanel.setLayout(new GridLayout(6, 1, 10, 10)); // Butonlar arası boşluk
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton btnMusteriler = createStyledButton("Müşteri Yönetimi");
        JButton btnAraclar = createStyledButton("Araç Filosu");
        JButton btnKiralamalar = createStyledButton("Kiralama İşlemleri");
        JButton btnCezalar = createStyledButton("Ceza & Hasar");

        sidebarPanel.add(btnMusteriler);
        sidebarPanel.add(btnAraclar);
        sidebarPanel.add(btnKiralamalar);
        sidebarPanel.add(btnCezalar);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(bgColor);
        mainPanel.add(contentPanel, BorderLayout.CENTER);


        btnAraclar.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new VehiclePanel(), BorderLayout.CENTER);
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        add(mainPanel);

        btnMusteriler.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new CustomerPanel(), BorderLayout.CENTER);
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        // Kiralamalar Butonuna Tıklanınca Çalışacak Kod
        btnKiralamalar.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new RentalPanel(), BorderLayout.CENTER);
            contentPanel.revalidate();
            contentPanel.repaint();
        });

        // Ceza ve Hasar Butonuna Tıklanınca Çalışacak Kod
        btnCezalar.addActionListener(e -> {
            contentPanel.removeAll();
            contentPanel.add(new FineAndDamagePanel(), BorderLayout.CENTER);
            contentPanel.revalidate();
            contentPanel.repaint();
        });
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(buttonColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainDashboard().setVisible(true);
        });
    }
}