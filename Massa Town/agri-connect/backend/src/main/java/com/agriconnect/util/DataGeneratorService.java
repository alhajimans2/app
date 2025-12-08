package com.agriconnect.util;

import com.agriconnect.entity.*;
import com.agriconnect.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Data Generator Service for creating test data
 * Run with profile: spring.profiles.active=dev,generate-data
 */
@Slf4j
@Component
@Profile("generate-data")
@RequiredArgsConstructor
public class DataGeneratorService implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final SMSLogRepository smsLogRepository;
    private final PasswordEncoder passwordEncoder;

    private final Random random = new Random();
    private static final String[] FIRST_NAMES = {"Mohamed", "Fatmata", "Ibrahim", "Aminata", "Sorie", "Mariama", "Alhaji", "Hawa", "Isatu", "Lamin", "Kadiatu", "Ousman", "Fatu", "Saidu", "Adama", "Bakary", "Mariatu", "Sulaiman", "Yusuf", "John", "Mary", "David", "Sarah", "Michael", "Emma"};
    private static final String[] LAST_NAMES = {"Kamara", "Sesay", "Koroma", "Turay", "Bangura", "Conteh", "Mansaray", "Jalloh", "Fofanah", "Sankoh", "Kargbo", "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez"};
    private static final String[] LOCATIONS = {"Freetown", "Bo", "Kenema", "Makeni", "Koidu", "Port Loko"};
    private static final String[] PRODUCT_NAMES = {"Rice", "Tomatoes", "Onions", "Peppers", "Okra", "Eggplant", "Cabbage", "Lettuce", "Carrots", "Potatoes", "Sweet Potatoes", "Cassava", "Yams", "Plantains", "Bananas", "Mangoes", "Oranges", "Pineapples", "Papayas", "Avocados", "Eggs", "Chicken", "Goat Meat", "Beef", "Fish"};
    private static final String[] CATEGORIES = {"Grains", "Vegetables", "Fruits", "Root Crops", "Poultry", "Livestock", "Dairy & Eggs", "Pantry"};
    private static final String[] UNITS = {"kg", "bag", "dozen", "piece", "liter", "bunch"};
    private static final Order.OrderStatus[] ORDER_STATUSES = {Order.OrderStatus.PENDING, Order.OrderStatus.CONFIRMED, Order.OrderStatus.SHIPPED, Order.OrderStatus.DELIVERED, Order.OrderStatus.CANCELLED};

    @Override
    public void run(String... args) {
        log.info("Starting data generation...");
        
        if (userRepository.count() > 10) {
            log.warn("Database already contains data. Skipping generation.");
            return;
        }

        // Create default test credentials first
        generateDefaultCredentials();

        List<User> farmers = generateFarmers(50);
        List<User> buyers = generateBuyers(30);
        generateAdmins(5);
        
        List<Product> products = generateProducts(200, farmers);
        List<Order> orders = generateOrders(150, buyers, products);
        generateSMSLogs(100, orders);

        log.info("Data generation complete!");
        log.info("Generated: {} farmers, {} buyers, {} products, {} orders, {} SMS logs",
                farmers.size(), buyers.size(), products.size(), orders.size(), 100);
    }

    private void generateDefaultCredentials() {
        // Default Farmer Test Account
        User farmerTest = User.builder()
                .phoneNumber("+23212345671")
                .email("farmer@agriconnect.com")
                .firstName("Test")
                .lastName("Farmer")
                .password(passwordEncoder.encode("FarmerTest123"))
                .userType(UserType.FARMER)
                .location("Freetown")
                .bio("Test farmer account for development and testing")
                .active(true)
                .verified(true)
                .build();
        userRepository.save(farmerTest);
        log.info("Created default FARMER account: +23212345671 / farmer@agriconnect.com");

        // Default Buyer Test Account
        User buyerTest = User.builder()
                .phoneNumber("+23212345672")
                .email("buyer@agriconnect.com")
                .firstName("Test")
                .lastName("Buyer")
                .password(passwordEncoder.encode("BuyerTest123"))
                .userType(UserType.BUYER)
                .location("Freetown")
                .bio("Test buyer account for development and testing")
                .active(true)
                .verified(true)
                .build();
        userRepository.save(buyerTest);
        log.info("Created default BUYER account: +23212345672 / buyer@agriconnect.com");

        // Default Admin Test Account
        User adminTest = User.builder()
                .phoneNumber("+23212345670")
                .email("admin@agriconnect.com")
                .firstName("Test")
                .lastName("Admin")
                .password(passwordEncoder.encode("AdminTest123"))
                .userType(UserType.ADMIN)
                .location("Freetown")
                .bio("Test admin account for development and testing")
                .active(true)
                .verified(true)
                .build();
        userRepository.save(adminTest);
        log.info("Created default ADMIN account: +23212345670 / admin@agriconnect.com");
    }

    private List<User> generateFarmers(int count) {
        List<User> farmers = new ArrayList<>();
        String password = passwordEncoder.encode("password");

        for (int i = 0; i < count; i++) {
            User farmer = User.builder()
                    .phoneNumber("+23276" + String.format("%06d", 123456 + i))
                    .email("farmer" + (i + 1) + "@agriconnect.sl")
                    .firstName(FIRST_NAMES[random.nextInt(FIRST_NAMES.length)])
                    .lastName(LAST_NAMES[random.nextInt(LAST_NAMES.length)])
                    .password(password)
                    .userType(UserType.FARMER)
                    .location(LOCATIONS[random.nextInt(LOCATIONS.length)])
                    .bio("Experienced farmer specializing in various crops")
                    .active(true)
                    .verified(true)
                    .createdAt(LocalDateTime.now().minusDays(random.nextInt(60)))
                    .updatedAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .build();

            farmers.add(userRepository.save(farmer));
        }

        log.info("Generated {} farmers", count);
        return farmers;
    }

    private List<User> generateBuyers(int count) {
        List<User> buyers = new ArrayList<>();
        String password = passwordEncoder.encode("password");

        for (int i = 0; i < count; i++) {
            User buyer = User.builder()
                    .phoneNumber("+23277" + String.format("%06d", 200000 + i))
                    .email("buyer" + (i + 1) + "@agriconnect.sl")
                    .firstName(FIRST_NAMES[random.nextInt(FIRST_NAMES.length)])
                    .lastName(LAST_NAMES[random.nextInt(LAST_NAMES.length)])
                    .password(password)
                    .userType(UserType.BUYER)
                    .location(LOCATIONS[random.nextInt(LOCATIONS.length)])
                    .bio("Regular buyer of fresh produce")
                    .active(true)
                    .verified(true)
                    .createdAt(LocalDateTime.now().minusDays(i * 2))
                    .updatedAt(LocalDateTime.now().minusDays(i * 2))
                    .build();

            buyers.add(userRepository.save(buyer));
        }

        log.info("Generated {} buyers", count);
        return buyers;
    }

    private void generateAdmins(int count) {
        String password = passwordEncoder.encode("password");

        for (int i = 0; i < count; i++) {
            User admin = User.builder()
                    .phoneNumber("+232789" + String.format("%05d", 1 + i))
                    .email("admin" + (i + 1) + "@agriconnect.sl")
                    .firstName("Admin")
                    .lastName("User" + (i + 1))
                    .password(password)
                    .userType(UserType.ADMIN)
                    .location("Freetown")
                    .bio("System Administrator")
                    .active(true)
                    .verified(true)
                    .createdAt(LocalDateTime.now().minusDays(100 - i * 5))
                    .updatedAt(LocalDateTime.now().minusDays(100 - i * 5))
                    .build();

            userRepository.save(admin);
        }

        log.info("Generated {} admins", count);
    }

    private List<Product> generateProducts(int count, List<User> farmers) {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String productName = PRODUCT_NAMES[random.nextInt(PRODUCT_NAMES.length)];
            String prefix = random.nextBoolean() ? "Fresh " : (random.nextBoolean() ? "Organic " : "Premium ");
            
            Product product = Product.builder()
                    .name(prefix + productName)
                    .description("High quality " + productName.toLowerCase() + " from local farms")
                    .category(CATEGORIES[random.nextInt(CATEGORIES.length)])
                    .price(BigDecimal.valueOf(500 + random.nextDouble() * 50000).setScale(2, RoundingMode.HALF_UP))
                    .unit(UNITS[random.nextInt(UNITS.length)])
                    .quantity(10 + random.nextInt(500))
                    .minimumOrder(1 + random.nextInt(5))
                    .farmer(farmers.get(random.nextInt(farmers.size())))
                    .available(random.nextDouble() > 0.2)
                    .harvestDate(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .createdAt(LocalDateTime.now().minusDays(random.nextInt(60)))
                    .updatedAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .rating(3 + random.nextInt(2))
                    .totalReviews(5 + random.nextInt(50))
                    .build();

            products.add(productRepository.save(product));
        }

        log.info("Generated {} products", count);
        return products;
    }

    private List<Order> generateOrders(int count, List<User> buyers, List<Product> products) {
        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            Product product = products.get(random.nextInt(products.size()));
            int quantity = 1 + random.nextInt(20);
            BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));

            Order.OrderStatus orderStatus = ORDER_STATUSES[random.nextInt(ORDER_STATUSES.length)];
            Order order = Order.builder()
                    .orderNumber("ORD-" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + String.format("%06d", i + 1))
                    .buyer(buyers.get(random.nextInt(buyers.size())))
                    .product(product)
                    .quantity(quantity)
                    .totalAmount(totalAmount)
                    .status(orderStatus)
                    .deliveryAddress((random.nextInt(999) + 1) + " " + LOCATIONS[random.nextInt(LOCATIONS.length)])
                    .notes(random.nextBoolean() ? "Please deliver in the morning" : null)
                    .createdAt(LocalDateTime.now().minusDays(random.nextInt(90)))
                    .updatedAt(LocalDateTime.now().minusDays(random.nextInt(30)))
                    .deliveredAt(orderStatus == Order.OrderStatus.DELIVERED ? 
                            LocalDateTime.now().minusDays(random.nextInt(10)) : null)
                    .build();

            orders.add(orderRepository.save(order));
        }

        log.info("Generated {} orders", count);
        return orders;
    }

    private void generateSMSLogs(int count, List<Order> orders) {
        String[] messageTypes = {"ORDER_CONFIRMATION", "ORDER_UPDATE", "ORDER_DELIVERED", "PAYMENT_REMINDER"};
        SMSLog.SMSStatus[] statuses = {SMSLog.SMSStatus.SENT, SMSLog.SMSStatus.DELIVERED, SMSLog.SMSStatus.PENDING};

        for (int i = 0; i < count; i++) {
            Order order = orders.get(random.nextInt(orders.size()));
            String messageType = messageTypes[random.nextInt(messageTypes.length)];
            
            String messageBody = switch (messageType) {
                case "ORDER_CONFIRMATION" -> "Order Confirmed! Order #" + order.getOrderNumber() + " has been confirmed. Thank you!";
                case "ORDER_UPDATE" -> "Order Update: Your order #" + order.getOrderNumber() + " status has been updated.";
                case "ORDER_DELIVERED" -> "Your order #" + order.getOrderNumber() + " has been delivered successfully!";
                default -> "Payment Reminder: Order #" + order.getOrderNumber() + " payment is pending. Please complete payment.";
            };

            SMSLog smsLog = SMSLog.builder()
                    .recipientNumber(order.getBuyer().getPhoneNumber())
                    .messageBody(messageBody)
                    .messageType(messageType)
                    .status(statuses[random.nextInt(statuses.length)])
                    .errorMessage(random.nextDouble() > 0.9 ? "Delivery failed" : null)
                    .twilioMessageSid("SM" + String.format("%032d", i + 1))
                    .order(order)
                    .sentAt(LocalDateTime.now().minusDays(random.nextInt(60)))
                    .createdAt(LocalDateTime.now().minusDays(random.nextInt(60)))
                    .build();

            smsLogRepository.save(smsLog);
        }

        log.info("Generated {} SMS logs", count);
    }
}

