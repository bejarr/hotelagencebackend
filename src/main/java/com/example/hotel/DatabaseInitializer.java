package com.example.hotel;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.example.hotel.repository.*;
import com.example.hotel.entity.*;
import java.time.LocalDate;
import java.util.List;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final AdminRepository adminRepo;
    private final ClientRepository clientRepo;
    private final AgenceRepository agenceRepo;
    private final HotelRepository hotelRepo;
    private final PromotionRepository promoRepo;
    private final ReservationRepository resRepo;
    private final AvisRepository avisRepo;

    public DatabaseInitializer(AdminRepository adminRepo, ClientRepository clientRepo,
                              AgenceRepository agenceRepo, HotelRepository hotelRepo,
                              PromotionRepository promoRepo, ReservationRepository resRepo,
                              AvisRepository avisRepo) {
        this.adminRepo = adminRepo;
        this.clientRepo = clientRepo;
        this.agenceRepo = agenceRepo;
        this.hotelRepo = hotelRepo;
        this.promoRepo = promoRepo;
        this.resRepo = resRepo;
        this.avisRepo = avisRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        if (adminRepo.count() > 0) return; // Data already loaded

        // Create Admins/Agents
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setRole(Role.ADMIN);
        adminRepo.save(admin);

        for (int i = 1; i <= 7; i++) {
            Admin agent = new Admin();
            agent.setUsername("agent" + i);
            agent.setPassword("agent123");
            agent.setRole(Role.AGENT);
            adminRepo.save(agent);
        }

        // Create Clients
        String[] names = {"Alice Martin", "Bruno Lefevre", "Camille Dubois", "David Moreau", "Emma Laurent",
                "Florian Petit", "Georgia Roussel", "Hugo Garnier", "Ines Faure", "Julien Perrot",
                "Karine Dupuy", "Louis Noel", "Marine Simon", "Nicolas Roux", "Oceane Vidal"};
        String[] emails = {"alice.martin@example.com", "bruno.lefevre@example.com", "camille.dubois@example.com",
                "david.moreau@example.com", "emma.laurent@example.com", "florian.petit@example.com",
                "georgia.roussel@example.com", "hugo.garnier@example.com", "ines.faure@example.com",
                "julien.perrot@example.com", "karine.dupuy@example.com", "louis.noel@example.com",
                "marine.simon@example.com", "nicolas.roux@example.com", "oceane.vidal@example.com"};
        for (int i = 0; i < names.length; i++) {
            Client client = new Client();
            client.setFullName(names[i]);
            client.setEmail(emails[i]);
            client.setPhone("060" + String.format("%07d", i));
            client.setPassword("pass123");
            clientRepo.save(client);
        }

        // Create Agences
        String[] agenceNames = {"Paris Central Agency", "Nice Riviera Agency", "Lyon Business Agency",
                "Marseille Coast Agency", "Bordeaux Wine Agency"};
        String[] agenceAddresses = {"12 Rue de Rivoli, Paris", "5 Avenue des Fleurs, Nice",
                "21 Rue de la Republique, Lyon", "8 Quai de la Fraternite, Marseille",
                "14 Rue Sainte-Catherine, Bordeaux"};
        String[] agenceEmails = {"contact@parisagency.fr", "contact@niceagency.fr", "contact@lyonagency.fr",
                "contact@marseilleagency.fr", "contact@bordeauxagency.fr"};
        for (int i = 0; i < agenceNames.length; i++) {
            Agence agence = new Agence();
            agence.setName(agenceNames[i]);
            agence.setAddress(agenceAddresses[i]);
            agence.setEmail(agenceEmails[i]);
            agenceRepo.save(agence);
        }

        // Get agents for hotel assignment
        List<Admin> agents = adminRepo.findAll().stream()
                .filter(a -> a.getRole() == Role.AGENT).toList();

        // Create Hotels
        String[] hotelNames = {"Hotel Lumiere", "Le Jardin", "Eiffel Stay", "Seine View", "Montmartre Retreat",
                "Cote d'Azur Lodge", "Bayview Resort", "Menton Palace", "Marina Suites", "Provence Villa",
                "Lyon Grand Hotel", "Rhône Comfort", "Vieux Lyon Inn", "Lyon City Center", "Historic Lyon House",
                "Bordeaux Chateau", "Wine Country Hotel", "Garonne Riverside", "Sunset Bordeaux", "Bordeaux Suites",
                "Cannes Beach Hotel", "Saint-Tropez Escape", "Nice Panorama", "Paris Opera Hotel", "Lyon Business Suites",
                "Bordeaux Terrace", "Provence Hideaway", "Marseille Harbor Inn", "Calanques Retreat", "Old Port Residence"};
        String[] cities = {"Paris", "Paris", "Paris", "Paris", "Paris", "Nice", "Nice", "Nice", "Nice", "Nice",
                "Lyon", "Lyon", "Lyon", "Lyon", "Lyon", "Bordeaux", "Bordeaux", "Bordeaux", "Bordeaux", "Bordeaux",
                "Cannes", "Saint-Tropez", "Nice", "Paris", "Lyon", "Bordeaux", "Marseille", "Marseille", "Marseille", "Marseille"};
        Double[] prices = {220.0, 180.0, 240.0, 200.0, 160.0, 210.0, 190.0, 175.0, 205.0, 195.0,
                170.0, 165.0, 155.0, 185.0, 150.0, 190.0, 178.0, 185.0, 170.0, 165.0,
                245.0, 260.0, 215.0, 230.0, 180.0, 175.0, 165.0, 180.0, 175.0, 190.0};
        for (int i = 0; i < hotelNames.length; i++) {
            Hotel hotel = new Hotel();
            hotel.setName(hotelNames[i]);
            hotel.setCity(cities[i]);
            hotel.setAddress("Street " + (i + 1));
            hotel.setPricePerNight(prices[i]);
            hotel.setImageUrl("/uploads/hotels/hotel_" + (i + 1) + ".png");
            hotel.setAgent(agents.get(i % agents.size()));
            hotelRepo.save(hotel);
        }

        // Create Promotions
        List<Hotel> hotels = hotelRepo.findAll();
        for (int i = 0; i < 10 && i < hotels.size(); i++) {
            Promotion promo = new Promotion();
            promo.setCode("PROMO" + (i + 1));
            promo.setDiscountPercent((double) (5 + i * 2));
            promo.setStartDate(LocalDate.now().plusDays(i));
            promo.setEndDate(LocalDate.now().plusDays(30 + i));
            promo.setHotel(hotels.get(i));
            promoRepo.save(promo);
        }

        // Create Reservations
        List<Client> clients = clientRepo.findAll();
        for (int i = 0; i < 15 && i < hotels.size() && i < clients.size(); i++) {
            Reservation res = new Reservation();
            res.setCheckInDate(LocalDate.now().plusDays(i * 5));
            res.setCheckOutDate(LocalDate.now().plusDays(i * 5 + 5));
            res.setTotalPrice(hotels.get(i).getPricePerNight() * 5);
            res.setStatus(ReservationStatus.values()[i % 3]);
            res.setHotel(hotels.get(i));
            res.setClient(clients.get(i));
            resRepo.save(res);
        }

        // Create Avis
        for (int i = 0; i < 15 && i < hotels.size() && i < clients.size(); i++) {
            Avis avis = new Avis();
            avis.setRating((i % 5) + 1);
            avis.setComment("Review " + (i + 1));
            avis.setHotel(hotels.get(i));
            avis.setClient(clients.get(i));
            avisRepo.save(avis);
        }

        System.out.println("✓ Database seeded successfully!");
        System.out.println("✓ Admin credentials: admin / admin123");
    }
}
