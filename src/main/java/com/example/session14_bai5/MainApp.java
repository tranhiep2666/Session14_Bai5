package com.example.session14_bai5;

import java.util.*;

public class MainApp {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n1. Nạp tiền");
            System.out.println("2. Thanh toán");
            System.out.println("3. Thoát");

            int choice = inputInt("Chọn: ");

            switch (choice) {
                case 1:
                    deposit();
                    break;
                case 2:
                    checkout();
                    break;
                case 3:
                    return;
            }
        }
    }

    static void deposit() {
        int amount = inputInt("Nhập tiền: ");
        if (amount <= 0) {
            System.out.println("Không hợp lệ");
            return;
        }
        System.out.println("Nạp thành công!");
    }

    static void checkout() {
        System.out.println("Giả lập thanh toán đa vendor");
    }

    static int inputInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Phải nhập số!");
            }
        }
    }
}
