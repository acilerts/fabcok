package com.owp.fabcok.config;

import com.owp.fabcok.model.*;
import com.owp.fabcok.model.enums.Role;
import com.owp.fabcok.model.enums.Status;
import com.owp.fabcok.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final FactoryRepository factoryRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final LoyaltyCardRepository loyaltyCardRepository;
    private final LoyaltyCardRequestRepository loyaltyCardRequestRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final AddonRepository addonRepository;
    private final PackagingRepository packagingRepository;
    private final BoxShapeRepository boxShapeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        initLocations();
        initFactories();
        initCategories();
        initUsers();
        initProducts();
        initAddons();
        initPackagings();
        initBoxShapes();
        initLoyaltyCards();
        initOrders();
    }

    private void initLocations() {
        Location l1 = new Location();
        l1.setCity("Beograd");
        l1.setCountry("Srbija");
        l1.setContinent("Evropa");

        Location l2 = new Location();
        l2.setCity("Brisel");
        l2.setCountry("Belgija");
        l2.setContinent("Evropa");

        Location l3 = new Location();
        l3.setCity("Cirih");
        l3.setCountry("Švajcarska");
        l3.setContinent("Evropa");

        Location l4 = new Location();
        l4.setCity("Tokio");
        l4.setCountry("Japan");
        l4.setContinent("Azija");

        locationRepository.saveAll(List.of(l1, l2, l3, l4));
    }

    private void initFactories() {
        List<Location> locations = locationRepository.findAll();

        Factory f1 = new Factory();
        f1.setName("Čoko Srbija");
        f1.setPib("111222333");
        f1.setLocation(locations.get(0));

        Factory f2 = new Factory();
        f2.setName("Belgian Finest");
        f2.setPib("444555666");
        f2.setLocation(locations.get(1));

        Factory f3 = new Factory();
        f3.setName("Swiss Premium");
        f3.setPib("777888999");
        f3.setLocation(locations.get(2));

        Factory f4 = new Factory();
        f4.setName("Tokyo Sweets");
        f4.setPib("101010101");
        f4.setLocation(locations.get(3));

        factoryRepository.saveAll(List.of(f1, f2, f3, f4));
    }

    private void initCategories() {
        Category c1 = new Category();
        c1.setName("Tamna čokolada");
        c1.setDescription("Čokolade sa visokim procentom kakaa, intenzivnog ukusa");

        Category c2 = new Category();
        c2.setName("Mlečna čokolada");
        c2.setDescription("Kremaste čokolade sa mlekom, blagog ukusa");

        Category c3 = new Category();
        c3.setName("Bela čokolada");
        c3.setDescription("Čokolade od kakaovog putera bez kakao mase");

        Category c4 = new Category();
        c4.setName("Punjene čokolade");
        c4.setDescription("Čokolade sa raznim punjenjima - lešnik, karamela, voće");

        Category c5 = new Category();
        c5.setName("Organske čokolade");
        c5.setDescription("Čokolade od organskog kakaa bez veštačkih dodataka");

        categoryRepository.saveAll(List.of(c1, c2, c3, c4, c5));
    }

    private void initUsers() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@fabcok.com");
        admin.setFirstName("Admin");
        admin.setLastName("Adminovic");
        admin.setDateOfBirth(LocalDate.of(1985, 1, 15));
        admin.setRegistrationDateTime(LocalDateTime.now());
        admin.setRole(Role.ADMIN);
        admin.setBlocked(false);

        User u1 = new User();
        u1.setUsername("marko");
        u1.setPassword(passwordEncoder.encode("marko123"));
        u1.setEmail("marko@gmail.com");
        u1.setFirstName("Marko");
        u1.setLastName("Marković");
        u1.setDateOfBirth(LocalDate.of(1995, 3, 20));
        u1.setRegistrationDateTime(LocalDateTime.now().minusDays(30));
        u1.setRole(Role.CUSTOMER);
        u1.setBlocked(false);

        User u2 = new User();
        u2.setUsername("ana");
        u2.setPassword(passwordEncoder.encode("ana123"));
        u2.setEmail("ana@gmail.com");
        u2.setFirstName("Ana");
        u2.setLastName("Anić");
        u2.setDateOfBirth(LocalDate.of(1998, 7, 10));
        u2.setRegistrationDateTime(LocalDateTime.now().minusDays(15));
        u2.setRole(Role.CUSTOMER);
        u2.setBlocked(false);

        User u3 = new User();
        u3.setUsername("petar");
        u3.setPassword(passwordEncoder.encode("petar123"));
        u3.setEmail("petar@gmail.com");
        u3.setFirstName("Petar");
        u3.setLastName("Petrović");
        u3.setDateOfBirth(LocalDate.of(1990, 11, 5));
        u3.setRegistrationDateTime(LocalDateTime.now().minusDays(60));
        u3.setRole(Role.CUSTOMER);
        u3.setBlocked(true);

        userRepository.saveAll(List.of(admin, u1, u2, u3));
    }

    private void initProducts() {
        List<Factory> factories = factoryRepository.findAll();
        List<Category> categories = categoryRepository.findAll();

        Product p1 = new Product();
        p1.setCode("DARK-001");
        p1.setName("Crna 85%");
        p1.setDescription("Intenzivna tamna čokolada sa 85% kakaa. Savršena za ljubitelje gorkih ukusa.");
        p1.setFactory(factories.get(0));
        p1.setPrice(350.0);
        p1.setStockQuantity(100);
        p1.setCategory(categories.get(0));

        Product p2 = new Product();
        p2.setCode("DARK-002");
        p2.setName("Belgian Dark Premium");
        p2.setDescription("Belgijska tamna čokolada vrhunskog kvaliteta sa 70% kakaa.");
        p2.setFactory(factories.get(1));
        p2.setPrice(600.0);
        p2.setStockQuantity(50);
        p2.setCategory(categories.get(0));
        p2.setDiscountPercent(20.0);
        p2.setDiscountValidUntil(LocalDateTime.now().plusDays(10));

        Product p3 = new Product();
        p3.setCode("MILK-001");
        p3.setName("Swiss Milk Classic");
        p3.setDescription("Kremasta švajcarska mlečna čokolada. Tradicionalni recept iz 1895. godine.");
        p3.setFactory(factories.get(2));
        p3.setPrice(480.0);
        p3.setStockQuantity(75);
        p3.setCategory(categories.get(1));

        Product p4 = new Product();
        p4.setCode("MILK-002");
        p4.setName("Domaća Mlečna");
        p4.setDescription("Domaća mlečna čokolada od najkvalitetnijeg srpskog mleka.");
        p4.setFactory(factories.get(0));
        p4.setPrice(250.0);
        p4.setStockQuantity(200);
        p4.setCategory(categories.get(1));
        p4.setDiscountPercent(15.0);
        p4.setDiscountValidUntil(LocalDateTime.now().plusDays(5));

        Product p5 = new Product();
        p5.setCode("WHITE-001");
        p5.setName("Tokyo White Matcha");
        p5.setDescription("Japanska bela čokolada sa matcha čajem. Jedinstven spoj Istoka i Zapada.");
        p5.setFactory(factories.get(3));
        p5.setPrice(750.0);
        p5.setStockQuantity(30);
        p5.setCategory(categories.get(2));

        Product p6 = new Product();
        p6.setCode("FILL-001");
        p6.setName("Belgian Praline Box");
        p6.setDescription("Kutija od 12 belgijskih pralinki sa različitim punjenjima.");
        p6.setFactory(factories.get(1));
        p6.setPrice(1200.0);
        p6.setStockQuantity(25);
        p6.setCategory(categories.get(3));
        p6.setDiscountPercent(10.0);
        p6.setDiscountValidUntil(LocalDateTime.now().plusDays(7));

        Product p7 = new Product();
        p7.setCode("ORG-001");
        p7.setName("Swiss Organic 60%");
        p7.setDescription("Organska švajcarska čokolada sa sertifikovanim kakaom iz Ekvadora.");
        p7.setFactory(factories.get(2));
        p7.setPrice(850.0);
        p7.setStockQuantity(40);
        p7.setCategory(categories.get(4));

        Product p8 = new Product();
        p8.setCode("MILK-003");
        p8.setName("Limited Edition Hazelnut");
        p8.setDescription("Limitirana edicija mlečne čokolade sa lešnikom.");
        p8.setFactory(factories.get(0));
        p8.setPrice(400.0);
        p8.setStockQuantity(0);
        p8.setCategory(categories.get(1));

        productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8));
    }

    private void initAddons() {
        Addon a1 = new Addon();
        a1.setName("Orašasti plodovi");
        a1.setPrice(100.0);

        Addon a2 = new Addon();
        a2.setName("Karamela");
        a2.setPrice(80.0);

        Addon a3 = new Addon();
        a3.setName("Kokos");
        a3.setPrice(70.0);

        Addon a4 = new Addon();
        a4.setName("Sušeno voće");
        a4.setPrice(120.0);

        Addon a5 = new Addon();
        a5.setName("Morska so");
        a5.setPrice(50.0);

        addonRepository.saveAll(List.of(a1, a2, a3, a4, a5));
    }

    private void initPackagings() {
        Packaging p1 = new Packaging();
        p1.setName("Standardno pakovanje");
        p1.setPrice(0.0);

        Packaging p2 = new Packaging();
        p2.setName("Poklon kutija");
        p2.setPrice(200.0);

        Packaging p3 = new Packaging();
        p3.setName("Luksuzno pakovanje");
        p3.setPrice(500.0);

        Packaging p4 = new Packaging();
        p4.setName("Eco pakovanje");
        p4.setPrice(150.0);

        packagingRepository.saveAll(List.of(p1, p2, p3, p4));
    }

    private void initBoxShapes() {
        BoxShape b1 = new BoxShape();
        b1.setName("Mali set 2x3");
        b1.setRowCount(2);
        b1.setColumnCount(3);
        b1.setBasePrice(300.0);

        BoxShape b2 = new BoxShape();
        b2.setName("Srednji set 3x4");
        b2.setRowCount(3);
        b2.setColumnCount(4);
        b2.setBasePrice(500.0);

        BoxShape b3 = new BoxShape();
        b3.setName("Veliki set 4x5");
        b3.setRowCount(4);
        b3.setColumnCount(5);
        b3.setBasePrice(800.0);

        boxShapeRepository.saveAll(List.of(b1, b2, b3));
    }

    private void initLoyaltyCards() {
        List<User> users = userRepository.findAll();
        User marko = users.stream()
                .filter(u -> u.getUsername().equals("marko"))
                .findFirst().orElseThrow();

        LoyaltyCard card = new LoyaltyCard();
        card.setUser(marko);
        card.setPoints(8);
        card.setDiscountPercent(0.0);
        loyaltyCardRepository.save(card);

        User ana = users.stream()
                .filter(u -> u.getUsername().equals("ana"))
                .findFirst().orElseThrow();

        LoyaltyCardRequest request = new LoyaltyCardRequest();
        request.setUser(ana);
        request.setRequestDateTime(LocalDateTime.now().minusDays(2));
        request.setStatus(Status.PENDING);
        loyaltyCardRequestRepository.save(request);
    }

    private void initOrders() {
        User marko = userRepository.findByUsername("marko").orElseThrow();
        List<Product> products = productRepository.findAll();

        Order order1 = new Order();
        order1.setUser(marko);
        order1.setCreatedDateTime(LocalDateTime.now().minusDays(20));
        order1.setPointsUsed(0);
        order1.setTotalPrice(0.0);
        order1 = orderRepository.save(order1);

        OrderItem item1 = new OrderItem();
        item1.setOrder(order1);
        item1.setProduct(products.get(0));
        item1.setQuantity(2);
        item1.setPricePerItem(products.get(0).getPrice());

        OrderItem item2 = new OrderItem();
        item2.setOrder(order1);
        item2.setProduct(products.get(2));
        item2.setQuantity(1);
        item2.setPricePerItem(products.get(2).getPrice());

        orderItemRepository.saveAll(List.of(item1, item2));

        double total1 = item1.getPricePerItem() * item1.getQuantity()
                + item2.getPricePerItem() * item2.getQuantity();
        order1.setTotalPrice(total1);
        orderRepository.save(order1);

        Order order2 = new Order();
        order2.setUser(marko);
        order2.setCreatedDateTime(LocalDateTime.now().minusDays(5));
        order2.setPointsUsed(0);
        order2.setTotalPrice(0.0);
        order2 = orderRepository.save(order2);

        OrderItem item3 = new OrderItem();
        item3.setOrder(order2);
        item3.setProduct(products.get(5));
        item3.setQuantity(1);
        item3.setPricePerItem(products.get(5).getPrice());

        orderItemRepository.save(item3);

        double total2 = item3.getPricePerItem() * item3.getQuantity();
        order2.setTotalPrice(total2);
        orderRepository.save(order2);
    }

}
