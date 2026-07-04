import java.util.List;

public class CherryBomb extends Plant {
    private int explosionDamage = 1800; // Zombiye tek atacak hasar
    private int fuseTimer = 50;  // YENİ: 50 FPS * 1 saniye = 50 döngü (Kısa geri sayım)
    private boolean exploded = false;

    public CherryBomb(int x, int y) {
        super(x, y, 10000, 150); 
    }

    @Override
    public void update() {
        if (exploded) return; 

        // 1. ADIM: GERİ SAYIM (Bomba şişiyor, 1 saniyesi var...)
        fuseTimer--;
        
        // 2. ADIM: SÜRE DOLDU, PATLA!
        if (fuseTimer <= 0) {
            explode(); 
        }
    }

    // SADECE KENDİ HÜCRESİNDE PATLAYAN BOMBA
    private void explode() {
        System.out.println("💥💥 GÜÜÜM! CherryBomb (" + x + "," + y + ") hücresinde patladı!");
        exploded = true;
        
        List<Zombie> allZombies = GameManager.instance.getZombies();

        for (Zombie z : allZombies) {
            if (z.isActive()) {
                // Zombinin sana olan uzaklığını (satır ve sütun olarak) ölç
                int rowFarki = Math.abs(z.getY() - this.y);
                int colFarki = Math.abs((int)z.getExactX() - this.x);
                // YENİ: SADECE KENDİ HÜCRESİ (Satır farkı 0 VE Sütun farkı 0 olmalı)
                if (rowFarki <= 1 && colFarki <= 1) {
                    z.takeDamage(explosionDamage); 
                    System.out.println("🔥 Bir zombi tam hücrenin içindeydi ve küle döndü!");
                }
            }
        }

        // İNTİHAR (Bomba görevini tamamladı, kendini yok eder)
        this.takeDamage(this.health); 
        this.isActive = false;        
    }
}