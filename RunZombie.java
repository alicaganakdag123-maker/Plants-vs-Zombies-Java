public class RunZombie extends Zombie {

    public RunZombie(int x, int y) {
        // super(x, y, health, damage, speedCooldown)
        // Orta düzey can: 200 
        // Hasar gücü: 20
        // Çok Yüksek Hız (speedCooldown): 15 (FastZombie'den bile 2 kat daha hızlı!)
        super(x, y, 200, 20, 1); 
        this.maxHealth = health;
    }

    @Override
    public void update() {
        // Önünde bitki yoksa hızla depar atarak sola doğru koşmaya devam et:
        move(); 
    }
}