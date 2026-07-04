import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class ImageLoader implements Serializable{
    private static Map<String, BufferedImage> images = new HashMap<>();

    private static final String YOL = "C:\\Users\\Casper\\Desktop\\BİL211 Proje\\images\\";

    public static void loadAllImages() {
        try {
            images.put("Peashooter", loadImage(YOL + "peashooter.png"));
            images.put("Sunflower", loadImage(YOL + "sunflower.png"));
            images.put("SnowPea", loadImage(YOL + "snowpea.png"));
            images.put("Wallnut", loadImage(YOL + "wallnut.png"));
            images.put("CherryBomb", loadImage(YOL + "cherrybomb.png"));
            images.put("BasicZombie", loadImage(YOL + "zombie1.png"));
            images.put("FastZombie", loadImage(YOL + "zombie2.png"));
            images.put("RunZombie", loadImage(YOL + "zombie3.png"));
            images.put("TankZombie", loadImage(YOL + "tankzombie.png"));
            images.put("Pea", loadImage(YOL + "pea.png"));
            images.put("IcePea", loadImage(YOL + "icepea.png"));
            images.put("Sun", loadImage(YOL + "sunshine.png"));
            images.put("Background", loadImage(YOL + "background.jpg"));
            images.put("Menu", loadImage(YOL + "Menu.jpeg"));
            images.put("SunflowerCard", loadImage(YOL + "sunflowercard.png"));
            images.put("PeashooterCard", loadImage(YOL + "peashootercard.png"));
            images.put("SnowPeaCard", loadImage(YOL + "snowpeacard.png"));
            images.put("WallnutCard", loadImage(YOL + "wallnutcard.png"));
            images.put("CherryBombCard", loadImage(YOL + "cherrybombcard.png"));
            images.put("MainMenu", loadImage(YOL + "MainMenu.jpeg"));
            images.put("PoleVaultingZombie", loadImage(YOL + "zombie3.png"));
            images.put("Repeater", loadImage(YOL + "repeater.png"));
            images.put("RepeaterCard", loadImage(YOL + "repeatercard.png"));
            images.put("Shovel", loadImage(YOL + "shovel.png"));
            images.put("BungeeZombie", loadImage(YOL + "bungiezombie.png"));
            images.put("Chomper", loadImage(YOL + "Chomper.png"));
            images.put("ChomperCard", loadImage(YOL + "ChomperCard.png"));
            images.put("PotatoMine", loadImage(YOL + "PotatoMine.png"));
            images.put("PotatoMineCard", loadImage(YOL + "PotatoMineCard.png"));
            images.put("Lawn_Mower", loadImage(YOL + "Lawn_Mower.png"));

            System.out.println("Görseller başarıyla yüklendi!");
        } catch (IOException e) {
            System.err.println("HATA: Görseller bulunamadı! Yol: " + YOL);
        }
    }

    private static BufferedImage loadImage(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            System.err.println("🚨 DİKKAT! DOSYA BULUNAMADI: " + file.getAbsolutePath());
        }
        return ImageIO.read(file);
    }

    public static BufferedImage getImage(String name) {
        return images.get(name);
    }
}