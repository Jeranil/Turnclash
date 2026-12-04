import java.util.Scanner;

// reads whole lines so a typo never crashes the game or leaves stray input behind
public class InputHelper {

    public static int readInt(Scanner input, int min, int max) {
        while (true) {
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.printf("Please enter a number from %d to %d.%n", min, max);
        }
    }

    public static String readNonEmpty(Scanner input) {
        while (true) {
            String line = input.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Please type something.");
        }
    }

    public static boolean askYesNo(Scanner input, String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = input.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no")) return false;
            System.out.println("Please type y or n.");
        }
    }

    public static void waitForEnter(Scanner input) {
        input.nextLine();
    }
}
