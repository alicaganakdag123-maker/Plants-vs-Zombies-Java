import java.awt.image.BufferedImage;
public class IceBullet extends Bullet {

    public IceBullet(double startX, int startY, int damage) {
        // Üst sınıf olan Bullet'a değerleri yolluyoruz
        super(startX, startY, damage); 
    }

    // Çarpışma anını EZİYORUZ (Override) ve kendi kurallarımızı yazıyoruz
    @Override
    public void onHit(Zombie z) {
        z.takeDamage(20);      // Normal hasarını ver (Bullet sınıfında damage private ise direkt 20 yazabilirsin)
        z.applySlow();         // ZOMBİYİ YAVAŞLAT! 🧊
        this.setActive(false); // Mermiyi yok et
        
        System.out.println("🧊 BUZ MERMİSİ ÇARPTI! Zombi yavaşladı ve hasar aldı.");
    }

    // Buz mermisi resmini döndürür
    @Override
    public BufferedImage getImage() {
        return ImageLoader.getImage("IcePea");
    }
}