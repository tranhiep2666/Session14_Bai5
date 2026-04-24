package com.example.session14_bai5.ui;

import com.example.session14_bai5.dto.ProductDTO;
import com.example.session14_bai5.dto.OrderResponseDTO;
import com.example.session14_bai5.entity.Order;
import com.example.session14_bai5.entity.User;
import com.example.session14_bai5.entity.Wallet;
import com.example.session14_bai5.exception.InvalidInputException;
import com.example.session14_bai5.exception.InsufficientBalanceException;
import com.example.session14_bai5.exception.OutOfStockException;
import com.example.session14_bai5.exception.ResourceNotFoundException;
import com.example.session14_bai5.service.*;
import com.example.session14_bai5.validator.InputValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.*;

@Component
@RequiredArgsConstructor
public class ConsoleMenu {

    private final UserService userService;
    private final WalletService walletService;
    private final ProductService productService;
    private final OrderService orderService;
    private final VendorService vendorService;
    private final StatisticsService statisticsService;

    private User currentUser;

    public void showMainMenu() {
        boolean running = true;

        while (running) {
            try {
                printHeader("RIKKEI MALL - HỆ THỐNG THANH TOÁN ĐA BÊN");

                if (currentUser == null) {
                    showLoginMenu();
                } else {
                    printUserInfo();
                    printMainMenu();
                    String choice = getUserInput("Chọn chức năng (1-5): ");

                    switch (choice.trim()) {
                        case "1":
                            handleDepositMoney();
                            break;
                        case "2":
                            handleViewProducts();
                            break;
                        case "3":
                            handleMultiVendorPayment();
                            break;
                        case "4":
                            handleViewStatistics();
                            break;
                        case "5":
                            handleLogout();
                            running = false;
                            break;
                        default:
                            printError("Lựa chọn không hợp lệ!");
                    }
                }
            } catch (Exception e) {
                printError("Lỗi: " + e.getMessage());
            }

            if (running && currentUser != null) {
                pressEnterToContinue();
            }
        }

        printSuccess("Cảm ơn đã sử dụng dịch vụ Rikkei Mall!");
    }

