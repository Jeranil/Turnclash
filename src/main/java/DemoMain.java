import java.util.Scanner;

// Demo version: the tutorial is a single fight, so the save prompt comes up quickly.
// Run this class instead of Main for the presentation.
public class DemoMain {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        new Menu(input, true).mainMenu();
        input.close();
    }
}
