import javax.swing.SwingUtilities;

public class Main {
    
    public static void main(String[] args) {
        System.out.println("Java'nin calistigi klasor: " + new java.io.File(".").getAbsolutePath());
        System.out.println("Oyun basliyor, gorseller yukleniyor...");
        
        ImageLoader.loadAllImages();

        SwingUtilities.invokeLater(() -> new GameFrame());
    }
}