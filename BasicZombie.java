public class BasicZombie extends Zombie {

    public BasicZombie(int x, int y) {
        // super(x, y, health, damage, speedCooldown)
        // Orta düzey can: 200
        // Hasar gücü: 20 (Bitkiyi yavaş yavaş yiyecek)
        // Düşük hız (speedCooldown): 60 (Yani her 60 tick'te/döngüde 1 adım atacak)
        super(x, y, 200, 20, 0.5); 
        this.maxHealth = health;
    }

    @Override
    public void update() {
        // İleride GameManager'dan "Önünde bitki var mı?" diye kontrol edeceğiz.
        // Eğer bitki YOKSA yürümeye devam etmeli:
        
        /* if (!GameManager.isPlantAt(this.x - 1, this.y)) {
            move(); // Üst sınıftaki (Zombie) yürüme metodunu çağır
        } else {
            // Önünde bitki varsa yürüme, GameManager zaten senin hasarını alıp 
            // bitkinin takeDamage metoduna gönderecek!
        }
        */
        
        // Şimdilik sadece düz yürümesi için move metodunu açık bırakıyoruz:
        move(); 
    }
}