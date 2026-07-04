import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameFrame extends JFrame {
    
    private JPanel currentPanel;

    // =========================================================
    // --- ANA MENÜ BUTON KOORDİNATLARI (BURADAN AYARLA!) ---
    // Resmindeki butonlara tam oturana kadar bu sayıları değiştir.
    private final int YENI_OYUN_X = 630, YENI_OYUN_Y = 260;
    private final int DEVAM_ET_X = 630, DEVAM_ET_Y = 370;
    private final int CIKIS_X = 630, CIKIS_Y = 465;
    
    private final int BTN_GENISLIK = 400;  // Butonların genişliği
    private final int BTN_YUKSEKLIK = 80;  // Butonların yüksekliği
    // =========================================================

    public GameFrame() {
        setTitle("Plants vs. Zombies - TOBB ETÜ Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false); 
        
        showMainMenu();
        
        pack(); 
        setLocationRelativeTo(null); 
        setVisible(true); 
    }

    // --- 1. SAHNE: ANA MENÜ (Özel Çizim Paneli) ---
    public void showMainMenu() {
        if (currentPanel != null) remove(currentPanel);
        
        // Üzerine resim çizebildiğimiz özel bir JPanel oluşturuyoruz
        JPanel menuPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                // 1. Arka Plan Resmini Çiz
                Image bg = ImageLoader.getImage("MainMenu");
                if (bg != null) {
                    // Resmi ekranın tamamına yayarak çiz
                    g2.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
                } else {
                    g2.setColor(new Color(20, 20, 20));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 30));
                    g2.drawString("RESİM BULUNAMADI! (ImageLoader'a 'MainMenu' ekle)", 200, 100);
                }

            }
        };
        
        menuPanel.setPreferredSize(new Dimension(1200, 750)); 
        menuPanel.setLayout(null);

        // --- FARE TIKLAMALARINI DİNLE (Görünmez Butonlar) ---
        menuPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();

                // 1. YENİ OYUN'A TIKLANDIYSA
                if (x >= YENI_OYUN_X && x <= YENI_OYUN_X + BTN_GENISLIK && y >= YENI_OYUN_Y && y <= YENI_OYUN_Y + BTN_YUKSEKLIK) {
                    startGame(new GameManager()); // Sıfırdan başla
                }
                // 2. DEVAM ET'E TIKLANDIYSA
                else if (x >= DEVAM_ET_X && x <= DEVAM_ET_X + BTN_GENISLIK && y >= DEVAM_ET_Y && y <= DEVAM_ET_Y + BTN_YUKSEKLIK) {
                    GameManager loadedManager = GameManager.loadGame("savegame.dat");
                    if (loadedManager != null) {
                        startGame(loadedManager); // Dosyadan oku
                    } else {
                        JOptionPane.showMessageDialog(GameFrame.this, "Kayıtlı oyun bulunamadı!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                        startGame(new GameManager());
                    }
                }
                // 3. ÇIKIŞ'A TIKLANDIYSA
                else if (x >= CIKIS_X && x <= CIKIS_X + BTN_GENISLIK && y >= CIKIS_Y && y <= CIKIS_Y + BTN_YUKSEKLIK) {
                    System.exit(0);
                }
            }
        });

        // --- FARE HAREKETLERİNİ DİNLE (İmleci 'El' İşaretine Çevir) ---
        menuPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();
                
                // Fare herhangi bir butonun üzerindeyse imleci değiştir
                if ((x >= YENI_OYUN_X && x <= YENI_OYUN_X + BTN_GENISLIK && y >= YENI_OYUN_Y && y <= YENI_OYUN_Y + BTN_YUKSEKLIK) ||
                    (x >= DEVAM_ET_X && x <= DEVAM_ET_X + BTN_GENISLIK && y >= DEVAM_ET_Y && y <= DEVAM_ET_Y + BTN_YUKSEKLIK) ||
                    (x >= CIKIS_X && x <= CIKIS_X + BTN_GENISLIK && y >= CIKIS_Y && y <= CIKIS_Y + BTN_YUKSEKLIK)) {
                    menuPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                } else {
                    menuPanel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
        });

        currentPanel = menuPanel;
        add(currentPanel);
        revalidate();
        repaint();
    }

    // --- 2. SAHNE: OYUN EKRANI ---
    public void startGame(GameManager manager) {
        if (currentPanel != null) remove(currentPanel);
        
        GamePanel panel = new GamePanel(manager);
        currentPanel = panel;
        add(currentPanel);
        
        pack(); 
        revalidate();
        repaint();
        panel.requestFocusInWindow(); 
    }
}