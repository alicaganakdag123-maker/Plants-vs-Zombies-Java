import java.awt.image.BufferedImage;

public class Sun extends GameObject {
    private double exactX, exactY; // Ekranda süzülmesi için ondalıklı piksel konumu
    private double targetY;        // Düşeceği son zemin seviyesi
    private double velocityX, velocityY; // Fırlama hızı
    private int sunValue = 25;     // Verdiği para
    private int lifespan = 500;    // Ekranda kalma süresi (Yaklaşık 10 saniye sonra silinir)
    
    // --- YENİ EKLENEN ÖZELLİK ---
    private boolean isFromSky = false; // Güneş gökyüzünden mi düşüyor, ayçiçeğinden mi fırlıyor?

    // 1. KURUCU: Ayçiçekleri (Sunflower) için (Kavisli zıplayarak çıkar)
    public Sun(int gridX, int gridY) {
        super(gridX, gridY);
        
        // Güneş tam olarak ayçiçeğinin ortasından doğsun
        this.exactX = GamePanel.LEFT_OFFSET + (gridX * GamePanel.CELL_WIDTH) + 20; 
        this.exactY = GamePanel.GRID_Y_START + (gridY * GamePanel.CELL_HEIGHT) + 15;

        this.targetY = exactY + 50; // Başladığı yerin 50 piksel aşağısına düşecek (Toprağa)
        
        // FİZİK AYARLARI:
        this.velocityX = (Math.random() * 4) - 2.0; // Sağa veya sola daha belirgin bir kavis (-2 ile +2 arası)
        this.velocityY = -8.0; // EKSİ DEĞER: Zıpkın gibi yukarı fırlar! ⬆️
    }

    // 2. KURUCU: Gökyüzünden Yağan Güneşler İçin (YENİ EKLENDİ - Süzülerek düşer)
    public Sun(double startX, double startY, double targetY) {
        super(-1, -1); // Herhangi bir ızgara (grid) karesine bağlı değil
        
        this.exactX = startX;
        this.exactY = startY;
        this.targetY = targetY;
        
        this.isFromSky = true; // Bu bir gökyüzü güneşidir!
        this.velocityX = 0;    // Sağa sola kavis yapmasın, dümdüz insin
        this.velocityY = 2.0;  // Sabit bir süzülme hızı (Değiştirebilirsin)
        this.lifespan = 800;   // Gökyüzünden düşenler oyuncu yakalayabilsin diye ekranda daha uzun kalır
    }

    @Override
    public void update() {
        lifespan--;
        if (lifespan <= 0) {
            this.isActive = false;
        }

        // EĞER GÖKYÜZÜNDEN DÜŞÜYORSA (Sadece sabit hızla aşağı iner)
        if (isFromSky) {
            if (exactY < targetY) {
                exactY += velocityY; // Sabit süzülme hızı
            } else {
                exactY = targetY;    // Yere çarptı, dur!
            }
        } 
        // EĞER AYÇİÇEĞİNDEN FIRLADIYSA (Senin mükemmel yerçekimi fiziğin çalışır)
        else {
            // YERÇEKİMİ KANUNU (Havadaysa veya hala yukarı çıkıyorsa)
            if (exactY < targetY || velocityY < 0) {
                exactX += velocityX; // Sağa/sola süzül
                exactY += velocityY; // Yukarı fırla / Aşağı düş
                velocityY += 0.5;    // YERÇEKİMİ: Saniyede hızı aşağı doğru çeker
            } else {
                exactY = targetY;    // Yere çarptı, dur!
            }
        }
    }

    // Farenin tıkladığı piksel, güneşin resminin içinde mi?
    public boolean isClicked(int mouseX, int mouseY) {
        return (mouseX >= exactX && mouseX <= exactX + 50 &&
                mouseY >= exactY && mouseY <= exactY + 50);
    }

    public int getValue() { return sunValue; }
    public double getExactX() { return exactX; }
    public double getExactY() { return exactY; }

    public BufferedImage getImage() {
        return ImageLoader.getImage("Sun");
    }
}