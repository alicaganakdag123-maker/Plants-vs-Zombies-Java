import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class GameManager implements Serializable {
    private static final long serialVersionUID = 1L; // Kayıt dosyası versiyon kontrolü

    public static GameManager instance;
    private boolean showWaveWarning = false;
    private boolean isVictory = false; // ZAFER BAYRAĞI
    private boolean isGameOver = false; // KAYBETME BAYRAĞI
    private boolean isPaused = false; // DURDURMA BAYRAĞI

    private Plant[][] plantGrid; 
    private List<Zombie> zombies;
    private List<Zombie> pendingZombies;
    private List<Bullet> bullets;
    private List<Sun> suns;
    public List<Lawn_Mower> lawns;
    
    private int sun = 500;
    private int normalSpawnCount = 0;
    private int currentWave = 0;
    private boolean isWaveActive = false;
    private int delayTimer = 0;
    private Random random = new Random();

    public GameManager() {
        instance = this;
        plantGrid = new Plant[5][9];
        zombies = new ArrayList<>();
        bullets = new ArrayList<>();
        suns = new ArrayList<>();
        pendingZombies = new ArrayList<>();
        new SkySunThread().start();
        lawns = new ArrayList<>();
        for(int i = 0;i<=4;i++){
            this.spawnMower(new Lawn_Mower(0, i));
        }
    }

    // --- GETTERS (UI Tarafı İçin Kritik) ---
    public int getSun() { return sun; }
    public List<Zombie> getZombies() { return zombies; }
    public List<Bullet> getBullets() { return bullets; }
    public List<Sun> getSuns() { return suns; }
    public Plant[][] getPlantGrid() { return plantGrid; }
    public boolean isGameOver() { return isGameOver; }
    public boolean isVictory() { return isVictory; }
    public boolean isShowWaveWarning() { return showWaveWarning; }
    public boolean isPaused() { return isPaused; }

    public void addSun(int amount) { sun += amount; }
    public void spendSun(int amount) { if (sun >= amount) sun -= amount; }
    
    // Zamanı durdur/başlat geçişi
    public void togglePause() { this.isPaused = !this.isPaused; }

    public void updateAll() {
        // --- OYUN DURMA KOŞULU ---
        // Eğer zafer, mağlubiyet veya PAUSE varsa, dünya dursun!
        if (isGameOver || isVictory){printLastGameLog();
            findRecordWave();
        }
        if (isGameOver || isVictory || isPaused) return;

        synchronized(pendingZombies) {
            if (!pendingZombies.isEmpty()) {
                zombies.addAll(pendingZombies); // İçeridekileri ana listeye kopyala
                pendingZombies.clear();         // Odayı bir sonraki dalga için boşalt
            }
        }

        for(Lawn_Mower l : lawns){
            l.update();
        }

        handleNormalSpawn();

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 9; col++) {
                Plant p = plantGrid[row][col];
                if (p != null) {
                    p.update();
                    if (!p.isActive()) plantGrid[row][col] = null;
                }
            }
        }

        synchronized(zombies) {
            for (Zombie z : zombies) {
                int currentX = z.getX();
                int currentY = z.getY();

                // KAYBETME ŞARTI: Zombi kapıya dayandı!
                if (currentX < 0) {
                    isGameOver = true;
                    createGameLog(false);
                    System.out.println("🧠 MEYVEEEEEER! Zombiler eve girdi!");
                    return;
                }

                if (currentX >= 0 && currentX < 9 && plantGrid[currentY][currentX] != null) {
                    Plant targetPlant = plantGrid[currentY][currentX];
                    if(z instanceof PoleVaultingZombie){
                        PoleVaultingZombie sırıklı = (PoleVaultingZombie) z;
                        sırıklı.jumpOver();
                    }
                    targetPlant.takeDamage(z.getDamage());
                } else {
                    z.update();
                }
            }
        }

        for (Bullet b : bullets) {
            b.update();
            synchronized(zombies) {
                for (Zombie z : zombies) {
                    if (z.isActive() && b.getY() == z.getY()) {
                        if (b.getExactX() >= z.getExactX()) {
                            b.onHit(z);
                            break; 
                        }
                    }
                }
            }
        }

        for (Sun s : suns) s.update();

        synchronized(zombies) { zombies.removeIf(z -> !z.isActive()); }
        bullets.removeIf(b -> !b.isActive());
        suns.removeIf(s -> !s.isActive());
    }

    public void spawnZombie(Zombie z) { 
        synchronized(pendingZombies) {
            pendingZombies.add(z); // Zombiyi doğrudan sahneye değil, bekleme odasına al!
        }
    }
    public void spawnMower(Lawn_Mower l) { lawns.add(l); }
    public void spawnBullet(Bullet b) { bullets.add(b); }
    public void spawnSun(Sun s) { suns.add(s); }

    public boolean placePlant(Plant p, int row, int col) {
        if (row >= 0 && row < 5 && col >= 0 && col < 9 && plantGrid[row][col] == null) {
            plantGrid[row][col] = p;
            return true;
        }
        return false;
    }

    public void handleNormalSpawn() {
        if(delayTimer <= 0){
            delayTimer++;
            return;
        }
        if (isWaveActive) return; 
        if (random.nextInt(5) < 2) {
            int row = random.nextInt(5);
            spawnZombie(random.nextBoolean() ? new BasicZombie(8, row) : new FastZombie(8, row));
            normalSpawnCount++;
            if (normalSpawnCount >= 8) startNextWave();
        }
    }

    private void startNextWave() {
        isWaveActive = true;
        currentWave++;
        new WaveThread(currentWave).start();
    }

    private class WaveThread extends Thread {
        private int waveNum;
        public WaveThread(int n) { this.waveNum = n; }

        @Override
        public void run() {
            try {
                showWaveWarning = true;
                Thread.sleep(3000);
                showWaveWarning = false;

                int total = 5 + (waveNum * 3); 
                int delay = Math.max(800, 3000 - (waveNum * 400)); 
                int healthBonus = (waveNum) * 100; 

                for (int i = 0; i < total; i++) {
                    Thread.sleep(delay);
                    
                    // Oyun duraklatılmışsa dalga zombilerini göndermeyi de beklet
                    while(isPaused) {
                        Thread.sleep(500);
                    }

                    int row = random.nextInt(5);
                    Zombie z = selectRandomZombie(row, healthBonus);
                    synchronized(zombies) { spawnZombie(z); }
                }

                Thread.sleep(5000); 
                onWaveFinished();

            } catch (InterruptedException e) {
                showWaveWarning = false;
            }
        }
    }

    // =======================================================
    // --- BAĞIMSIZ GÖKYÜZÜ GÜNEŞİ MOTORU (THREAD) ---
    // =======================================================
    private class SkySunThread extends Thread {
        
        @Override
        public void run() {
            System.out.println("☀️ Gökyüzü Güneş Motoru (Thread) çalışmaya başladı!");
            
            // Oyun devam ettiği sürece bu işçi sonsuza kadar çalışacak
            while (!isGameOver && !isVictory) {
                try {
                    // 1. ADIM: 6 Saniye (6000 milisaniye) bekle (Eski sistemdeki 300 tick'in karşılığı)
                    Thread.sleep(6000); 

                    // 2. ADIM: Eğer oyun DURDURULDUYSA (Pause), güneş atmayı da beklet
                    while (isPaused) {
                        Thread.sleep(500); // Yarım saniyede bir uyanıp "oyun devam ediyor mu" diye bakar
                    }

                    // 3. ADIM: Süre doldu ve oyun akıyor, güneşi yarat!
                    int rastgeleX = 250 + random.nextInt(700); 
                    int duracagiY = 200 + random.nextInt(400); 
                    
                    Sun skySun = new Sun(rastgeleX, -50, duracagiY);

                    // Güneşi listeye ekle (Listelerimizi güvenli CopyOnWriteArrayList yaptığımız için çökmez)
                    spawnSun(skySun);
                    
                    
                } catch (InterruptedException e) {
                    System.out.println("❌ Gökyüzü motoru durduruldu.");
                    break; // Hata alırsak sonsuz döngüyü kır ve işçiyi öldür
                }
            }
        }
    }

    public void repair(Plant p){

                    p.health += 30000;
            }

    private void onWaveFinished() {
        if (currentWave >= 2) {
            while(!zombies.isEmpty()) {
                try { Thread.sleep(500); } catch(Exception e){}
            }
            isVictory = true; 
            createGameLog(true);
            System.out.println("🏆 TEBRİKLER! Bahçe güvende!");
        } else {
            isWaveActive = false;
        }
    }

    private Zombie selectRandomZombie(int row, int bonus) {
        int r = random.nextInt(100);
        Zombie z;
        if (r < 40) z = new BasicZombie(8, row);
        else if (r < 70) z = new FastZombie(8, row);
        else if (r < 90) z = new RunZombie(8, row);
        else z = new TankZombie(8, row);
        z.addExtraHealth(bonus);
        return z;
    }

    // --- ZOMBİ RADARI ---
    public boolean isZombieInRow(int row) {
        synchronized(zombies) {
            for (Zombie z : zombies) {
                if (z.isActive() && z.getY() == row) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isZombieInCol(int col){
        synchronized(zombies){
            for(Zombie z : zombies){
                if(z.isActive() && z.getX() == col){
                    return true;
                }
            }
        }
        return false;
    }

    

    // ==========================================
    // --- KAYDET / YÜKLE (SAVE / LOAD) METOTLARI
    // ==========================================

    // ==========================================
    // --- KAYDET / YÜKLE (SAVE / LOAD) METOTLARI
    // ==========================================

    // ==========================================
    // --- KAYDET / YÜKLE (SAVE / LOAD) METOTLARI
    // ==========================================

    public void saveGame(String fileName) {
        // SİHİRLİ DOKUNUŞ: Sadece dosya adını veriyoruz. 
        // Böylece nerede çalışıyorsa doğrudan kendi yanına kaydeder!
        java.io.File hedefDosya = new java.io.File(fileName);

        try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(new java.io.FileOutputStream(hedefDosya))) {
            out.writeObject(this);
            System.out.println("💾 Oyun başarıyla projenin içine kaydedildi: " + hedefDosya.getAbsolutePath());
        } catch (java.io.IOException e) {
            System.out.println("❌ Kayıt hatası: " + e.getMessage());
        }
    }

    public static GameManager loadGame(String fileName) {
        // Yine sadece dosya adını veriyoruz, kendi yanındaki dosyayı bulup okuyor.
        java.io.File hedefDosya = new java.io.File(fileName);

        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.FileInputStream(hedefDosya))) {
            
            GameManager loadedManager = (GameManager) in.readObject();
            
            // --- HAYAT KURTARAN SATIR ---
            // Dosyadan okunan yöneticiyi, sistemin yeni ana yöneticisi (instance) yapıyoruz!
            GameManager.instance = loadedManager; 
            
            System.out.println("📂 Kayıt başarıyla yüklendi!");
            return loadedManager;
            
        } catch (java.io.IOException | ClassNotFoundException e) {
            System.out.println("❌ Yükleme hatası (veya henüz kayıt yok): " + e.getMessage());
            return null;
        }
    }

    // ==========================================
    // --- OYUN SONU LOG (ÖZET) YAZDIRMA METODU
    // ==========================================
    public void createGameLog(boolean kazanildiMi) {
        // Dosyanın adı. Projenin ana klasöründe oluşacak.
        String dosyaAdi = "oyun_ozeti.txt";
        
        // Sınavda şov yapacağın yer: "try-with-resources" yapısı.
        // Bu yapı sayesinde işin bitince dosyayı (close) ile kapatmayı unutma riskin kalmaz, Java kendi kapatır.
        // FileWriter'daki "true" parametresi: Dosya varsa silme, alt satırdan eklemeye devam et (Append) demektir!
        try (java.io.FileWriter fw = new java.io.FileWriter(dosyaAdi, true);
             java.io.BufferedWriter bw = new java.io.BufferedWriter(fw);
             java.io.PrintWriter out = new java.io.PrintWriter(bw)) {

            // Sahadaki aktif bitkileri sayalım
            int bitkiSayisi = 0;
            for (int r = 0; r < 5; r++) {
                for (int c = 0; c < 9; c++) {
                    if (plantGrid[r][c] != null) {
                        bitkiSayisi++;
                    }
                }
            }

            // Dosyaya satır satır yazdırıyoruz
            out.println("========== YENİ OYUN SONUCU ==========");
            out.println("Sonuç          : " + (kazanildiMi ? "ZAFER 🏆" : "MAĞLUBİYET 💀"));
            out.println("Ulaşılan Dalga : " + currentWave);
            out.println("Kalan Güneş    : " + sun);
            out.println("Sahadaki Bitki : " + bitkiSayisi);
            out.println("Zaman Damgası  : " + new java.util.Date()); // O anki tarih ve saati atar
            out.println("======================================\n");

            System.out.println("📝 Oyun özeti " + dosyaAdi + " dosyasına başarıyla yazıldı!");

        } catch (java.io.IOException e) {
            System.out.println("❌ Dosya yazma hatası: " + e.getMessage());
        }
    }

    public void printLastGameLog(){
        String dosyaadi = "oyun_ozeti.txt";
        try(FileReader fr = new FileReader(dosyaadi);
            BufferedReader br = new BufferedReader(fr);
            Scanner scanner = new Scanner(br)){
                int count = 0;
                String line ;
                while(scanner.hasNextLine()){
                    line = scanner.nextLine();
                    if(line.contains("YENİ")){
                        count++;
                    }
                }
                System.out.println("Toplam oynanan oyun sayısı : "+count);
                
        }catch(Exception e){

        }
    }

    public void findRecordWave(){
        try(FileReader fr = new FileReader("oyun_ozeti.txt");
            BufferedReader br = new BufferedReader(fr)){
                String line = br.readLine();
                int max = 0;
                int sayı;
                String wave;
                while(line != null){
                    if(line.contains("Ulaşılan Dalga")){
                        String[] dizi = line.split(":");
                        wave = dizi[1].trim();
                        sayı = Integer.parseInt(wave);
                        max = Math.max(sayı,max);
                    }
                    line = br.readLine();
                }
                System.out.println("Maksimum dalga: "+max); 
            }catch(IOException E){}
    }

    /*public void oyunuKaydet(List<Zombie> sahnedekiZombiler) {
        // Uzantının .txt olmamasına dikkat et, genelde .dat veya .bin yapılır.
        try (FileOutputStream fos = new FileOutputStream("savegame.dat");
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
             
            // BÜTÜN LİSTEYİ TEK HAMLEDE DOSYAYA YAZ! 
            oos.writeObject(sahnedekiZombiler); 
            
            System.out.println("💾 Oyun başarıyla binary olarak kaydedildi!");
            
        } catch (Exception e) {
            System.out.println("Kayıt hatası: " + e.getMessage());
        }
    } */

    /*public void oyunuYukle() {
        try (FileInputStream fis = new FileInputStream("savegame.dat");
             ObjectInputStream ois = new ObjectInputStream(fis)) {
             
            // Dosyadaki baytları oku ve (List<Zombie>) tipine zorla (Casting)
            List<Zombie> yuklenenZombiler = (List<Zombie>) ois.readObject();
            
            // Artık elinde oyuncunun dün bıraktığı zombiler var, ana listeye eşitle!
            GameManager.instance.zombies = yuklenenZombiler;
            
            System.out.println("📂 Oyun başarıyla yüklendi! Zombiler geri döndü.");
            
        } catch (Exception e) {
            System.out.println("Yükleme hatası: " + e.getMessage());
        }
    } */
}