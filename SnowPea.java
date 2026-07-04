public class SnowPea extends Plant {
    private int attackDamage;
    private int attackCooldown;
    private int currentCooldown;

    public SnowPea(int x, int y) {
        // super(x, y, health, cost)
        // Orta düzey can için 100, kuralda belirtilen maliyet için 175 veriyoruz.
        super(x, y, 3000, 175);
        
        this.attackDamage = 20;   // Standart hasar vurur
        this.attackCooldown = 40; // Peashooter ile aynı atış hızı
        this.currentCooldown = 0; // İlk atışı hemen yapsın
    }

    @Override
    public void update() {
        // Eğer bekleme süresi bitmediyse sayacı azalt
        if (currentCooldown > 0) {
            currentCooldown--;
        } 
        // Sayaç sıfırlandıysa, ateş etmeden önce KORİDORU KONTROL ET
        else {
            // GameManager'daki radara soruyoruz: "Benim satırımda (this.y) zombi var mı?"
            if (GameManager.instance.isZombieInRow(this.y)) {
                shoot();
                // Sadece ateş ettiğinde sayacı başa sar ki, zombi yokken hep "ateşe hazır" beklesin
                currentCooldown = attackCooldown; 
            }
        }
    }

    private void shoot() {
        // x + 0.5 yaparak bitkinin tam ağzından çıkarıyoruz
        IceBullet iceB = new IceBullet(this.x + 0.5, this.y, this.attackDamage);
        
        // GameManager'a buza dönüşmüş mermiyi yolla
        GameManager.instance.spawnBullet(iceB);
        
        System.out.println("SnowPea (" + x + "," + y + ") konumundan dondurucu bir bezelye fırlattı! 🧊");
    }
}