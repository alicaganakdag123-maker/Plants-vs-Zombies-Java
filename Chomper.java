import java.util.List;

public class Chomper extends Plant{
    private int attackDamage;
    private int attackCooldown;   
    private int currentCooldown;
    GameManager manager = GameManager.instance;

    public Chomper(int x,int y){
        super(x,y,3000,150);
        this.attackDamage = 10000;   
        this.attackCooldown = 500; // Oyun döngüsü hızına göre ayarlanacak bekleme süresi
        this.currentCooldown = 0; // İlk koyulduğunda anında ateş edebilsin diye 0 yapıyoruz
    }

    @Override
    public void update() {
        if(currentCooldown > 0){
            currentCooldown--;
        }else{
            eat();
        }
    }

    public void eat(){
        List<Zombie> allZombies = GameManager.instance.getZombies();
        if(currentCooldown > 0){
            currentCooldown--;
        }

        for (Zombie z : allZombies) {
            if (z.isActive()) {
                // Zombinin sana olan uzaklığını (satır ve sütun olarak) ölç
                int rowFarki = Math.abs(z.getY() - this.y);
                int colFarki = Math.abs((int)z.getExactX() - this.x);
                // YENİ: SADECE KENDİ HÜCRESİ (Satır farkı 0 VE Sütun farkı 0 olmalı)
                if (rowFarki == 0 && colFarki == 0) {
                    z.takeDamage(attackDamage); 
                    System.out.println("Zombiyi yedi");
                    currentCooldown = attackCooldown;
                    break;
                }
            }
        }
    }


}
