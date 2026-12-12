package util;

import java.util.Scanner;

/** Reads validated input from the console; loops until the user types a valid value. */
public class InputHelper {

    private static final Scanner SC = new Scanner(System.in);

    private InputHelper() { }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.println("  Invalid input: enter a number between " + min + " and " + max + ".");
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input: '" + s + "' is not a number.");
            }
        }
    }

    public static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (s.isEmpty()) {
                System.out.println("  Invalid input: this field cannot be empty.");
            } else if (s.contains(",")) {
                System.out.println("  Invalid input: please do not use a comma.");
            } else {
                return s;
            }
        }
    }

    public static boolean confirm(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String s = SC.nextLine().trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("  Please type y or n.");
        }
    }
}
