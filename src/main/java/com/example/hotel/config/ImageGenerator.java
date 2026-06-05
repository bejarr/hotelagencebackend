package com.example.hotel.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

@Component
public class ImageGenerator implements CommandLineRunner {

    private static final String[] HOTEL_NAMES = {
            "Hotel Lumiere", "Le Jardin", "Eiffel Stay", "Seine View", "Montmartre Retreat",
            "Cote d'Azur Lodge", "Bayview Resort", "Menton Palace", "Marina Suites", "Provence Villa",
            "Lyon Grand Hotel", "Rhône Comfort", "Vieux Lyon Inn", "Lyon City Center", "Historic Lyon House",
            "Bordeaux Chateau", "Wine Country Hotel", "Garonne Riverside", "Sunset Bordeaux", "Bordeaux Suites",
            "Cannes Beach Hotel", "Saint-Tropez Escape", "Nice Panorama", "Paris Opera Hotel", "Lyon Business Suites",
            "Bordeaux Terrace", "Provence Hideaway", "Marseille Harbor Inn", "Calanques Retreat", "Old Port Residence"
    };

    private static final int[][] COLORS = {
            {70, 130, 180}, {34, 139, 34}, {184, 134, 11}, {220, 20, 60}, {75, 0, 130},
            {0, 206, 209}, {255, 165, 0}, {199, 21, 133}, {0, 100, 0}, {148, 0, 211},
            {139, 0, 0}, {0, 0, 139}, {105, 105, 105}, {47, 79, 79}, {64, 224, 208},
            {186, 85, 59}, {205, 92, 92}, {139, 69, 19}, {210, 180, 140}, {160, 82, 45},
            {30, 144, 255}, {135, 206, 235}, {100, 149, 237}, {176, 196, 222}, {173, 216, 230},
            {240, 128, 128}, {244, 164, 96}, {255, 218, 185}, {255, 228, 196}, {240, 255, 240}
    };

    @Override
    public void run(String... args) throws Exception {
        File uploadDir = new File(System.getProperty("user.dir"), "uploads/hotels");
        uploadDir.mkdirs();

        for (int i = 0; i < HOTEL_NAMES.length; i++) {
            File imageFile = new File(uploadDir, "hotel_" + (i + 1) + ".png");
            if (!imageFile.exists()) {
                generateImage(HOTEL_NAMES[i], COLORS[i], imageFile);
                System.out.println("Generated image: " + imageFile.getName());
            }
        }
        System.out.println("Image generation complete!");
    }

    private void generateImage(String hotelName, int[] rgb, File outputFile) throws Exception {
        BufferedImage image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Fill background with color
        g2d.setColor(new Color(rgb[0], rgb[1], rgb[2]));
        g2d.fillRect(0, 0, 400, 300);

        // Add hotel name text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (400 - fm.stringWidth(hotelName)) / 2;
        int y = ((300 - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(hotelName, x, y);

        g2d.dispose();

        ImageIO.write(image, "png", outputFile);
    }
}
