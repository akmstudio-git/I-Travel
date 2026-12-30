package com.islandtrails.common.config;

import com.islandtrails.auth.entity.SystemConfig;
import com.islandtrails.auth.entity.User;
import com.islandtrails.auth.entity.UserRole;
import com.islandtrails.auth.entity.UserStatus;
import com.islandtrails.auth.repository.SystemConfigRepository;
import com.islandtrails.auth.repository.UserRepository;
import com.islandtrails.booking.entity.Booking;
import com.islandtrails.booking.entity.BookingStatus;
import com.islandtrails.booking.repository.BookingRepository;
import com.islandtrails.catalog.entity.Package;
import com.islandtrails.catalog.entity.PackageOrigin;
import com.islandtrails.catalog.entity.PackageStatus;
import com.islandtrails.catalog.entity.Review;
import com.islandtrails.catalog.repository.PackageRepository;
import com.islandtrails.catalog.repository.ReviewRepository;
import com.islandtrails.payment.entity.*;
import com.islandtrails.payment.repository.InvoiceRepository;
import com.islandtrails.payment.repository.PaymentRepository;
import com.islandtrails.payment.repository.RefundRepository;
import com.islandtrails.resource.entity.*;
import com.islandtrails.resource.repository.ResourceAssignmentRepository;
import com.islandtrails.resource.repository.ResourceRepository;
import com.islandtrails.support.entity.*;
import com.islandtrails.support.repository.TicketReplyRepository;
import com.islandtrails.support.repository.TicketRepository;
import com.islandtrails.support.service.TicketRoutingService;
import com.islandtrails.tripplanning.entity.*;
import com.islandtrails.tripplanning.repository.QuotationRepository;
import com.islandtrails.tripplanning.repository.TripRequestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final PackageRepository packageRepository;
    private final ReviewRepository reviewRepository;
    private final ResourceRepository resourceRepository;
    private final ResourceAssignmentRepository resourceAssignmentRepository;
    private final TripRequestRepository tripRequestRepository;
    private final QuotationRepository quotationRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final RefundRepository refundRepository;
    private final TicketRepository ticketRepository;
    private final TicketReplyRepository ticketReplyRepository;
    private final TicketRoutingService ticketRoutingService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           SystemConfigRepository systemConfigRepository,
                           PackageRepository packageRepository,
                           ReviewRepository reviewRepository,
                           ResourceRepository resourceRepository,
                           ResourceAssignmentRepository resourceAssignmentRepository,
                           TripRequestRepository tripRequestRepository,
                           QuotationRepository quotationRepository,
                           BookingRepository bookingRepository,
                           PaymentRepository paymentRepository,
                           InvoiceRepository invoiceRepository,
                           RefundRepository refundRepository,
                           TicketRepository ticketRepository,
                           TicketReplyRepository ticketReplyRepository,
                           TicketRoutingService ticketRoutingService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.systemConfigRepository = systemConfigRepository;
        this.packageRepository = packageRepository;
        this.reviewRepository = reviewRepository;
        this.resourceRepository = resourceRepository;
        this.resourceAssignmentRepository = resourceAssignmentRepository;
        this.tripRequestRepository = tripRequestRepository;
        this.quotationRepository = quotationRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.refundRepository = refundRepository;
        this.ticketRepository = ticketRepository;
        this.ticketReplyRepository = ticketReplyRepository;
        this.ticketRoutingService = ticketRoutingService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Seed data already initialized
        }

        String defaultPass = passwordEncoder.encode("Password123!");

        // 1. Seed Staff & Customer Users (All 6 roles)
        User admin = new User("admin@islandtrails.lk", "H.M.T.D Herath", defaultPass, UserRole.IT_SYSTEMS_OFFICER, UserStatus.ACTIVE);
        admin.setPhoneNumber("+94 77 100 6440");
        userRepository.save(admin);

        User tourOps = new User("tourops@islandtrails.lk", "K.J. Jaswinth", defaultPass, UserRole.TOUR_OPS_MANAGER, UserStatus.ACTIVE);
        tourOps.setPhoneNumber("+94 77 100 5690");
        userRepository.save(tourOps);

        User consultant = new User("consultant@islandtrails.lk", "M.K.P.P Ranawake", defaultPass, UserRole.TRAVEL_CONSULTANT, UserStatus.ACTIVE);
        consultant.setPhoneNumber("+94 77 100 5610");
        userRepository.save(consultant);

        User finance = new User("finance@islandtrails.lk", "H.M.M.P Herath", defaultPass, UserRole.FINANCE_OFFICER, UserStatus.ACTIVE);
        finance.setPhoneNumber("+94 77 100 5590");
        userRepository.save(finance);

        User support = new User("support@islandtrails.lk", "S.M.L.M.B Senanayake", defaultPass, UserRole.CUSTOMER_RELATIONS_OFFICER, UserStatus.ACTIVE);
        support.setPhoneNumber("+94 77 100 5850");
        userRepository.save(support);

        User customer1 = new User("customer@example.com", "M.H.M. Basith", defaultPass, UserRole.CUSTOMER, UserStatus.ACTIVE);
        customer1.setPhoneNumber("+94 77 100 5520");
        userRepository.save(customer1);

        User customer2 = new User("customer2@example.com", "David Miller", defaultPass, UserRole.CUSTOMER, UserStatus.ACTIVE);
        customer2.setPhoneNumber("+44 7911 123456");
        userRepository.save(customer2);

        // 2. Global System Config
        systemConfigRepository.save(new SystemConfig("PROFIT_MARGIN_PERCENTAGE", "15.00", "Default company profit margin percentage for quotations", admin.getId()));
        systemConfigRepository.save(new SystemConfig("LOCKOUT_ATTEMPTS", "5", "Failed login attempts before account lock", admin.getId()));

        // 3. Resources (Vehicles, Guides, Hotel Rooms, Activities)
        Resource v1 = new Resource(ResourceType.VEHICLE, "Toyota KDH Luxury Van (WP-CAB-4521)", new BigDecimal("18000.00"), ResourceStatus.ACTIVE);
        v1.setPlateNumber("WP-CAB-4521");
        v1.setSeatCapacity(9);
        v1.setVehicleModel("Toyota HiAce KDH 2022");
        resourceRepository.save(v1);

        Resource v2 = new Resource(ResourceType.VEHICLE, "AC Coaster Mini-Bus (WP-NA-1892)", new BigDecimal("32000.00"), ResourceStatus.ACTIVE);
        v2.setPlateNumber("WP-NA-1892");
        v2.setSeatCapacity(28);
        v2.setVehicleModel("Toyota Coaster");
        resourceRepository.save(v2);

        Resource g1 = new Resource(ResourceType.GUIDE, "Saman Kumara - Senior Cultural Guide", new BigDecimal("12000.00"), ResourceStatus.ACTIVE);
        g1.setLanguages("English, German, Sinhala");
        g1.setCertification("SLTDA National Tour Guide #NTG-481");
        g1.setContactNumber("+94 71 445 6789");
        resourceRepository.save(g1);

        Resource g2 = new Resource(ResourceType.GUIDE, "Nihal Fernando - Wildlife Naturalist", new BigDecimal("15000.00"), ResourceStatus.ACTIVE);
        g2.setLanguages("English, French, Sinhala");
        g2.setCertification("Department of Wildlife Certified Naturalist #DWLC-102");
        g2.setContactNumber("+94 77 889 1234");
        resourceRepository.save(g2);

        Resource h1 = new Resource(ResourceType.HOTEL_ROOM, "Heritance Kandalama - Deluxe Forest Room #204", new BigDecimal("45000.00"), ResourceStatus.ACTIVE);
        h1.setHotelName("Heritance Kandalama");
        h1.setRoomNumber("204");
        h1.setBedCapacity(2);
        resourceRepository.save(h1);

        Resource h2 = new Resource(ResourceType.HOTEL_ROOM, "Grand Hotel Nuwara Eliya - Heritage Suite #108", new BigDecimal("55000.00"), ResourceStatus.ACTIVE);
        h2.setHotelName("Grand Hotel");
        h2.setRoomNumber("108");
        h2.setBedCapacity(2);
        resourceRepository.save(h2);

        Resource a1 = new Resource(ResourceType.ACTIVITY, "Sigiriya Fortress Guided Climbing Tour", new BigDecimal("8000.00"), ResourceStatus.ACTIVE);
        resourceRepository.save(a1);

        Resource a2 = new Resource(ResourceType.ACTIVITY, "Yala 4x4 Private Jeep Safari with Tracker", new BigDecimal("22000.00"), ResourceStatus.ACTIVE);
        resourceRepository.save(a2);

        // 4. Tour Packages (Catalog)
        Package pkg1 = new Package("Sigiriya & Ancient Kingdom Heritage", "Sigiriya, Dambulla, Polonnaruwa",
                "Explore the UNESCO World Heritage Sigiriya Rock Fortress, Dambulla Cave Temples, and the ancient ruins of Polonnaruwa with luxury transfers and 5-star lodging.",
                new BigDecimal("75000.00"), 4, PackageStatus.PUBLISHED, PackageOrigin.BROWSABLE, tourOps.getId());
        packageRepository.save(pkg1);

        Package pkg2 = new Package("Ella Misty Hills & Tea Country Trail", "Ella, Nuwara Eliya, Horton Plains",
                "Immerse yourself in lush Ceylon tea plantations, the iconic Nine Arch Bridge, Little Adam's Peak, and scenic train rides across misty mountain ranges.",
                new BigDecimal("95000.00"), 5, PackageStatus.PUBLISHED, PackageOrigin.BROWSABLE, tourOps.getId());
        packageRepository.save(pkg2);

        Package pkg3 = new Package("Yala Wildlife & Leopard Safari", "Yala, Udawalawe National Park",
                "Experience the thrill of thrilling game drives tracking elusive Sri Lankan leopards, majestic Asian elephants, sloth bears, and exotic birds.",
                new BigDecimal("65000.00"), 3, PackageStatus.PUBLISHED, PackageOrigin.BROWSABLE, tourOps.getId());
        packageRepository.save(pkg3);

        Package pkg4 = new Package("Southern Coast Beach & Galle Fort Escape", "Mirissa, Unawatuna, Galle Fort",
                "Relax on pristine golden beaches, watch blue whales in Mirissa, and wander through the cobblestone streets of the historic Dutch Galle Fort.",
                new BigDecimal("80000.00"), 4, PackageStatus.PUBLISHED, PackageOrigin.BROWSABLE, tourOps.getId());
        packageRepository.save(pkg4);

        // Resource Assignments for Package 1
        resourceAssignmentRepository.save(new ResourceAssignment(pkg1.getId(), v1.getId(), LocalDate.now().plusDays(20), LocalDate.now().plusDays(24), ResourceAssignmentStatus.AVAILABLE));
        resourceAssignmentRepository.save(new ResourceAssignment(pkg1.getId(), g1.getId(), LocalDate.now().plusDays(20), LocalDate.now().plusDays(24), ResourceAssignmentStatus.AVAILABLE));

        // 5. Sample Bookings & Payments & Invoices
        Booking b1 = new Booking(customer1.getId(), customer1.getName(), pkg1.getId(), pkg1.getName(),
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(14), new BigDecimal("150000.00"), 2, "Vegetarian meals preferred");
        b1.setStatus(BookingStatus.CONFIRMED);
        b1.setConfirmedAt(LocalDateTime.now().minusDays(1));
        bookingRepository.save(b1);

        Payment pay1 = new Payment(b1.getId(), customer1.getId(), new BigDecimal("150000.00"), PaymentMethod.CREDIT_CARD, "TXN-DEMO-001");
        pay1.setStatus(PaymentStatus.VERIFIED);
        pay1.setProcessedAt(LocalDateTime.now().minusDays(1));
        paymentRepository.save(pay1);

        Invoice inv1 = new Invoice(b1.getId(), "INV-2026-0001", LocalDate.now().minusDays(1), new BigDecimal("150000.00"), InvoiceStatus.PAID, customer1.getName(), customer1.getEmail(), pkg1.getName());
        invoiceRepository.save(inv1);

        // Sample Review
        Review r1 = new Review(b1.getId(), customer1.getId(), customer1.getName(), pkg1.getId(), 5, "Unforgettable experience! The Sigiriya climb and hotel accommodations were world-class.");
        reviewRepository.save(r1);

        // Sample Trip Request & Quotation
        TripRequest req1 = new TripRequest(customer2.getId(), customer2.getName(), new BigDecimal("250000.00"),
                LocalDate.now().plusDays(30), LocalDate.now().plusDays(37), "wildlife,adventure,hiking", "Require English-speaking naturalist guide and luxury stays", 2);
        req1.setStatus(TripRequestStatus.QUOTED);
        tripRequestRepository.save(req1);

        Quotation q1 = new Quotation(req1.getId(), consultant.getId(), consultant.getName(), 1, new BigDecimal("15.00"));
        q1.setBaseSubtotal(new BigDecimal("180000.00"));
        q1.setTotalCost(new BigDecimal("207000.00"));
        q1.setStatus(QuotationStatus.SENT);
        q1.setItineraryNotes("Day 1-3: Yala Luxury Camp Safari. Day 4-7: Ella Hiking & Tea Estates.");
        q1.addLine(new QuotationLine(v1.getId(), v1.getName(), v1.getResourceType().name(), 7, v1.getUnitCost(), 1, "Private vehicle throughout 7 days"));
        q1.addLine(new QuotationLine(g2.getId(), g2.getName(), g2.getResourceType().name(), 4, g2.getUnitCost(), 2, "Dedicated wildlife naturalist in Yala"));
        quotationRepository.save(q1);

        // 6. Sample Support Tickets
        Ticket t1 = new Ticket(customer1.getId(), customer1.getName(), customer1.getEmail(), "Inquiry regarding hotel pickup in Colombo", "Could you confirm whether the driver can pick us up directly from Bandaranaike International Airport?", TicketCategory.GENERAL, InquiryType.QUESTION);
        ticketRoutingService.routeTicket(t1);
        t1.setStatus(TicketStatus.IN_PROGRESS);
        t1.setAssignedTo(support.getId());
        t1.setAssignedToName(support.getName());
        ticketRepository.save(t1);

        TicketReply rep1 = new TicketReply(t1.getId(), customer1.getId(), customer1.getName(), "Hello, please confirm if airport pickup is included.", false);
        ticketReplyRepository.save(rep1);

        TicketReply rep2 = new TicketReply(t1.getId(), support.getId(), support.getName() + " (CUSTOMER_RELATIONS_OFFICER)", "Hello Basith, yes! Your chauffeur guide will be waiting at the arrivals terminal with a personalized Island Trails paging board.", true);
        ticketReplyRepository.save(rep2);

        Ticket t2 = new Ticket(customer2.getId(), customer2.getName(), customer2.getEmail(), "Payment receipt query", "I would like to verify the tax breakdown on my invoice.", TicketCategory.PAYMENT, InquiryType.QUESTION);
        ticketRoutingService.routeTicket(t2);
        ticketRepository.save(t2);
    }
}