    private void showLoginMenu() {
        printInfo("==== ĐĂNG NHẬP ====");
        System.out.println("1. Đăng nhập");
        System.out.println("2. Tạo tài khoản mới");
        System.out.println("3. Thoát");

        String choice = getUserInput("Chọn (1-3): ");

        switch (choice.trim()) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleRegister();
                break;
            case "3":
                System.exit(0);
                break;
            default:
                printError("Lựa chọn không hợp lệ!");
        }
    }

    /**
     * Xử lý đăng nhập
     */
    private void handleLogin() {
        String username = getUserInput("Username: ");
        try {
            currentUser = userService.getUserByUsername(username);
            printSuccess("Đăng nhập thành công! Chào mừng " + currentUser.getFullName());
        } catch (ResourceNotFoundException e) {
            printError("Tài khoản không tồn tại!");
        }
    }

    private void handleRegister() {
        try {
            String username = getUserInput("Username: ");
            String fullName = getUserInput("Họ tên: ");
            String email = getUserInput("Email: ");
            String password = getUserInput("Mật khẩu: ");

            InputValidator.validateNonEmptyString(username, "Username");
            InputValidator.validateNonEmptyString(fullName, "Họ tên");
            InputValidator.validateEmail(email);
            InputValidator.validateNonEmptyString(password, "Mật khẩu");

            currentUser = userService.createUser(username, fullName, email, password);
            printSuccess("Tạo tài khoản thành công!");
        } catch (InvalidInputException e) {
            printError(e.getMessage());
        }
    }
    private void handleLogout() {
        currentUser = null;
        printSuccess("Đã đăng xuất thành công!");
    }

    private void handleDepositMoney() {
        try {
            printInfo("==== NẠP TIỀN VÀO VÍ ====");

            Wallet wallet = walletService.getWallet(currentUser.getUserId());
            System.out.println("Số dư hiện tại: " + formatMoney(wallet.getBalance()));

            String amountStr = getUserInput("Số tiền cần nạp (VNĐ): ");
            BigDecimal amount = InputValidator.parsePositiveDecimal(amountStr, "Số tiền");

            Wallet updatedWallet = walletService.depositMoney(currentUser.getUserId(), amount);

            printSuccess("✓ Nạp tiền thành công!");
            System.out.println("Số tiền nạp: " + formatMoney(amount));
            System.out.println("Số dư mới: " + formatMoney(updatedWallet.getBalance()));
        } catch (InvalidInputException | ResourceNotFoundException e) {
            printError(e.getMessage());
        }
    }


    private void handleViewProducts() {
        try {
            printInfo("==== DANH SÁCH SẢN PHẨM & KHO ====");

            List<ProductDTO> products = productService.getAllProducts();

            if (products.isEmpty()) {
                printInfo("Không có sản phẩm nào!");
                return;
            }

            System.out.println(String.format("%-5s %-30s %-15s %-10s %-20s", "ID", "Tên sản phẩm", "Giá", "Kho", "Vendor"));
            System.out.println("─".repeat(85));

            for (ProductDTO product : products) {
                System.out.println(String.format("%-5d %-30s %-15s %-10d %-20s",
                        product.getProductId(),
                        truncate(product.getProductName(), 28),
                        formatMoney(product.getPrice()),
                        product.getStock(),
                        truncate(product.getVendorName(), 18)));
            }

        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleMultiVendorPayment() {
        try {
            printInfo("==== THANH TOÁN ĐƠN HÀNG ĐA BÊN ====");

            List<ProductDTO> products = productService.getAllProducts();
            if (products.isEmpty()) {
                printError("Không có sản phẩm nào để mua!");
                return;
            }

            // Hiển thị danh sách sản phẩm
            System.out.println("\n" + String.format("%-5s %-30s %-15s %-10s %-20s", "ID", "Tên sản phẩm", "Giá", "Kho", "Vendor"));
            System.out.println("─".repeat(85));

            for (ProductDTO product : products) {
                System.out.println(String.format("%-5d %-30s %-15s %-10d %-20s",
                        product.getProductId(),
                        truncate(product.getProductName(), 28),
                        formatMoney(product.getPrice()),
                        product.getStock(),
                        truncate(product.getVendorName(), 18)));
            }

            // Thu thập sản phẩm cần mua
            Map<Long, Integer> cartItems = new HashMap<>();
            boolean addingItems = true;

            while (addingItems) {
                String productIdStr = getUserInput("\nNhập ID sản phẩm (0 để hoàn tất): ");
                Long productId = InputValidator.parsePositiveLong(productIdStr, "ID sản phẩm");

                if (productId == 0) {
                    addingItems = false;
                    break;
                }

                String quantityStr = getUserInput("Số lượng: ");
                Integer quantity = InputValidator.parsePositiveInteger(quantityStr, "Số lượng");

                cartItems.put(productId, quantity);
                printSuccess("✓ Đã thêm vào giỏ hàng!");
            }

            if (cartItems.isEmpty()) {
                printError("Giỏ hàng trống!");
                return;
            }

            // Tính tổng tiền và xác nhận
            BigDecimal totalAmount = BigDecimal.ZERO;
            System.out.println("\n" + "═".repeat(50));
            System.out.println("CHI TIẾT ĐƠN HÀNG");
            System.out.println("─".repeat(50));

            for (Map.Entry<Long, Integer> entry : cartItems.entrySet()) {
                ProductDTO product = products.stream()
                        .filter(p -> p.getProductId().equals(entry.getKey()))
                        .findFirst()
                        .orElse(null);

                if (product != null) {
                    BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(entry.getValue()));
                    totalAmount = totalAmount.add(itemTotal);
                    System.out.println(String.format("%-30s x %d = %s",
                            truncate(product.getProductName(), 28),
                            entry.getValue(),
                            formatMoney(itemTotal)));
                }
            }

            Wallet wallet = walletService.getWallet(currentUser.getUserId());
            System.out.println("─".repeat(50));
            System.out.println("Tổng tiền: " + formatMoney(totalAmount));
            System.out.println("Số dư ví: " + formatMoney(wallet.getBalance()));
            System.out.println("═".repeat(50));

            String confirm = getUserInput("\nXác nhận thanh toán? (Y/N): ");

            if (confirm.equalsIgnoreCase("Y")) {
                printProcessing("Đang xử lý giao dịch...");

                try {
                    OrderResponseDTO response = orderService.createMultiVendorOrder(currentUser.getUserId(), cartItems);
                    printSuccess("\n✓ THANH TOÁN THÀNH CÔNG!");
                    System.out.println("Mã đơn hàng: #" + response.getOrderId());
                    System.out.println("Tổng tiền: " + formatMoney(response.getTotalAmount()));
                    System.out.println("Trạng thái: " + response.getStatus());
                    System.out.println("Thời gian: " + response.getCreatedAt());

                    Wallet updatedWallet = walletService.getWallet(currentUser.getUserId());
                    System.out.println("Số dư còn lại: " + formatMoney(updatedWallet.getBalance()));

                } catch (OutOfStockException e) {
                    printError("✗ LỖI THANH TOÁN: Sản phẩm hết hàng");
                    System.out.println("Chi tiết: " + e.getMessage());
                    System.out.println("⟲ Đơn hàng đã ROLLBACK, tiền sẽ không bị trừ");
                } catch (InsufficientBalanceException e) {
                    printError("✗ LỖI THANH TOÁN: Số dư ví không đủ");
                    System.out.println("Chi tiết: " + e.getMessage());
                    System.out.println("⟲ Đơn hàng đã ROLLBACK, tiền sẽ không bị trừ");
                } catch (Exception e) {
                    printError("✗ LỖI THANH TOÁN: " + e.getMessage());
                    System.out.println("⟲ Đơn hàng đã ROLLBACK, tiền sẽ không bị trừ");
                }
            } else {
                printInfo("Đã hủy giao dịch");
            }

        } catch (InvalidInputException e) {
            printError(e.getMessage());
        } catch (Exception e) {
            printError("Lỗi: " + e.getMessage());
        }
    }

    /**
     * Xem thống kê doanh thu
     */
    private void handleViewStatistics() {
        try {
            printInfo("==== THỐNG KÊ DOANH THU ====");

            BigDecimal totalRevenue = statisticsService.getTotalRevenue();
            Long successCount = statisticsService.getSuccessfulTransactionCount();
            Long failedCount = statisticsService.getFailedTransactionCount();
            Long pendingCount = statisticsService.getPendingTransactionCount();
            BigDecimal avgOrderValue = statisticsService.getAverageOrderValue();
            Long totalWallets = statisticsService.getTotalWalletCount();
            BigDecimal totalBalance = statisticsService.getTotalWalletBalance();

            System.out.println("═".repeat(50));
            System.out.println("THỐNG KÊ CHUNG");
            System.out.println("─".repeat(50));
            System.out.println("Tổng doanh thu (thành công): " + formatMoney(totalRevenue));
            System.out.println("Giá trị trung bình/đơn: " + formatMoney(avgOrderValue));
            System.out.println("Tổng tiền trong ví: " + formatMoney(totalBalance));
            System.out.println("Tổng ví hoạt động: " + totalWallets);

            System.out.println("\n" + "─".repeat(50));
            System.out.println("TRẠNG THÁI GIAO DỊCH");
            System.out.println("─".repeat(50));
            System.out.println("✓ Thành công: " + successCount);
            System.out.println("⟲ Rollback/Thất bại: " + failedCount);
            System.out.println("⏳ Đang xử lý: " + pendingCount);
            System.out.println("═".repeat(50));

        } catch (Exception e) {
            printError(e.getMessage());
        }
    }


    private void printUserInfo() {
        try {
            Wallet wallet = walletService.getWallet(currentUser.getUserId());
            System.out.println("┌─ Người dùng: " + currentUser.getFullName() + " | Số dư ví: " + formatMoney(wallet.getBalance()) + " ─┐");
        } catch (Exception e) {
            System.out.println("┌─ Người dùng: " + currentUser.getFullName() + " ─┐");
        }
    }


    private void printMainMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          MENU CHỨC NĂNG CHÍNH           ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  1. Nạp tiền vào ví                    ║");
        System.out.println("║  2. Xem danh sách sản phẩm & kho       ║");
        System.out.println("║  3. Thanh toán đơn hàng đa bên          ║");
        System.out.println("║  4. Thống kê doanh thu                  ║");
        System.out.println("║  5. Thoát                              ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    private String getUserInput(String prompt) {
        System.out.print(prompt);
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }


    private void printHeader(String text) {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║ " + centerText(text, 56) + " ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }

    private void printInfo(String text) {
        System.out.println("\n► " + text);
    }


    private void printError(String text) {
        System.out.println("\n✗ " + text);
    }

    private void printSuccess(String text) {
        System.out.println("\n✓ " + text);
    }

    private void printProcessing(String text) {
        System.out.println("\n⟳ " + text);
    }

    private String formatMoney(BigDecimal amount) {
        return String.format("%,d VNĐ", amount.toBigInteger());
    }


    private String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int totalPadding = width - text.length();
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;
        return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
    }


    private void pressEnterToContinue() {
        System.out.print("\nBấm Enter để tiếp tục...");
        new Scanner(System.in).nextLine();
        System.out.println("\u001b[H\u001b[2J"); // Clear screen
    }
}

