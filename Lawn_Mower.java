import java.util.List;

public class Lawn_Mower extends GameObject {
    
    // DİKKAT: x ve y'yi sildik çünkü GameObject'ten miras aldık!
    private int damage;
    private double exactX;       // Makinenin yumuşak (animasyonlu) kayması için küsuratlı X
    private boolean isMoving;    // YENİ: Makine tetiklendi mi? (State Makinesi)

    public Lawn_Mower(int x, int y) {
        super(x, y); // GameObject'in x ve y'sini doldur
        this.exactX = x;
        this.damage = 10000;
        this.isMoving = false; // Doğduğunda duruyor
    }

    @Override
    public void update() {
        GameManager manager = GameManager.instance;
        List<Zombie> zombies = manager.getZombies();

        // DURUM 1: EĞER MAKİNE HENÜZ TETİKLENMEDİYSE (Bekliyorsa)
        if (!isMoving) {
            for (Zombie z : zombies) {
                // Zombi hayattaysa, makineyle aynı satır daysa ve makinenin üstüne (veya arkasına) geldiyse
                if (z.isActive() && z.getY() == this.y && z.getX() <= this.x) {
                    this.isMoving = true; // MAKİNEYİ ÇALIŞTIR!
                    System.out.println("🚜 Çim Biçme Makinesi " + this.y + ". satırda tetiklendi!");
                    break; 
                }
            }
        } 
        
        // DURUM 2: EĞER MAKİNE TETİKLENDİYSE (Gaza bastıysa)
        else {
            // While döngüsü yok! update zaten saniyede 50 kere çalışıyor.
            // Her tick'te birazcık sağa kaydır (Mermi gibi yumuşak gitsin)
            exactX += 0.15; 
            this.x = (int) exactX; // Gerçek grid X'ini güncelle

            // İlerlerken o satırdaki, makinenin X'inden küçük veya eşit olan TÜM zombileri ez!
            for (Zombie z : zombies) {
                if (z.isActive() && z.getY() == this.y && z.getX() <= this.x) {
                    z.takeDamage(damage);
                    System.out.println("💥 Makine zombiyi ezdi geçti!");
                }
            }

            // Makine ekranın dışına (9. sütunun sağına) çıktıysa kendini yok etsin
            if (this.x > 9) {
                this.isActive = false; 
            }
        }
    }

    // Çizerken yumuşak X'i kullanmak istersen diye Getter (İsteğe bağlı)
    public double getExactX() {
        return exactX;
    }
}