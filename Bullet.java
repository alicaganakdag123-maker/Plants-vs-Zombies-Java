import java.awt.image.BufferedImage;
public class Bullet extends GameObject {
    private int damage;
    private double exactX; // Merminin pürüzsüz (ondalıklı) kayması için
    private double speed;  // Merminin uçuş hızı

    public Bullet(double startX, int startY, int damage) {
        super((int)startX, startY); 
        this.exactX = startX;
        this.damage = damage;
        this.speed = 0.15; // Zombilerden çok daha hızlı uçar!
    }

    @Override
    public void update() {
        // Mermiyi sağa doğru uçur
        exactX += speed;
        this.x = (int) exactX; // Çarpışma (grid) kontrolü için tam sayı X'i de güncelliyoruz

        // Eğer mermi ekranın en sağından (9. sütundan) dışarı çıkarsa, onu yok et (Hafıza dolmasın!)
        if (exactX > 9) {
            this.isActive = false;
        }
    }

    // Zombiye çarptığında tetiklenecek metot
    public void onHit(Zombie z) {
        z.takeDamage(damage); // Zombinin canını yak
        this.isActive = false; // Mermi hedefe çarpınca parçalanır (yok olur)
        System.out.println("Mermi zombiye çarptı! Zombi canı azaldı.");
    }

    public double getExactX() {
        return exactX;
    }

    public BufferedImage getImage() {
        return ImageLoader.getImage("Pea");
    }
}