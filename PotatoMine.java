import java.util.List;

public class PotatoMine extends Plant { 

    private int explosionDamage = 1800; // Zombiye tek atacak hasar
    private boolean isArmed = false;    // YENİ: Mayın kuruldu mu? (State)

    public PotatoMine(int x, int y) {
        super(x, y, 300, 25); // Canı bilerek düşük (300) ki kurulmadan önce zombi gelirse çabuk yesin
        this.isActive = true;

        // --- SİHİRLİ DOKUNUŞ: Eklendiği an arka planda kurulma sürecini başlat ---
        new Thread(() -> {
            try {
                System.out.println("🥔 Patates Mayını (" + x + "," + y + ") toprağa ekildi, kuruluyor...");
                
                // Arka planda ana oyunu dondurmadan 3 saniye bekle
                Thread.sleep(3000); 
                
                // Uyandığımızda mayın hala hayattaysa (zombi yememişse) KİLİDİ AÇ!
                if (this.isActive()) {
                    this.isArmed = true; 
                    System.out.println("🔴 Patates Mayını (" + x + "," + y + ") KURULDU! Basan yanar!");
                }
            } catch (InterruptedException e) {
                System.out.println("❌ Mayın kurulamadı!");
            }
        }).start(); // İşçiyi arka planda başlat!
    }

    @Override
    public void update() {
        // Eğer mayın henüz KURULMADIYSA hiçbir şey yapma (Zombi gelirse bunu normal bitki gibi yer)
        if (!isArmed) return;

        // EĞER KURULDUYSA: Radar gibi her saniye üstünde zombi var mı diye tetikte bekle!
        List<Zombie> allZombies = GameManager.instance.getZombies();
        for (Zombie z : allZombies) {
            
            // Zombi aktifse ve bizimle aynı satır/sütundaysa GÜÜÜM!
            if (z.isActive() && z.getY() == this.y && z.getX() == this.x) {
                explode(allZombies);
            }
        }
    }

    // Senin yazdığın o harika patlatma metodu (Sadece x ve y kontrolünü update içine aldık)
    private void explode(List<Zombie> allZombies) {
        System.out.println("💥💥 GÜÜÜM! PotatoMine (" + x + "," + y + ") patladı!");
        
        // Aynı hücredeki tüm zombilere (eğer üst üste binmişlerse) hasar ver
        for (Zombie z : allZombies) {
            if (z.isActive() && z.getY() == this.y && z.getX() == this.x) {
                z.takeDamage(explosionDamage);
            }
        }
        
        // Mayın görevini tamamladı, kendini yok et
        this.isActive = false; 
    }
}