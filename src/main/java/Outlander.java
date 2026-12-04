import java.util.Scanner;

public class Outlander extends PlayerCharacter {
    static int statPoints = 8;
    // each point is worth this much of a real stat, so custom characters match the premade scale
    public static final int STAT_MULTIPLIER = 10;        // strength, defense, speed
    public static final int LUCK_MULTIPLIER = 5;
    // most points that can go into one stat, so nobody builds a broken character
    public static final int MAX_POINTS_PER_STAT = 5;

    public Outlander(String name, String className, int health, int strength, int defense, int speed, int luck, int faith) {
        super(name, className, health, strength, defense, speed, luck, faith);
    }

    public static Outlander create(Scanner input, String name) {
        int h = 150;
        int f = 10;
        statPoints = 8;     // reset in case a character was made earlier
        System.out.printf("Allocate your starting stat points among all the stats%n");

        System.out.printf("The available stats are:%n" +
                "Strength: Directly affects the damage done to enemy%n" +
                "Defence: Directly affects the damage done to you%n" +
                "Speed: Determines who attacks first%n" +
                "Luck: Increases chances of good things happening to your character%n" +
                "Total stat points: 12%n" +
                "One point allocated to each stat.%n" +
                "You can add at most " + MAX_POINTS_PER_STAT + " points to any one stat, and every point must be spent.%n" +
                "Press Enter to start allocating%n");
        InputHelper.waitForEnter(input);

        int s = allocateStats(input, 1);
        int d = allocateStats(input, 2);
        int sp = allocateStats(input, 3);
        int l = allocateStats(input, 4);
        return fromPoints(name, s, d, sp, l);
    }

    // turns allocated points into real stats
    public static Outlander fromPoints(String name, int strPoints, int defPoints, int speedPoints, int luckPoints) {
        int h = 150;
        int f = 10;
        return new Outlander(name, "Outlander", h,
                strPoints * STAT_MULTIPLIER,
                defPoints * STAT_MULTIPLIER,
                speedPoints * STAT_MULTIPLIER,
                luckPoints * LUCK_MULTIPLIER,
                f);
    }

    // adds points to one stat (at most MAX_POINTS_PER_STAT)
    // the minimum makes sure every point gets spent by the last stat
    public static int allocateStats(Scanner input, int num) {
        String[] statNames = {"Strength", "Defense", "Speed", "Luck"};
        int statsAfterThis = statNames.length - num;
        int max = Math.min(statPoints, MAX_POINTS_PER_STAT);
        int min = Math.max(0, statPoints - MAX_POINTS_PER_STAT * statsAfterThis);
        System.out.printf("Available stat points: %d%n", statPoints);

        int choice;
        if (min == max) {
            // only one possible amount, e.g. the leftover points on the last stat
            choice = min;
            if (choice == 0) {
                System.out.printf("%s: no points left to add.%n", statNames[num - 1]);
            } else {
                System.out.printf("%s: the remaining %d point%s added automatically.%n", statNames[num - 1], choice, choice == 1 ? " was" : "s were");
            }
        } else {
            System.out.printf("%s (%d-%d): ", statNames[num - 1], min, max);
            choice = InputHelper.readInt(input, min, max);
        }
        statPoints -= choice;
        System.out.println();
        return 1 + choice;
    }
}
