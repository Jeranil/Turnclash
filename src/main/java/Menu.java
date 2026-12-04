import java.util.Scanner;

public class Menu {
    private Scanner input;
    private String name;
    private int choice;
    private boolean demoMode;
    PlayerCharacter player;

    public Menu(Scanner input) {
        this(input, false);
    }

    public Menu(Scanner input, boolean demoMode) {
        this.input = input;
        this.demoMode = demoMode;
    }

    public void mainMenu() {
        while (true) {
            System.out.printf("%nWelcome to Turnclash!%s%n" +
                    "New Game (1)%n" +
                    "Load Game (2)%n" +
                    "Exit (3)%n", demoMode ? " [DEMO]" : "");
            choice = InputHelper.readInt(input, 1, 3);

            if (choice == 1) {
                newGame();
                getCharacter();
                new Game(input, player, Levels.TUTORIAL, demoMode).play();
            }
             else if (choice == 2) {
                loadGame();
            }
             else {
                 System.out.println("Game ended");
                 break;
            }
        }
    }

    public void newGame() {
        System.out.println("Choose your character's name");
        name = InputHelper.readNonEmpty(input);
        System.out.printf("Choose your character's class%n" +
                "1) Warrior: This class has the most attack%n" +
                "2) Guardian: This class has the most defense%n" +
                "3) Wildcard: This class has the most luck%n" +
                "4) Samurai: This class has the most speed%n" +
                "5) Zealot: This class has the most faith%n" +
                "6) Outlander (Custom character)%n");
        choice = InputHelper.readInt(input, 1, 6);
        if (choice == 1) {
            player = new Warrior(name);
        } else if (choice == 2) {
            player = new Guardian(name);
        } else if (choice == 3) {
            player = new Wildcard(name);
        } else if (choice == 4) {
            player = new Samurai(name);
        } else if (choice == 5) {
            player = new Zealot(name);
        } else {
            player = Outlander.create(input, name);
        }
    }

    public void loadGame() {
        SaveManager.SaveData save = SaveManager.load();
        if (save == null) {
            return;
        }
        player = save.player;
        System.out.printf("Save loaded. Welcome back, %s! Resuming at %s.%n", player.Name, Levels.name(save.level));
        getCharacter();
        if (InputHelper.askYesNo(input, "Start " + Levels.name(save.level) + " now? (y/n)")) {
            new Game(input, player, save.level, demoMode).play();
        }
    }

    public void getCharacter() {
        System.out.println();
        System.out.println(player.Name + " the " + player.ClassName);
        System.out.printf("Level %d (%d/%d XP)%n", player.Level, player.experience, PlayerCharacter.XP_PER_LEVEL);
        System.out.println("Max Health: " + player.maxHealth);
        System.out.println("Remaining health: " + player.currHealth);
        System.out.println("Strength: " + player.Str);
        System.out.println("Defense: " + player.Def);
        System.out.println("Speed: " + player.Speed);
        System.out.println("Luck: " + player.Luck);
        System.out.println("Faith: " + player.Faith);
        StringBuilder names = new StringBuilder();
        for (Ability a : player.abilities) {
            if (names.length() > 0) names.append(", ");
            names.append(a.name);
        }
        System.out.println("Abilities: " + names);
    }
}
