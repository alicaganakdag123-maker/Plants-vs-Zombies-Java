import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel {
    private GameManager manager;
    private Timer gameTimer;
    
    // --- GÖRSEL HİZALAMA AYARLARI ---
    public static final int TOP_OFFSET = 120;   
    public static final int LEFT_OFFSET = 250;  
    public static final int GRID_Y_START = 200; 
    public static final int CELL_WIDTH = 80;    
    public static final int CELL_HEIGHT = 110;  
    
    // =========================================================
    // --- RESMİNDEKİ BUTONLARIN KOORDİNATLARI (BURADAN AYARLA!) ---
    // Resmindeki butonlara tam oturana kadar sadece bu sayıları değiştir.
    private final int BTN_DURDUR_X = 925;  // Durdur butonunun X başlangıcı
    private final int BTN_DEVAM_X = 850;   // Devam Et butonunun X başlangıcı
    private final int BTN_CIKIS_X = 1000;  // Çıkış butonunun X başlangıcı
    
    private final int BTN_Y = 125;          // Üç butonun da Y (yukarıdan aşağı) hizası
    private final int BTN_WIDTH = 40;     // Butonların genişliği
    private final int BTN_HEIGHT = 40;     // Butonların yüksekliği
    // =========================================================

    private int selectedPlant = 0;
    private boolean isShovelSelected = false;
    private boolean isRepairSelected = false;

    public GamePanel() {
        this(new GameManager()); 
    }

    public GamePanel(GameManager loadedManager) {
        this.manager = loadedManager;
        this.setPreferredSize(new Dimension(1200, 750));
        this.setFocusable(true);
        this.requestFocusInWindow();

        // --- KLAVYE DİNLEYİCİSİ (PAUSE VE SAVE) ---
        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    manager.togglePause();
                    repaint(); 
                }
                if (e.getKeyCode() == KeyEvent.VK_S && manager.isPaused()) {
                    manager.saveGame("savegame.dat");
                    JOptionPane.showMessageDialog(GamePanel.this, "Oyun Başarıyla Kaydedildi!", "Kayıt Başarılı", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        // --- FARE DİNLEYİCİSİ ---
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int mouseX = e.getX();
                int mouseY = e.getY();

                // ==========================================================
                // 1. ÖNCELİK: SİSTEM BUTONLARI (SINIR TANIMAZ!)
                // Bu butonlar Y koordinatından (TOP_OFFSET) bağımsız her zaman dinlenir.
                // ==========================================================
                
                // 1. DURDUR BUTONU (Sadece oyun AKARKEN aktif)
                if (!manager.isPaused() && mouseX >= BTN_DURDUR_X && mouseX <= (BTN_DURDUR_X + BTN_WIDTH) 
                    && mouseY >= BTN_Y && mouseY <= (BTN_Y + BTN_HEIGHT)) {
                    manager.togglePause();
                    repaint();
                    return; // Tıkladıktan sonra aşağı inmesin, burada dursun
                }

                // 2. DEVAM ET BUTONU (Sadece oyun DURMUŞKEN aktif)
                if (manager.isPaused() && mouseX >= BTN_DEVAM_X && mouseX <= (BTN_DEVAM_X + BTN_WIDTH) 
                    && mouseY >= BTN_Y && mouseY <= (BTN_Y + BTN_HEIGHT)) {
                    manager.togglePause(); 
                    repaint();
                    return;
                }

                // 3. ÇIKIŞ BUTONU (Her zaman aktif)
                if (mouseX >= BTN_CIKIS_X && mouseX <= (BTN_CIKIS_X + BTN_WIDTH) 
                    && mouseY >= BTN_Y && mouseY <= (BTN_Y + BTN_HEIGHT)) {
                    System.exit(0); 
                }

                // 4. KAYDET BUTONU (Kodla çizdiğimiz büyük buton)
                if (manager.isPaused() && mouseX >= 950 && mouseX <= 1160 && mouseY >= 60 && mouseY <= 100) {
                    manager.saveGame("savegame.dat");
                    JOptionPane.showMessageDialog(GamePanel.this, "Oyun Başarıyla Kaydedildi!", "Kayıt Başarılı", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // ==========================================================
                // 2. KART SEÇİMİ (MENÜ ALANI)
                // ==========================================================
                if (mouseY < TOP_OFFSET) {
                    // Oyun durmuşsa kart seçimine izin verme!
                    if (manager.isPaused() || manager.isGameOver() || manager.isVictory()) return;

                    // BİTKİ KARTLARI
                    if (mouseX >= 220 && mouseX <= 310) selectedPlant = 1; 
                    else if (mouseX >= 320 && mouseX <= 410) selectedPlant = 2; 
                    else if (mouseX >= 420 && mouseX <= 510) selectedPlant = 3; 
                    else if (mouseX >= 520 && mouseX <= 610) selectedPlant = 4; 
                    else if (mouseX >= 620 && mouseX <= 710) selectedPlant = 5; 
                    else if (mouseX >= 720 && mouseX <= 810) selectedPlant = 6;
                    else if (mouseX >= 820 && mouseX <= 910) selectedPlant = 7;
                    else if (mouseX >= 920 && mouseX <= 1010) selectedPlant = 8; 
                    else if (mouseX >= 1020 && mouseX <= 1110) isShovelSelected = true;
                    else if (mouseX >= 1120 && mouseX <= 1200) isRepairSelected = true;
                    

                } 
                // ==========================================================
                // 3. OYUN ALANI TIKLAMALARI (ÇİMENLİK)
                // ==========================================================
                else {
                    // Oyun durmuşsa çimenliğe tıklamayı engelle!
                    if (manager.isPaused() || manager.isGameOver() || manager.isVictory()) return;

                    boolean sunClicked = false;
                    for (Sun s : manager.getSuns()) {
                        if (s.isActive() && s.isClicked(mouseX, mouseY)) {
                            manager.addSun(s.getValue()); 
                            s.setActive(false);           
                            sunClicked = true;            
                            repaint();
                            break; 
                        }
                    }

                    if(isRepairSelected){
                        int col = (mouseX - LEFT_OFFSET) / CELL_WIDTH;
                        int row = (mouseY - GRID_Y_START) / CELL_HEIGHT;

                        if (mouseX >= LEFT_OFFSET && row >= 0 && row < 5 && col >= 0 && col < 9) {
                            
                            // 3. O hücrede gerçekten bir bitki var mı?
                            Plant p = manager.getPlantGrid()[row][col];
                            if (p != null) {
                                if(manager.getSun() >= 50){
                                    manager.repair(p);
                                    manager.spendSun(50);
                                }
                            }
                            isRepairSelected = false;
                        }
                        return;
                    }   

                    if (isShovelSelected == true) {
                        // 1. Tıklanan pikselleri Satır ve Sütuna çevir
                        int col = (mouseX - LEFT_OFFSET) / CELL_WIDTH;
                        int row = (mouseY - GRID_Y_START) / CELL_HEIGHT;

                        // 2. Tıklanan yer geçerli bir ızgara (oyun alanı) içinde mi?
                        if (mouseX >= LEFT_OFFSET && row >= 0 && row < 5 && col >= 0 && col < 9) {
                            
                            // 3. O hücrede gerçekten bir bitki var mı?
                            Plant p = manager.getPlantGrid()[row][col];
                            if (p != null) {
                                
                                // Bitkiyi öldür (Sahneden silinmesi için isActive false yapılır)
                                p.setActive(false); 
                                
                                // Izgaradaki (Grid) o hücreyi boşalt
                                manager.getPlantGrid()[row][col] = null; 
                                
                                // Opsiyonel: Sökülen bitki için oyuncuya biraz güneş iade et (Örn: 50 güneş)
                                manager.addSun(p.getCost()/2); 
                                
                                System.out.println("⛏️ Kürek kullanıldı: Bitki söküldü ve 50 güneş iade edildi.");
                            }
                        }
                        
                        // İşlem bittikten sonra (veya boş çimenliğe tıklansa bile) küreği elinden bırak
                        isShovelSelected = false; 
                        repaint(); // Ekrandaki sarı çerçeveyi kaldırmak için yenile
                        
                        // Aşağıdaki bitki ekleme kodlarına geçmemesi için burada işlemi kesiyoruz
                        return; // EĞER BU BİR DÖNGÜ İÇİNDEYSE continue YAZ. DEĞİLSE return YAZABİLİRSİN. 
                        // Sende bu bir döngü içinde değil, o yüzden buraya hiçbir şey yazmana veya 'return;' yazmana gerek yok.
                        // Aşağıdaki if bloğu zaten (!sunClicked && selectedPlant != 0) şartı arıyor. Kürek seçiliyken selectedPlant 0 olduğu için aşağısı çalışmayacaktır.
                    }

                    if (!sunClicked && selectedPlant != 0) {
                        int col = (mouseX - LEFT_OFFSET) / CELL_WIDTH;
                        int row = (mouseY - GRID_Y_START) / CELL_HEIGHT;

                        if (mouseX >= LEFT_OFFSET && row >= 0 && row < 5 && col >= 0 && col < 9) {
                            if (manager.getPlantGrid()[row][col] == null) {
                                Plant newPlant = null;
                                int cost = 0;

                                switch(selectedPlant) {
                                    case 1: newPlant = new Sunflower(col, row); cost = 50; break;
                                    case 2: newPlant = new Peashooter(col, row); cost = 100; break;
                                    case 3: newPlant = new SnowPea(col, row); cost = 175; break;
                                    case 4: newPlant = new Wallnut(col, row); cost = 50; break;
                                    case 5: newPlant = new CherryBomb(col, row); cost = 150; break;
                                    case 6: newPlant = new Repeater(col, row); cost = 200; break;
                                    case 7: newPlant = new Chomper(col, row); cost = 150; break;
                                    case 8: newPlant = new PotatoMine(col, row); cost = 25; break;
                                }

                                if (newPlant != null && manager.getSun() >= cost) {
                                    manager.spendSun(cost); 
                                    manager.placePlant(newPlant, row, col); 
                                    selectedPlant = 0; 
                                } else {
                                    selectedPlant = 0; 
                                }
                            }
                        }
                    }
                }
            }
        });

        // OYUN DÖNGÜSÜ
        gameTimer = new Timer(20, e -> {
            manager.updateAll(); 
            repaint();           
        });
        gameTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); 
        Graphics2D g2 = (Graphics2D) g;

        // --- 1. KATMAN: MENÜ VE ARKA PLAN ---
        Image menuImg = ImageLoader.getImage("Menu");
        if (menuImg != null) {
            g2.drawImage(menuImg, 0, 0, getWidth(), TOP_OFFSET, null);
        } else {
            g2.setColor(new Color(139, 69, 19)); 
            g2.fillRect(0, 0, getWidth(), TOP_OFFSET);
        }

        g2.drawImage(ImageLoader.getImage("SunflowerCard"), 220, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("PeashooterCard"), 320, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("SnowPeaCard"), 420, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("WallnutCard"), 520, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("CherryBombCard"), 620, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("RepeaterCard"), 720, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("ChomperCard"), 820, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("PotatoMineCard"), 920, 10, 90, 90, null);
        g2.drawImage(ImageLoader.getImage("Shovel"), 1020, 10, 90, 90, null);

        if(isShovelSelected == true){
            int highlightX = 0;
            highlightX = 1020;
            // Kartın tam etrafına çizimi yap (X, Y=10, Genişlik=90, Yükseklik=90)
            g2.setStroke(new BasicStroke(5)); 
            g2.drawRect(highlightX, 10, 90, 90);
            
            // Fırçayı tekrar eski ince (1 piksel) haline döndür ki diğer ızgara çizimleri kalınlaşmasın!
        }

        if (selectedPlant != 0) {
            g2.setColor(Color.YELLOW);
            g2.setStroke(new BasicStroke(5)); // Çizgi kalınlığını 5 piksel yap (Daha belirgin olsun)
            
            int highlightX = 0;
            if (selectedPlant == 1) highlightX = 220;
            else if (selectedPlant == 2) highlightX = 320;
            else if (selectedPlant == 3) highlightX = 420;
            else if (selectedPlant == 4) highlightX = 520;
            else if (selectedPlant == 5) highlightX = 620;
            else if (selectedPlant == 6) highlightX = 720;
            else if (selectedPlant == 7) highlightX = 820;
            else if (selectedPlant == 8) highlightX = 920;
            
            // Kartın tam etrafına çizimi yap (X, Y=10, Genişlik=90, Yükseklik=90)
            g2.drawRect(highlightX, 10, 90, 90);
            
            // Fırçayı tekrar eski ince (1 piksel) haline döndür ki diğer ızgara çizimleri kalınlaşmasın!
            g2.setStroke(new BasicStroke(1)); 
        }
        // =======================================================

        g2.setColor(Color.BLACK); 
        g2.setFont(new Font("Arial", Font.BOLD, 22)); 
        int textX = manager.getSun() >= 100 ? 80 : 88; 
        g2.drawString(String.valueOf(manager.getSun()), textX, 105);

        // Arka Plan Resmi
        Image bgImg = ImageLoader.getImage("Background");
        if (bgImg != null) {
            g2.drawImage(bgImg, 0, TOP_OFFSET, getWidth(), getHeight() - TOP_OFFSET, null);
        } else {
            g2.setColor(new Color(34, 139, 34)); 
            g2.fillRect(0, TOP_OFFSET, getWidth(), getHeight() - TOP_OFFSET);
        }

        // LawnMower Resmi
        // --- ÇİM BİÇME MAKİNELERİ KATMANI ---
        Image lawnMowerImg = ImageLoader.getImage("Lawn_Mower"); 
        
        // DİKKAT: Süslü parantezi açtık!
        for (Lawn_Mower l : manager.lawns) { 
            
            // Makine sadece aktifse (haritadan çıkıp silinmediyse) çizilsin
            if (l.isActive()) {
                
                // X pikselini zaten mükemmel hesaplamışsın (exactX sayesinde yumuşak kayacak)
                int lawnX = LEFT_OFFSET + (int) (l.getExactX() * CELL_WIDTH);
                
                // Y pikselini satır (getY) ve hücre yüksekliği (CELL_HEIGHT) ile çarpıyoruz
                int lawnY = GRID_Y_START + (l.getY() * CELL_HEIGHT); 
                int gorselX = lawnX -100;
                // Resmi ekrana bas (Resim, X, Y, Genişlik, Yükseklik, null)
                g2.drawImage(lawnMowerImg, gorselX, lawnY, CELL_WIDTH, CELL_HEIGHT, null);
            }
        }

        // --- 2. KATMAN: IZGARA ---
        g2.setColor(new Color(255, 255, 255, 120)); 
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 9; col++) {
                g2.drawRect(LEFT_OFFSET + col * CELL_WIDTH, GRID_Y_START + row * CELL_HEIGHT, CELL_WIDTH, CELL_HEIGHT);
            }
        }

        // --- 3. KATMAN: BİTKİLER ---
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 9; col++) {
                Plant p = manager.getPlantGrid()[row][col];
                if (p != null) {
                    g2.drawImage(ImageLoader.getImage(p.getClass().getSimpleName()), 
                                 LEFT_OFFSET + col * CELL_WIDTH, 
                                 GRID_Y_START + row * CELL_HEIGHT, 
                                 CELL_WIDTH, CELL_HEIGHT, null);
                }
            }
        }

        // --- 4. KATMAN: ZOMBİLER ---
        for (Zombie z : manager.getZombies()) {
            if (z.isActive()) {
                int pixelX = LEFT_OFFSET + (int) (z.getExactX() * CELL_WIDTH);
                int pixelY = GRID_Y_START + z.getY() * CELL_HEIGHT; 
                
                g2.drawImage(ImageLoader.getImage(z.getClass().getSimpleName()), pixelX, pixelY, CELL_WIDTH, CELL_HEIGHT, null);

                int barWidth = 50;  // Can barının ekrandaki tam genişliği (piksel)
                int barHeight = 6;  // Can barının kalınlığı
                
                // Barı zombinin kafasının tam üstüne ve ortasına hizalama matematiği
                int barX = pixelX + (CELL_WIDTH - barWidth) / 2; 
                int barY = pixelY - 10; 

                // 1. Arka Planı Çiz (KIRMIZI - Hasar aldıkça alttan bu renk görünecek)
                g2.setColor(Color.RED);
                g2.fillRect(barX, barY, barWidth, barHeight);

                // 2. Kalan Can Oranını Hesapla (DİKKAT: Sınavın en kilit noktası burası!)
                // Bölme işleminin ondalıklı (0.5, 0.75 gibi) çıkması için (double) kullandık.
                double healthPercentage = (double) z.getHealth() / z.getMaxHealth();
                
                // Can eksiye düşerse bar ters yöne uzamasın diye sıfırda tutuyoruz
                if (healthPercentage < 0) healthPercentage = 0; 

                // 3. Kalan Canı Çiz (YEŞİL - Genişliği can oranına göre küçülür)
                int currentGreenWidth = (int) (barWidth * healthPercentage);
                g2.setColor(Color.GREEN);
                g2.fillRect(barX, barY, currentGreenWidth, barHeight);

                // 4. Barın etrafına ince, şık bir siyah çerçeve çiz (BasicStroke şovu)
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
                g2.drawRect(barX, barY, barWidth, barHeight);
                
                if (z.getSlowTimer() > 0) {
                    // Efekt A: Ayaklarının altında oluşan buz birikintisi (Elips şeklinde)
                    g2.setColor(new Color(173, 216, 230, 150)); // Açık buz mavisi (LightBlue)
                    g2.fillOval(pixelX + 15, pixelY + CELL_HEIGHT - 20, CELL_WIDTH - 30, 15);

                    // Efekt B: Sadece zombinin vücudunu saran köşeleri ovalleşmiş buz kütlesi
                    g2.setColor(new Color(0, 150, 255, 70)); 
                    g2.fillRoundRect(pixelX + 15, pixelY + 15, CELL_WIDTH - 30, CELL_HEIGHT - 25, 25, 25);
                }
            }
        }

        // --- 5. KATMAN: MERMİLER ---
        for (Bullet b : manager.getBullets()) {
            if (b.isActive()) {
                int pixelX = LEFT_OFFSET + (int) (b.getExactX() * CELL_WIDTH);
                int pixelY = GRID_Y_START + b.getY() * CELL_HEIGHT; 
                
                g2.drawImage(b.getImage(), pixelX + 25, pixelY + 25, 30, 30, null);
            }
        }

        // --- 6. KATMAN: GÜNEŞLER ---
        for (Sun s : manager.getSuns()) {
            if (s.isActive()) {
                g2.drawImage(s.getImage(), (int)s.getExactX(), (int)s.getExactY(), 50, 50, null);
            }
        }

        // --- 7. KATMAN: BÜYÜK DALGA UYARISI ---
        if (manager.isShowWaveWarning()) {
            String warningText = "BÜYÜK DALGA GELİYOR!";
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(warningText)) / 2;
            int y = (getHeight() / 2) + (fm.getAscent() / 2);

            g2.setColor(Color.BLACK);
            g2.drawString(warningText, x + 4, y + 4);
            g2.setColor(Color.RED);
            g2.drawString(warningText, x, y);
        }

        // --- 8. KATMAN: DURAKLATMA (PAUSE) EKRANI ---
        if (manager.isPaused() && !manager.isGameOver() && !manager.isVictory()) {
            
            // DİKKAT: Yarı saydam siyah ekranı TÜM EKRANA değil, 
            // menünün (TOP_OFFSET) ALTINDA kalan kısma çiziyoruz!
            // Böylece üstteki butonlar asla kapanmıyor!
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, TOP_OFFSET, getWidth(), getHeight() - TOP_OFFSET);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 60));
            
            String pauseText = "OYUN DURDURULDU";
            int px = (getWidth() - g2.getFontMetrics().stringWidth(pauseText)) / 2;
            g2.drawString(pauseText, px, getHeight() / 2 - 20);

            g2.setFont(new Font("Arial", Font.PLAIN, 25));
            String infoText = "Devam etmek için 'P', Kaydetmek için 'S' tuşuna bas veya butona tıkla.";
            int ix = (getWidth() - g2.getFontMetrics().stringWidth(infoText)) / 2;
            g2.drawString(infoText, ix, getHeight() / 2 + 30);
        }

        // =======================================================
        // --- 8.5 KATMAN: BUTONLARI KARARTMA VE KAYDET BUTONU ---
        // Bu katmanı Durdurma ekranından SONRA çiziyoruz ki üstte kalsın!
        g2.setColor(new Color(0, 0, 0, 180)); // Yarı saydam siyah
        
        if (manager.isPaused()) {
            
            // KAYDET butonu çıksın
            g2.setColor(new Color(70, 130, 180)); 
            g2.fillRoundRect(950, 60, 210, 40, 15, 15); 
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("💾 KAYDET", 1005, 87); 
        } 
        // =======================================================

        // --- 9. KATMAN: OYUN SONU EKRANLARI ---
        if (manager.isGameOver() || manager.isVictory()) {
            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRect(0, 0, getWidth(), getHeight());

            String mainText = "";
            String subText = "Tekrar oynamak için sayfayı yenile!";
            Color textColor = Color.WHITE;

            if (manager.isVictory()) {
                mainText = "TEBRİKLER: ZAFER!";
                textColor = new Color(255, 215, 0); 
            } else {
                mainText = "ZOMBİLER BEYNİNİ YEDİ!";
                textColor = Color.RED; 
            }

            g2.setFont(new Font("Arial", Font.BOLD, 70));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(mainText)) / 2;
            int y = (getHeight() / 2);

            g2.setColor(Color.BLACK);
            g2.drawString(mainText, x + 5, y + 5);
            
            g2.setColor(textColor);
            g2.drawString(mainText, x, y);

            g2.setFont(new Font("Arial", Font.PLAIN, 25));
            g2.setColor(Color.WHITE);
            FontMetrics fmSub = g2.getFontMetrics();
            int subX = (getWidth() - fmSub.stringWidth(subText)) / 2;
            g2.drawString(subText, subX, y + 80);
        }
    }
}