public class TankZombie extends Zombie {

    public TankZombie(int x, int y) {
        // super(x, y, health, damage, speedCooldown)
        // Yüksek Can: 500 (Diğer zombiler 200'dü, bu tam bir tank!)
        // Hasar gücü: 20 (Bitkileri ezerek geçecek)
        // Yüksek Hız (speedCooldown): 15 (RunZombie ile aynı hızda depar atıyor)
        super(x, y, 500, 20, 1); 
        this.maxHealth = health;
    }

    @Override
    public void update() {
        // Önünde bitki yoksa hızla sola doğru koşmaya devam et:
        move(); 
    }
}