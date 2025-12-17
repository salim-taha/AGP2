import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AnaPanel extends JFrame {

    private SistemYoneticisi yonetici;
    private Kullanici kullanici;
    
    private JLabel lblKazanc;
    private JLabel lblAracSayisi;
    private JButton btnSimulasyon;
    private JLabel lblGunSayaci; 
    private JPanel ozetPanel;

    public AnaPanel(Kullanici kullanici, SistemYoneticisi yonetici) {
        this.kullanici = kullanici;
        this.yonetici = yonetici;
        
        setTitle("HGS Yönetim Paneli - Ana Ekran");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); 
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 1. Üst Panel ---
        JPanel ustPanel = new JPanel(new BorderLayout(15, 10));
        JLabel lblWelcome = new JLabel("  Hoşgeldiniz, " + kullanici.getIsim());
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 14));
        ustPanel.add(lblWelcome, BorderLayout.WEST);
        JPanel simulasyonKontrolPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        lblGunSayaci = new JLabel("Yükleniyor..."); lblGunSayaci.setFont(new Font("Arial", Font.BOLD, 14));
        simulasyonKontrolPaneli.add(lblGunSayaci);
        btnSimulasyon = new JButton("Yükleniyor..."); btnSimulasyon.setBackground(new Color(0, 150, 0)); btnSimulasyon.setForeground(Color.WHITE);
        simulasyonKontrolPaneli.add(btnSimulasyon);
        ustPanel.add(simulasyonKontrolPaneli, BorderLayout.EAST);
        add(ustPanel, BorderLayout.NORTH);

        // --- 2. Orta Panel (BUTON SAYISI 5'TEN 4'E DÜŞTÜ) ---
        JPanel butonPaneli = new JPanel(new GridLayout(4, 1, 10, 10)); 
        butonPaneli.setBorder(BorderFactory.createTitledBorder("İşlemler"));
        
        JButton btnGirisler = new JButton("Tüm Girişleri Göster");
        JButton btnCikislar = new JButton("Tüm Çıkışları Göster");
        JButton btnAraclar = new JButton("Tüm Kayıtlı Araçlar");
        // btnKullanicilar (Yönetim butonu) BURADAN SİLİNDİ
        JButton btnTarife = new JButton("Fiyatlandırma Politikası");
        
        butonPaneli.add(btnGirisler); 
        butonPaneli.add(btnCikislar);
        butonPaneli.add(btnAraclar);
        butonPaneli.add(btnTarife);
        add(butonPaneli, BorderLayout.CENTER);

        // --- 3. Alt Panel ---
        ozetPanel = new JPanel(new BorderLayout(10, 10)); 
        ozetPanel.setBorder(BorderFactory.createTitledBorder("Sistem Özeti"));
        lblKazanc = new JLabel("Yükleniyor..."); lblKazanc.setFont(new Font("Arial", Font.BOLD, 16)); lblKazanc.setHorizontalAlignment(JLabel.CENTER);
        lblAracSayisi = new JLabel("Yükleniyor..."); lblAracSayisi.setFont(new Font("Arial", Font.BOLD, 16)); lblAracSayisi.setHorizontalAlignment(JLabel.CENTER);
        JButton btnReset = new JButton("Sistemi Sıfırla (Reset)"); btnReset.setBackground(new Color(200, 0, 0)); btnReset.setForeground(Color.WHITE);
        ozetPanel.add(lblKazanc, BorderLayout.WEST); ozetPanel.add(lblAracSayisi, BorderLayout.CENTER); ozetPanel.add(btnReset, BorderLayout.EAST); 
        add(ozetPanel, BorderLayout.SOUTH);
        
        paneliGuncelle(); 

        // --- 4. Buton Eylemleri ---
        
        btnReset.addActionListener(e -> {
            int cevap = JOptionPane.showConfirmDialog(this, "TÜM VERİLER SİLİNECEK! Emin misiniz?", "SİSTEM SIFIRLAMA ONAYI", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (cevap == JOptionPane.YES_OPTION) { yonetici.sistemiSifirla(); paneliGuncelle(); JOptionPane.showMessageDialog(this, "Sistem başarıyla sıfırlandı.", "Sıfırlama Tamamlandı", JOptionPane.INFORMATION_MESSAGE); }
        });

        btnSimulasyon.addActionListener(e -> {
            int[] sonuclar = yonetici.gunlukSimulasyonuBaslat(); int yapilanGiris = sonuclar[0];
            paneliGuncelle(); String mesaj = String.format("Gün %d simülasyonu tamamlandı.\n\nBaşarılı Giriş İşlemi: %d\n\nYeni verileri görmek için tablo butonlarını kullanabilirsiniz.", yonetici.getGunSayaci(), yapilanGiris );
            JOptionPane.showMessageDialog(this, mesaj, "Simülasyon Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
        });
        
        // btnKullanicilar actionListener BURADAN SİLİNDİ

        btnAraclar.addActionListener(e -> gosterTabloDialog("Tüm Kayıtlı Araçlar", new String[]{"Araç ID", "Sahip Adı", "Araç Sınıfı", "Bakiye (TL)"}, yonetici.getVeritabani().getAracListesiVerisi()));
        
        btnGirisler.addActionListener(e -> gosterTabloDialog(
            "Tüm Giriş Kayıtları", 
            new String[]{"İşlem ID", "Araç ID", "İşlem Tipi", "Tarih/Saat", "Giriş Yapılan Yer"}, 
            yonetici.getVeritabani().getGirisListesiVerisi()
        ));
        
        btnCikislar.addActionListener(e -> gosterTabloDialog("Tüm Çıkışları Göster", new String[]{"İşlem ID", "Araç ID", "İşlem Tipi", "Tarih/Saat", "Kesilen Ücret (TL)", "Kullanılan Yollar"}, yonetici.getVeritabani().getCikisListesiVerisi()));
        btnTarife.addActionListener(e -> { JDialog d = new JDialog(this, "Fiyatlandırma Politikası", true); d.setSize(450, 300); d.setLocationRelativeTo(this); JTextArea t = new JTextArea(Ucretlendirme.getTarifeMetni()); t.setFont(new Font("Monospaced", Font.PLAIN, 12)); t.setEditable(false); d.add(new JScrollPane(t)); d.setVisible(true); });

        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent windowEvent) {
                yonetici.tumAraclariCikisYap();
                yonetici.veritabaniniDosyayaKaydet(); 
                yonetici.sistemOzetiniKaydet();    
                yonetici.kullaniciVeritabaniKaydet(); 
                System.exit(0);
            }
        });
        
        setVisible(true);
    }
    
    private void paneliGuncelle() { double toplamKazanc = yonetici.getVeritabani().getToplamKazanc(); int toplamArac = yonetici.getVeritabani().getToplamAracSayisi(); int guncelGun = yonetici.getGunSayaci(); lblKazanc.setText(String.format("Toplam Kazanç: %.2f TL", toplamKazanc)); lblAracSayisi.setText("Toplam Kayıtlı Araç: " + toplamArac); lblGunSayaci.setText("Sistem Günü: " + guncelGun); btnSimulasyon.setText("Simülasyonu Çalıştır (Gün " + (guncelGun + 1) + ")"); }
    
    private void gosterTabloDialog(String baslik, String[] sutunBasliklari, Object[][] veri) { JDialog dialog = new JDialog(this, baslik, true); dialog.setSize(750, 400); dialog.setLocationRelativeTo(this); JTable tablo = new JTable(veri, sutunBasliklari); tablo.setEnabled(false); tablo.getTableHeader().setReorderingAllowed(false); JScrollPane scrollPane = new JScrollPane(tablo); dialog.add(scrollPane); dialog.setVisible(true); }
}