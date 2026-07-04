public class PoleVaultingZombie extends Zombie {

    // Bu zombiye özel değişken: Sırığı elinde mi, atladı mı?
    private boolean hasVaulted;

    public PoleVaultingZombie(int x, int y) {
        // super(x, y, health, damage, speed)
        // Can: 250 (Orta üstü)
        // Hasar: 20
        // Hız: 1.5 (Başlangıçta sırıkla koşarken RunZombie'den bile hızlı olsun)
        super(x, y, 250, 20, 1.5); 
        this.hasVaulted = false; // Doğduğunda sırığı var, henüz atlamadı
        this.maxHealth = health;
    }

    // Dışarıdan zombinin atlayıp atlamadığını kontrol etmek için getter
    public boolean hasVaulted() {
        return this.hasVaulted;
    }

    // GameManager'dan çağrılacak özel atlama metodu
    public void jumpOver() {
        if (!hasVaulted) {
            this.x = this.x - 1; // Bir hücre sola (bitkinin arkasına) atla
            this.moveProgress = 0; // Animasyon/Hücre içi ilerleme sayacını sıfırla
            
            this.speed = 0.5; // Sırığı bıraktığı için hızı normal zombi hızına (0.5) düşer
            this.hasVaulted = true; // Bayrağı kaldır, artık başka bitkiden atlayamaz
            
            System.out.println("🏃‍♂️💨 Sırıkla Atlayan Zombi bitkinin üzerinden aştı! Hızı yavaşladı.");
        }
    }

    // GameObject'ten gelen zorunlu update metodu
    @Override
    public void update() {
        // Kendi özel bir yürüme mantığı yoksa, Zombie sınıfındaki move() metodunu çağırır.
        move(); 
    }
}