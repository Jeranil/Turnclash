import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);     //takes every input from the player

        new Menu(input).mainMenu();
        input.close();

    }
}