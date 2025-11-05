package iit.edu.tms.util;

import java.util.Scanner;
import java.util.function.Predicate;

public class CLIInputHandler {
    // Shared scanner instance for all input operations
    private static final Scanner scanner = new Scanner(System.in);

    // Private constructor to prevent instantiation (utility class)
    private CLIInputHandler() {
    }

    // Prompts user for input until it matches a given regex pattern
    public static String promptValidated(String prompt, String regex, String errorMsg) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();

            String input = scanner.nextLine().trim();

            if (input.matches(regex)) {
                return input; // Valid input
            }

            System.out.println(errorMsg);
        }
    }

    // Prompts user for input until the provided validator returns true
    public static String promptValidated(String prompt, Predicate<String> validator, String errorMsg) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (validator.test(input)) return input; // valid input
            System.out.println(errorMsg);
        }
    }

    // Lets user select an enum value from a list of options
    public static <T extends Enum<T>> T selectEnumType(Class<T> enumType) {
        T[] enumValues = enumType.getEnumConstants();

        System.out.println("\nSelect " + enumType.getSimpleName() + " Type:");

        for (int i = 0; i < enumValues.length; i++) {
            System.out.println((i + 1) + ". " + enumValues[i]);
        }
        System.out.println();

        // Gets number of the selected after validation
        String input = promptValidated(
                "Enter choice (1-" + enumValues.length + "): ",
                s -> {
                    try {
                        int choice = Integer.parseInt(s);
                        return choice >= 1 && choice <= enumValues.length;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                },
                "Invalid input. Please enter a number between 1 and " + enumValues.length
        );

        return enumValues[Integer.parseInt(input) - 1];
    }

    // Prompts user for an integer within a range
    public static int promptInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int num = Integer.parseInt(scanner.nextLine().trim());
                if (num >= min && num <= max) return num;  // valid range
            } finally {
                System.out.println("Please enter a valid number between " + min + " and " + max);
            }
        }
    }
}
