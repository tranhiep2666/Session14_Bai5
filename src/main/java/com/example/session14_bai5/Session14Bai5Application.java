package com.example.session14_bai5;

import com.example.session14_bai5.entity.User;
import com.example.session14_bai5.entity.Vendor;
import com.example.session14_bai5.entity.Product;
import com.example.session14_bai5.repository.UserRepository;
import com.example.session14_bai5.repository.VendorRepository;
import com.example.session14_bai5.repository.ProductRepository;
import com.example.session14_bai5.repository.WalletRepository;
import com.example.session14_bai5.service.WalletService;
import com.example.session14_bai5.ui.ConsoleMenu;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import java.math.BigDecimal;

@SpringBootApplication
public class Session14Bai5Application {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(Session14Bai5Application.class, args);
        initializeDemoData(context);
        ConsoleMenu menu = context.getBean(ConsoleMenu.class);
        menu.showMainMenu();
    }

    private static void initializeDemoData(ApplicationContext context) {
        UserRepository userRepository = context.getBean(UserRepository.class);
        VendorRepository vendorRepository = context.getBean(VendorRepository.class);
        ProductRepository productRepository = context.getBean(ProductRepository.class);
        WalletService walletService = context.getBean(WalletService.class);

        Vendor vendor1 = new Vendor();
        vendor1.setVendorName("TechWorld");
        vendor1.setContactEmail("contact@techworld.vn");
        vendor1.setPhoneNumber("0123456789");
        vendor1.setDescription("Cửa hàng công nghệ hàng đầu");
        vendor1.setStatus("ACTIVE");

        Vendor vendor2 = new Vendor();
        vendor2.setVendorName("Fashion Hub");
        vendor2.setContactEmail("info@fashionhub.vn");
        vendor2.setPhoneNumber("0987654321");
        vendor2.setDescription("Thời trang và phụ kiện");
        vendor2.setStatus("ACTIVE");

        Vendor vendor3 = new Vendor();
        vendor3.setVendorName("HomeGoods");
        vendor3.setContactEmail("support@homegoods.vn");
        vendor3.setPhoneNumber("0945123456");
        vendor3.setDescription("Đồ gia dụng và trang trí nhà");
        vendor3.setStatus("ACTIVE");

        vendor1 = vendorRepository.save(vendor1);
        vendor2 = vendorRepository.save(vendor2);
        vendor3 = vendorRepository.save(vendor3);

        User user1 = new User();
        user1.setUsername("user1");
        user1.setFullName("Nguyễn Văn A");
        user1.setEmail("user1@example.com");
        user1.setPassword("123456");
        user1 = userRepository.save(user1);
        walletService.createWallet(user1);
        walletService.depositMoney(user1.getUserId(), new BigDecimal("5000000"));

        User user2 = new User();
        user2.setUsername("user2");
        user2.setFullName("Trần Thị B");
        user2.setEmail("user2@example.com");
        user2.setPassword("123456");
        user2 = userRepository.save(user2);
        walletService.createWallet(user2);
        walletService.depositMoney(user2.getUserId(), new BigDecimal("3000000"));

        Product p1 = new Product();
        p1.setProductName("Laptop Dell XPS 13");
        p1.setDescription("Laptop nhẹ, mạnh mẽ");
        p1.setPrice(new BigDecimal("25000000"));
        p1.setStock(10);
        p1.setVendor(vendor1);
        productRepository.save(p1);

        Product p2 = new Product();
        p2.setProductName("iPhone 15");
        p2.setDescription("Smartphone cao cấp");
        p2.setPrice(new BigDecimal("20000000"));
        p2.setStock(15);
        p2.setVendor(vendor1);
        productRepository.save(p2);

        Product p3 = new Product();
        p3.setProductName("AirPods Pro");
        p3.setDescription("Tai nghe không dây chất lượng cao");
        p3.setPrice(new BigDecimal("4500000"));
        p3.setStock(20);
        p3.setVendor(vendor1);
        productRepository.save(p3);

        Product p4 = new Product();
        p4.setProductName("Áo thun cotton");
        p4.setDescription("Áo thun thoải mái, chất lượng");
        p4.setPrice(new BigDecimal("350000"));
        p4.setStock(50);
        p4.setVendor(vendor2);
        productRepository.save(p4);

        Product p5 = new Product();
        p5.setProductName("Quần jeans");
        p5.setDescription("Quần jeans nam chất lượng cao");
        p5.setPrice(new BigDecimal("450000"));
        p5.setStock(40);
        p5.setVendor(vendor2);
        productRepository.save(p5);

        Product p6 = new Product();
        p6.setProductName("Giày thể thao");
        p6.setDescription("Giày êm chân, bền");
        p6.setPrice(new BigDecimal("1200000"));
        p6.setStock(25);
        p6.setVendor(vendor2);
        productRepository.save(p6);

        Product p7 = new Product();
        p7.setProductName("Bộ chăn gối");
        p7.setDescription("Chăn gối cao cấp, thoáng khí");
        p7.setPrice(new BigDecimal("800000"));
        p7.setStock(30);
        p7.setVendor(vendor3);
        productRepository.save(p7);

        Product p8 = new Product();
        p8.setProductName("Đèn trang trí");
        p8.setDescription("Đèn LED hiện đại");
        p8.setPrice(new BigDecimal("500000"));
        p8.setStock(35);
        p8.setVendor(vendor3);
        productRepository.save(p8);

        System.out.println("✓ Khởi tạo dữ liệu demo thành công!");
        System.out.println("  - 3 Vendor (TechWorld, Fashion Hub, HomeGoods)");
        System.out.println("  - 2 User (user1, user2)");
        System.out.println("  - 8 Sản phẩm đa vendor");
    }
}
