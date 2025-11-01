package iit.edu.tms.util;

import java.util.Scanner;
import java.util.function.Predicate;

public class CLIInputHandler {
    private static final Scanner scanner = new Scanner(System.in);

    private CLIInputHandler() {
    }

    public static String promptValidated(String prompt, String regex, String errorMsg) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.matches(regex)) return input;
            System.err.println(errorMsg);
        }
    }

    public static String promptValidated(String prompt, Predicate<String> validator, String errorMsg) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (validator.test(input)) return input;
            System.err.println(errorMsg);
        }
    }

    public static <T extends Enum<T>> T selectEnumType(Class<T> enumType) {
        T[] enumValues = enumType.getEnumConstants();

        System.out.println("\nSelect " + enumType.getSimpleName() + " Type:");

        for (int i = 0; i < enumValues.length; i++) {
            System.out.println((i + 1) + ". " + enumValues[i]);
        }
        System.out.println();

        String input = promptValidated(
                "Enter choice (1-" + enumValues.length + "): ",
                "^[1-" + enumValues.length + "]$",
                "Invalid input. Please enter a number between 1 and " + enumValues.length);

        return enumValues[Integer.parseInt(input) - 1];
    }

    public static int promptInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int num = Integer.parseInt(scanner.nextLine().trim());
                if (num >= min && num <= max) return num;
            } catch (NumberFormatException ignored) {
            }
            System.err.println("Please enter a valid number between " + min + " and " + max);
        }
    }
}
