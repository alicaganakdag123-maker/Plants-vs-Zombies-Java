import java.util.Random;
public class Sunflower extends Plant {
    private int produceCooldown;
    private int currentCooldown;
    Random rd = new Random();

    public Sunflower(int x, int y) {
        super(x, y, 3000, 50);
        this.produceCooldown = rd.nextInt(400,601); 
        this.currentCooldown = produceCooldown;
    }

    @Override
    public void update() {
        if (currentCooldown > 0) {
            currentCooldown--;
        } else {
            produceSun();
            currentCooldown = produceCooldown; // Sayacı başa sar
        }
    }

    private void produceSun() {
        // Kendi koordinatında bir güneş yarat ve GameManager'a fırlattır!
        Sun newSun = new Sun(this.x, this.y);
        GameManager.instance.spawnSun(newSun);
    }
}