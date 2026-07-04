public class FastZombie extends Zombie {

    public FastZombie(int x, int y) {
        // super(x, y, health, damage, speedCooldown)
        // Orta düzey can: 200 (BasicZombie ile aynı)
        // Hasar gücü: 20 
        // Hız (speedCooldown): 30 (BasicZombie 60'tı. Bu zombi bekleme süresini 
        // yarıya indirdiği için iki kat daha hızlı yürüyecek!)
        super(x, y, 200, 20, 0.75); 
        this.maxHealth = health;
    }

    @Override
    public void update() {
        // Önünde bitki yoksa hızlıca sola doğru koşmaya devam et:
        move(); 
    }
}