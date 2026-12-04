import java.util.ArrayList;

/*
 * Level 0 is the tutorial, levels 1-4 are normal levels (each ends with a boss),
 * and Game.FINAL_LEVEL (5) is the final boss.
 */
public class Levels {
    public static final int TUTORIAL = 0;

    // set to true to add the Bot Commander boss fight to the demo's tutorial
    public static final boolean DEMO_INCLUDE_BOSS = false;

    public static String name(int level) {
        if (level == TUTORIAL) return "Tutorial";
        if (level == Game.FINAL_LEVEL) return "Final Level";
        return "Level " + level;
    }

    // the enemies in each level, in order; the last one is the boss
    public static ArrayList<Enemy> enemiesFor(int level, boolean demoMode) {
        ArrayList<Enemy> enemies = new ArrayList<>();

        // the training bot has lots of health but hits softly, so new players have time
        // to unlock Block (and Parry) before the fight ends
        Enemy trainingBot = new Enemy("Training Bot", "Bot", 280, 20, 10, 20, 5, 0);

        if (demoMode && level == TUTORIAL) {
            enemies.add(trainingBot);
            if (DEMO_INCLUDE_BOSS) {
                enemies.add(new Boss("Bot Commander", "Bot", 150, 35, 20, 25, 5, 0));
            }
            return enemies;
        }

        if (demoMode && level == 1) {
            // demo: one goblin, so the level up happens after the first fight
            enemies.add(new Enemy("Goblin", "Goblin", 110, 32, 12, 22, 5, 0));
            enemies.add(new Boss("Goblin Chief", "Goblin", 160, 36, 20, 26, 5, 0));
            setExperienceRewards(level, enemies);
            return enemies;
        }

        switch (level) {
            case TUTORIAL -> {
                enemies.add(trainingBot);
                enemies.add(new Enemy("Scout Bot", "Bot", 90, 25, 10, 40, 5, 0));
                enemies.add(new Boss("Bot Commander", "Bot", 150, 35, 20, 25, 5, 0));
            }
            case 1 -> {
                enemies.add(new Enemy("Goblin", "Goblin", 110, 32, 12, 22, 5, 0));
                enemies.add(new Enemy("Goblin Scout", "Goblin", 95, 28, 10, 42, 5, 0));
                enemies.add(new Boss("Goblin Chief", "Goblin", 160, 36, 20, 26, 5, 0));
            }
            case 2 -> {
                enemies.add(new Enemy("Bandit", "Bandit", 130, 40, 20, 30, 5, 0));
                enemies.add(new Enemy("Bandit Archer", "Bandit", 110, 45, 15, 45, 5, 0));
                enemies.add(new Boss("Bandit Captain", "Bandit", 230, 50, 30, 35, 10, 0));
            }
            case 3 -> {
                enemies.add(new Enemy("Skeleton", "Undead", 150, 50, 30, 25, 5, 0));
                enemies.add(new Enemy("Skeleton Mage", "Undead", 130, 60, 20, 35, 5, 0));
                enemies.add(new Boss("Bone Knight", "Undead", 280, 60, 45, 30, 5, 0));
            }
            case 4 -> {
                enemies.add(new Enemy("Dark Knight", "Knight", 180, 60, 45, 30, 5, 0));
                enemies.add(new Enemy("Shadow Assassin", "Assassin", 150, 70, 25, 60, 10, 0));
                enemies.add(new Boss("Fallen Paladin", "Knight", 320, 70, 55, 40, 10, 0));
            }
            default -> enemies.add(new Boss("The Usurper", "Final Boss", 450, 85, 60, 50, 15, 0));
        }
        setExperienceRewards(level, enemies);
        return enemies;
    }

    // tutorial and final level: no experience
    // levels 1-4: the normal enemies share one level's worth, and the boss gives one more level
    private static void setExperienceRewards(int level, ArrayList<Enemy> enemies) {
        if (level == TUTORIAL || level == Game.FINAL_LEVEL) {
            return;
        }
        int normalEnemies = 0;
        for (Enemy e : enemies) {
            if (!(e instanceof Boss)) normalEnemies++;
        }
        for (Enemy e : enemies) {
            if (e instanceof Boss) {
                e.rewards(PlayerCharacter.XP_PER_LEVEL);
            } else {
                e.rewards(PlayerCharacter.XP_PER_LEVEL / normalEnemies);
            }
        }
    }
}
