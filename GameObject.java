import java.io.Serializable;

public abstract class GameObject implements Serializable{
    protected int x; // Sütun (0-8 arası) veya piksel konumu
    protected int y; // Satır (0-4 arası)
    protected boolean isActive; // Nesne sahneden silinmeli mi?

    public GameObject(int x, int y) {
        this.x = x;
        this.y = y;
        this.isActive = true; // Doğduğunda aktiftir
    }

    // Her nesnenin oyunun her bir anında (tick) yapacağı bir eylem vardır.
    // Zombi yürür, bitki ateş eder, mermi uçar.
    // Bu yüzden bu metodu abstract yapıp içini alt sınıflara bırakıyoruz.
    public abstract void update();

    // Getter ve Setter metotları (Encapsulation için)
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}