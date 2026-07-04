public abstract class Zombie extends GameObject {
    protected int health;
    protected int maxHealth;
    protected int damage;          // Zombinin bitkiye vereceği hasar
    protected double speed;           // Zombinin hızı (Sayı büyüdükçe daha hızlı yürür)
    protected double moveProgress;    // Adım atmak için %100'e ulaşması gereken ilerleme sayacı
    protected boolean isFrozen;    // Buz mermisi yedi mi? (Üst üste yavaşlamasını engeller)
    // Zombinin o anki hücre içi ilerlemesini (0-100 arası) dışarıya verir
    public double getMoveProgress() {
        return moveProgress; 
    }

    public Zombie(int x, int y, int health, int damage, double speed) {
        super(x, y); // GameObject'in kurucusuna x ve y'yi gönder
        this.health = health;
        this.damage = damage;
        this.speed = speed; 
        this.maxHealth = health;
        
        this.moveProgress = 0;  // Başlangıçta ilerleme sıfır
        this.isFrozen = false;  // Doğduğunda donmuş değildir
    }

    public int getMaxHealth() { return this.maxHealth; } 
    public int getHealth() { return this.health; } 

    // --- HAREKET SİSTEMİ (Birikim Mantığı) ---
    public void move() { // Sende bu metodun adı update() de olabilir
        
        // EĞER ZOMBİ BUZLANMIŞSA (AĞIR ÇEKİM)
        if (slowTimer > 0) {
            // Hızını 3'e bölerek ekliyoruz (Normalin %33'ü hızında yürür)
            moveProgress += (speed / 2.0); 
            slowTimer--; // Sayacı her tick'te 1 azalt (Süre dolunca normale dönsün)
        } 
        // EĞER ZOMBİ NORMAL DURUMDAYSA
        else {
            moveProgress += speed; // Normal hızda yürümeye devam et
        }
        
        // İlerleme 100'ü geçerse 1 hücre adım at
        if (moveProgress >= 100) { 
            this.x--; // Bir hücre sola kay
            moveProgress -= 100; // Sayacı sıfırla
            // System.out.println("Zombi ilerledi..."); (Konsol kalabalıklaşmasın diye silebilirsin)
        }
    }

    // --- HASAR ALMA SİSTEMİ ---
    public void takeDamage(int damageTaken) {
        this.health -= damageTaken;
        if (this.health <= 0) {
            this.isActive = false; // Zombi öldü, sahneden silinecek!
            System.out.println("Zombi (" + x + "," + y + ") konumunda yok edildi! ☠️");
        }
    }

    // --- YAVAŞLATMA SİSTEMİ (SnowPea için) ---
    public void slowDown() {
        // Eğer zaten donmuşsa tekrar yavaşlatma (hız sürekli yarıya inmesin)
        if (!isFrozen) {
            // Hızı yarıya düşür. Math.max kullanıyoruz ki hız 0 olup zombi tamamen kilitlenmesin
            this.speed = Math.max(1, this.speed / 2); 
            this.isFrozen = true;
            System.out.println("Zombi donduruldu! Yeni hizi: " + this.speed);
        }
    }

    // GameManager'ın bitkiden can düşürmek için zombinin gücünü öğreneceği metot
    public int getDamage() {
        return this.damage;
    }
    
    // GameObject'ten miras aldığımız update() metodu hala abstract.
    // Her alt zombi (BasicZombie, RunZombie vb.) kendi update() metodunu yazıp 
    // içeride bu ana sınıfın move() metodunu çağıracak.
    public void addExtraHealth(int bonus) {
        this.health += bonus;
        this.maxHealth += bonus;
        System.out.println("Zombiye " + bonus + " ekstra can eklendi. Yeni can: " + this.health);
    }
    // Zombinin o anki pürüzsüz (ondalıklı) konumunu verir
    public double getExactX() {
        return this.x - (this.moveProgress / 100.0);
    }

    // Yavaşlatma sistemi için bir değişken ekle (Sınıfın en üstüne)
    protected int slowTimer = 0; 

    // Buz mermisi çarptığında bu metot çağrılacak
    public void applySlow() {
        this.slowTimer = 100; // Örn: Zombiyi 100 tick (yaklaşık 2 saniye) boyunca yavaşlat
    }
    // GamePanel'in zombinin donup donmadığını anlaması için
    public int getSlowTimer() {
        return this.slowTimer;
    }
}