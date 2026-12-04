import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Game {
    public static final int FINAL_LEVEL = 5;     // tutorial (0), levels 1-4, final level (5)

    private Scanner input;
    private PlayerCharacter player;
    private int level;
    private boolean demoMode;
    private Random rng = new Random();

    public Game(Scanner input, PlayerCharacter player, int startLevel, boolean demoMode) {
        this.input = input;
        this.player = player;
        this.level = startLevel;
        this.demoMode = demoMode;
    }

    public void play() {
        while (level <= FINAL_LEVEL) {
            System.out.printf("%n========== %s ==========%n", Levels.name(level).toUpperCase());
            player.fullHeal();      // health resets to max on a new level
            System.out.printf("%s's health is fully restored (%d/%d).%n", player.Name, player.currHealth, player.maxHealth);

            ArrayList<Enemy> enemies = Levels.enemiesFor(level, demoMode);
            for (int i = 0; i < enemies.size(); i++) {
                Battle battle = new Battle(input, player, enemies.get(i), rng);
                if (!battle.fight()) {
                    System.out.println("GAME OVER. Returning to the main menu.");
                    return;
                }
                awardExperience(enemies.get(i));
                if (i < enemies.size() - 1) {
                    healBetweenBattles();
                }
            }

            System.out.printf("%n*** %s cleared! ***%n", Levels.name(level));
            level++;
            if (level > FINAL_LEVEL) {
                System.out.println("You defeated the final boss. Thanks for playing Turnclash!");
                return;
            }

            // saving is only offered between levels
            if (InputHelper.askYesNo(input, "Save your progress? (y/n)")) {
                SaveManager.save(player, level);
            }
            if (!InputHelper.askYesNo(input, "Continue to " + Levels.name(level) + "? (y/n)")) {
                System.out.println("Returning to the main menu.");
                return;
            }
        }
    }

    // gives the enemy's experience and lets the player spend any stat points right away
    private void awardExperience(Enemy enemy) {
        if (level == Levels.TUTORIAL) {
            System.out.println("Tutorial battles don't give experience.");
            return;
        }
        int levelsGained = player.gainExperience(enemy.experienceReward);
        System.out.printf("+%d XP%n", enemy.experienceReward);
        for (int i = 0; i < levelsGained; i++) {
            System.out.printf("%n*** LEVEL UP! %s is now level %d. ***%n", player.Name, player.Level);
            spendStatPoint();
        }
        System.out.printf("Level %d: %d/%d XP (%d XP to the next level)%n",
                player.Level, player.experience, PlayerCharacter.XP_PER_LEVEL, PlayerCharacter.XP_PER_LEVEL - player.experience);
    }

    private void spendStatPoint() {
        System.out.printf("You have 1 stat point to spend:%n" +
                "1) Strength +%d (now %d)%n" +
                "2) Defense +%d (now %d)%n" +
                "3) Speed +%d (now %d)%n" +
                "4) Luck +%d (now %d)%n",
                Outlander.STAT_MULTIPLIER, player.Str,
                Outlander.STAT_MULTIPLIER, player.Def,
                Outlander.STAT_MULTIPLIER, player.Speed,
                Outlander.LUCK_MULTIPLIER, player.Luck);
        int choice = InputHelper.readInt(input, 1, 4);
        player.applyStatPoint(choice);
        String[] names = {"Strength", "Defense", "Speed", "Luck"};
        int[] values = {player.Str, player.Def, player.Speed, player.Luck};
        System.out.printf("%s is now %d.%n", names[choice - 1], values[choice - 1]);
    }

    // faith decides how much health comes back between battles in a level
    private void healBetweenBattles() {
        int amount = player.maxHealth * player.Faith / 100;
        player.heal(amount);
        System.out.printf("Your faith restores %d health (%d/%d).%n", amount, player.currHealth, player.maxHealth);
    }
}
