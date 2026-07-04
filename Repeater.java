public class Repeater extends Plant {
    private int attackDamage;
    int firstCooldown;
    int secondCooldown;
    int currentCooldown1;
    int currentCooldown2;
    boolean ilkmermiatıldı;
    public Repeater(int x , int y){
        super(x,y,3000,150);
        this.firstCooldown = 50;
        this.secondCooldown = 10;
        this.currentCooldown1 = 0;
        this.currentCooldown2 = 10;
        this.attackDamage = 20;
        this.ilkmermiatıldı = false;
    }
    private void shoot(){
        Bullet b = new Bullet(this.x + 0.5, this.y, this.attackDamage);
        GameManager.instance.spawnBullet(b);
        System.out.println("Repeater (" + x + "," + y + ") konumundan bir bezelye fırlattı!");
    }
    @Override
    public void update() {
        if(ilkmermiatıldı == true && currentCooldown2 > 0){
            currentCooldown2--;
        }else if(ilkmermiatıldı == true){
            if (GameManager.instance.isZombieInRow(this.y)){
                shoot();
                currentCooldown2 = secondCooldown;
                ilkmermiatıldı = false;
            }
        }
        if (currentCooldown1 > 0) {
            currentCooldown1--;
        }else {
            // GameManager'daki radara soruyoruz: "Benim satırımda (this.y) zombi var mı?"
            if (GameManager.instance.isZombieInRow(this.y)) {
                shoot();
                currentCooldown1 = firstCooldown;
                ilkmermiatıldı = true;
                
            } 
        }
    }
}
