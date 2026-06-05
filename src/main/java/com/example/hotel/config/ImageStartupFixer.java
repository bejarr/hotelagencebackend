package com.example.hotel.config;

import com.example.hotel.entity.Hotel;
import com.example.hotel.repository.HotelRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
public class ImageStartupFixer {

    private final HotelRepository hotelRepository;

    public ImageStartupFixer(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ensureHotelImages() {
        File uploadDir = new File(System.getProperty("user.dir"), "uploads/hotels");
        uploadDir.mkdirs();

        List<Hotel> hotels = hotelRepository.findAll();
        for (Hotel hotel : hotels) {
            String imageUrl = hotel.getImageUrl();
            String filename = null;

            if (imageUrl != null && imageUrl.startsWith("/uploads/hotels/")) {
                filename = imageUrl.substring("/uploads/hotels/".length());
                File imageFile = new File(uploadDir, filename);
                if (!imageFile.exists()) {
                    filename = null;
                }
            }

            if (filename == null || filename.isBlank()) {
                filename = "hotel_" + hotel.getId() + ".png";
            }

            File imageFile = new File(uploadDir, filename);
            if (!imageFile.exists()) {
                try {
                    generateImage(hotel.getName(), imageFile);
                    System.out.println("Created hotel image: " + imageFile.getName());
                } catch (IOException e) {
                    System.err.println("Failed to create image for hotel " + hotel.getId() + ": " + e.getMessage());
                }
            }

            String expectedUrl = "/uploads/hotels/" + filename;
            if (!expectedUrl.equals(hotel.getImageUrl())) {
                hotel.setImageUrl(expectedUrl);
                hotelRepository.save(hotel);
            }
        }
    }

    private void generateImage(String hotelName, File outputFile) throws IOException {
        int width = 400;
        int height = 300;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        FontMetrics fm = g2d.getFontMetrics();
        String text = hotelName != null ? hotelName : "Hotel";
        int x = Math.max((width - fm.stringWidth(text)) / 2, 10);
        int y = ((height - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(text, x, y);

        g2d.dispose();
        ImageIO.write(image, "png", outputFile);
    }
}
