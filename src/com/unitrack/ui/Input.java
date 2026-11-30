package com.unitrack.ui;

import java.util.Scanner;

public final class Input {
    private static final Scanner SC = new Scanner(System.in);
    private Input() {}
    public static String text(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (!s.isEmpty() && !s.contains("|") && !s.contains(","))
                return s;
            System.out.println("Please enter a value. Commas and | are not allowed.");
        }
    }
    public static String password(String prompt) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] value = console.readPassword("%s", prompt);
            return value == null ? "" : new String(value);
        }
        System.out.print(prompt + " (typed password may be visible): ");
        return SC.nextLine();
    }
    public static int integer(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(text(prompt));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {}
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }
    public static double decimal(String prompt, double min, double max) {
        while (true) {
            try {
                double v = Double.parseDouble(text(prompt));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {}
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }
    public static void pause() { System.out.println("\nPress Enter to continue..."); SC.nextLine(); }
}
