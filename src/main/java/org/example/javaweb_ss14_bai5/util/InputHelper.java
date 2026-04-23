package org.example.javaweb_ss14_bai5.util;

import java.util.Scanner;

public class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    public static int inputInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < 0) {
                    System.out.println("Khong duoc nhap so am.");
                    continue;
                }
                return value;
            } catch (Exception e) {
                System.out.println("Vui long nhap so nguyen hop le.");
            }
        }
    }

    public static long inputLong(String message) {
        while (true) {
            try {
                System.out.print(message);
                long value = Long.parseLong(scanner.nextLine().trim());
                if (value < 0) {
                    System.out.println("Khong duoc nhap so am.");
                    continue;
                }
                return value;
            } catch (Exception e) {
                System.out.println("Vui long nhap so hop le.");
            }
        }
    }

    public static double inputDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value < 0) {
                    System.out.println("Khong duoc nhap so am.");
                    continue;
                }
                return value;
            } catch (Exception e) {
                System.out.println("Vui long nhap so hop le.");
            }
        }
    }
}