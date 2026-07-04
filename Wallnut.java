public class Wallnut extends Plant {

    public Wallnut(int x, int y) {
        // super(x, y, health, cost)
        // Peashooter'ın canı 100'dü. Ceviz "Yüksek Can" dediği için ona 400 veriyoruz.
        // Orta maliyet dediği için (Peashooter 100, Sunflower 50 idi) buna da 50 veya 75 diyebiliriz. 
        // Klasik oyundaki gibi 50 diyelim.
        super(x, y, 18000, 50); 
    }

    @Override
    public void update() {
        // Ceviz aktif bir eylem yapmaz (ateş etmez veya güneş üretmez).
        // Sadece hücresinde durur ve zombiler ona vurdukça üst sınıfındaki (Plant) 
        // takeDamage() metodu çalışır.
        // Bu yüzden update metodu şimdilik boş kalabilir.
        // İleride "canı yarıya inince çatlamış ceviz resmi göster" gibi 
        // görsel kodlar eklemek istersen burayı kullanacağız.
    }
}