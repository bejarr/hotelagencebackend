package com.example.hotel.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.example.hotel.entity.*;
import com.example.hotel.repository.*;

@Component
public class DataLoader implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final ClientRepository clientRepository;
    private final AgenceRepository agenceRepository;
    private final HotelRepository hotelRepository;
    private final PromotionRepository promotionRepository;
    private final ReservationRepository reservationRepository;
    private final AvisRepository avisRepository;

    public DataLoader(AdminRepository adminRepository, ClientRepository clientRepository,
            AgenceRepository agenceRepository, HotelRepository hotelRepository,
            PromotionRepository promotionRepository, ReservationRepository reservationRepository,
            AvisRepository avisRepository) {
        this.adminRepository = adminRepository;
        this.clientRepository = clientRepository;
        this.agenceRepository = agenceRepository;
        this.hotelRepository = hotelRepository;
        this.promotionRepository = promotionRepository;
        this.reservationRepository = reservationRepository;
        this.avisRepository = avisRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (adminRepository.count() > 0) {
            return;
        }

        // Create admins and agents
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setRole(Role.ADMIN);
        adminRepository.save(admin);

        for (int i = 1; i <= 7; i++) {
            Admin agent = new Admin();
            agent.setUsername("agent" + i);
            agent.setPassword("agent123");
            agent.setRole(Role.AGENT);
            adminRepository.save(agent);
        }

        // Create clients
        String[] names = { "Alice Martin", "Bruno Lefevre", "Camille Dubois", "David Moreau", "Emma Laurent",
                "Florian Petit", "Georgia Roussel", "Hugo Garnier", "Ines Faure", "Julien Perrot",
                "Karine Dupuy", "Louis Noel", "Marine Simon", "Nicolas Roux", "Oceane Vidal" };
        String[] emails = { "alice.martin@example.com", "bruno.lefevre@example.com", "camille.dubois@example.com",
                "david.moreau@example.com", "emma.laurent@example.com", "florian.petit@example.com",
                "georgia.roussel@example.com", "hugo.garnier@example.com", "ines.faure@example.com",
                "julien.perrot@example.com", "karine.dupuy@example.com", "louis.noel@example.com",
                "marine.simon@example.com", "nicolas.roux@example.com", "oceane.vidal@example.com" };
        String[] phones = { "0600112233", "0600223344", "0600334455", "0600445566", "0600556677",
                "0600667788", "0600778899", "0600889900", "0600990011", "0601011122",
                "0601112131", "0601213141", "0601314151", "0601415161", "0601516171" };

        for (int i = 0; i < names.length; i++) {
            Client client = new Client();
            client.setFullName(names[i]);
            client.setEmail(emails[i]);
            client.setPhone(phones[i]);
            client.setPassword("pass123");
            clientRepository.save(client);
        }

        // Create agences
        String[] agenceNames = { "Paris Central Agency", "Nice Riviera Agency", "Lyon Business Agency",
                "Marseille Coast Agency", "Bordeaux Wine Agency" };
        String[] agenceAddresses = { "12 Rue de Rivoli, Paris", "5 Avenue des Fleurs, Nice",
                "21 Rue de la Republique, Lyon", "8 Quai de la Fraternite, Marseille",
                "14 Rue Sainte-Catherine, Bordeaux" };
        String[] agenceEmails = { "contact@parisagency.fr", "contact@niceagency.fr", "contact@lyonagency.fr",
                "contact@marseilleagency.fr", "contact@bordeauxagency.fr" };

        for (int i = 0; i < agenceNames.length; i++) {
            Agence agence = new Agence();
            agence.setName(agenceNames[i]);
            agence.setAddress(agenceAddresses[i]);
            agence.setEmail(agenceEmails[i]);
            agenceRepository.save(agence);
        }

        // Create hotels
        String[] hotelNames = { "Hotel Lumiere", "Le Jardin", "Eiffel Stay", "Seine View", "Montmartre Retreat",
                "Cote d'Azur Lodge", "Bayview Resort", "Menton Palace", "Marina Suites", "Provence Villa",
                "Lyon Grand Hotel", "Rhône Comfort", "Vieux Lyon Inn", "Lyon City Center", "Historic Lyon House",
                "Bordeaux Chateau", "Wine Country Hotel", "Garonne Riverside", "Sunset Bordeaux", "Bordeaux Suites",
                "Cannes Beach Hotel", "Saint-Tropez Escape", "Nice Panorama", "Paris Opera Hotel", "Lyon Business Suites",
                "Bordeaux Terrace", "Provence Hideaway", "Marseille Harbor Inn", "Calanques Retreat", "Old Port Residence" };
        String[] hotelCities = { "Paris", "Paris", "Paris", "Paris", "Paris",
                "Nice", "Nice", "Nice", "Nice", "Nice",
                "Lyon", "Lyon", "Lyon", "Lyon", "Lyon",
                "Bordeaux", "Bordeaux", "Bordeaux", "Bordeaux", "Bordeaux",
                "Cannes", "Saint-Tropez", "Nice", "Paris", "Lyon",
                "Bordeaux", "Marseille", "Marseille", "Marseille", "Marseille" };
        Double[] prices = { 220.0, 180.0, 240.0, 200.0, 160.0,
                210.0, 190.0, 175.0, 205.0, 195.0,
                170.0, 165.0, 155.0, 185.0, 150.0,
                190.0, 178.0, 185.0, 170.0, 165.0,
                245.0, 260.0, 215.0, 230.0, 180.0,
                175.0, 165.0, 180.0, 175.0, 190.0 };

        var agents = adminRepository.findAll().stream().filter(a -> a.getRole() == Role.AGENT).toList();
        for (int i = 0; i < hotelNames.length; i++) {
            Hotel hotel = new Hotel();
            hotel.setName(hotelNames[i]);
            hotel.setCity(hotelCities[i]);
            hotel.setAddress(hotelCities[i] + " Address");
            hotel.setPricePerNight(prices[i]);
            hotel.setImageUrl("/uploads/hotels/hotel_" + (i + 1) + ".png");
            hotel.setAgent(agents.get(i % agents.size()));
            hotelRepository.save(hotel);
        }

        // Create promotions
        var hotels = hotelRepository.findAll();
        String[] promoCodes = { "SPRING10", "SUMMER15", "BORDEAUX20", "LYON10", "PARIS5",
                "NICE8", "MARSEILLE12", "CANNES18", "TROPEZ22", "BORDEAUX5" };
        Double[] discounts = { 10.0, 15.0, 20.0, 10.0, 5.0, 8.0, 12.0, 18.0, 22.0, 5.0 };

        for (int i = 0; i < promoCodes.length && i < hotels.size(); i++) {
            Promotion promo = new Promotion();
            promo.setCode(promoCodes[i]);
            promo.setDiscountPercent(discounts[i]);
            promo.setStartDate(LocalDate.of(2026, 5, 1 + i));
            promo.setEndDate(LocalDate.of(2026, 8, 30 - i));
            promo.setHotel(hotels.get(i));
            promotionRepository.save(promo);
        }

        // Create reservations
        var clients = clientRepository.findAll();
        ReservationStatus[] statuses = { ReservationStatus.VALIDATED, ReservationStatus.PENDING, ReservationStatus.VALIDATED,
                ReservationStatus.PENDING, ReservationStatus.REJECTED, ReservationStatus.VALIDATED, ReservationStatus.PENDING,
                ReservationStatus.VALIDATED, ReservationStatus.VALIDATED, ReservationStatus.REJECTED,
                ReservationStatus.PENDING, ReservationStatus.VALIDATED, ReservationStatus.PENDING,
                ReservationStatus.VALIDATED, ReservationStatus.PENDING };

        for (int i = 0; i < 15 && i < clients.size() && i < hotels.size(); i++) {
            Reservation res = new Reservation();
            res.setCheckInDate(LocalDate.of(2026, 5 + (i / 3), 10 + (i % 10)));
            res.setCheckOutDate(res.getCheckInDate().plusDays(5));
            res.setTotalPrice(hotels.get(i).getPricePerNight() * 5);
            res.setStatus(statuses[i]);
            res.setHotel(hotels.get(i));
            res.setClient(clients.get(i));
            reservationRepository.save(res);
        }

        // Create avis
        for (int i = 0; i < 15 && i < clients.size() && i < hotels.size(); i++) {
            Avis avis = new Avis();
            avis.setRating((i % 3) + 3);
            avis.setComment("Great experience at " + hotels.get(i).getName());
            avis.setHotel(hotels.get(i));
            avis.setClient(clients.get(i));
            avisRepository.save(avis);
        }

        System.out.println("Database seeded successfully!");
    }
}
