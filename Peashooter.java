public class Peashooter extends Plant {
    private int attackDamage;     // Bezelyenin zombiye vereceği hasar
    private int attackCooldown;   // İki atış arasındaki bekleme süresi (örneğin 30 tick/kare)
    private int currentCooldown;  // Atış yapabilmek için geriye sayan sayaç

    // Constructor (Yapıcı Metot)
    public Peashooter(int x, int y) {
        // super(x, y, health, cost);
        super(x, y, 3000, 100); 
        
        this.attackDamage = 20;   // Standart bezelye hasarı
        this.attackCooldown = 40; // Oyun döngüsü hızına göre ayarlanacak bekleme süresi
        this.currentCooldown = 0; // İlk koyulduğunda anında ateş edebilsin diye 0 yapıyoruz
    }

    // GameObject sınıfından miras aldığımız ve içini doldurmak zorunda olduğumuz metot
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

    // Peashooter'a özel ateş etme metodu
    private void shoot() {
        // Bitkinin X konumunun tam sağından (x + 0.5) mermiyi başlatıyoruz
        Bullet b = new Bullet(this.x + 0.5, this.y, this.attackDamage);
        
        // GameManager'a mermiyi sahaya sürmesini söylüyoruz!
        GameManager.instance.spawnBullet(b);
        System.out.println("Peashooter (" + x + "," + y + ") konumundan bir bezelye fırlattı!");
    }
}