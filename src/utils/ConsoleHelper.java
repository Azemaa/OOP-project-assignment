package utils;

import java.util.Scanner;

public class ConsoleHelper {

    private static final Scanner sc = new Scanner(System.in);

    public static void pause() {
        System.out.print("\n  Press Enter to continue...");
        sc.nextLine();
    }

    public static String prompt(String message) {
        System.out.print("  " + message + ": ");
        return sc.nextLine().trim();
    }

    public static int promptInt(String message) {
        while (true) {
            String input = prompt(message);
            if (Validator.isValidInt(input)) {
                return Integer.parseInt(input);
            }
            System.out.println("  Please enter a valid number.");
        }
    }

    public static double promptDouble(String message) {
        while (true) {
            String input = prompt(message);
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    public static void printHeader(String title) {
        System.out.println("\n  ══════════════════════════════════════");
        System.out.println("    " + title);
        System.out.println("  ══════════════════════════════════════");
    }

    public static void printLine() {
        System.out.println("  ──────────────────────────────────────");
    }
}
