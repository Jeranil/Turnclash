import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

/*
 * Saves the player and the next level to a plain text file (key=value lines)
 * in the folder the game is run from.
 */
public class SaveManager {
    public static final String SAVE_FILE = "turnclash_save.txt";

    public static class SaveData {
        PlayerCharacter player;
        int level;
    }

    public static boolean save(PlayerCharacter player, int nextLevel) {
        return save(player, nextLevel, SAVE_FILE);
    }

    public static boolean save(PlayerCharacter player, int nextLevel, String fileName) {
        Properties data = new Properties();
        data.setProperty("level", String.valueOf(nextLevel));
        data.setProperty("name", player.Name);
        data.setProperty("class", player.ClassName);
        data.setProperty("characterLevel", String.valueOf(player.Level));
        data.setProperty("experience", String.valueOf(player.experience));
        data.setProperty("maxHealth", String.valueOf(player.maxHealth));
        data.setProperty("strength", String.valueOf(player.Str));
        data.setProperty("defense", String.valueOf(player.Def));
        data.setProperty("speed", String.valueOf(player.Speed));
        data.setProperty("luck", String.valueOf(player.Luck));
        data.setProperty("faith", String.valueOf(player.Faith));

        // unlocked abilities (everything after Attack), as name:cooldown
        StringBuilder unlocked = new StringBuilder();
        for (int i = 1; i < player.abilities.size(); i++) {
            Ability a = player.abilities.get(i);
            if (unlocked.length() > 0) unlocked.append(",");
            unlocked.append(a.name).append(":").append(a.cooldown);
        }
        data.setProperty("unlocked", unlocked.toString());

        // ability use counts, as name:count
        StringBuilder uses = new StringBuilder();
        for (Map.Entry<String, Integer> e : player.timesUsed.entrySet()) {
            if (uses.length() > 0) uses.append(",");
            uses.append(e.getKey()).append(":").append(e.getValue());
        }
        data.setProperty("uses", uses.toString());

        try (FileWriter writer = new FileWriter(fileName)) {
            data.store(writer, "Turnclash save file");
            System.out.println("Game saved to " + fileName);
            return true;
        } catch (IOException e) {
            System.out.println("Could not save the game: " + e.getMessage());
            return false;
        }
    }

    public static SaveData load() {
        return load(SAVE_FILE);
    }

    // returns null if there is no save or it can't be read
    public static SaveData load(String fileName) {
        if (!new File(fileName).exists()) {
            System.out.println("No save file found. Start a new game first.");
            return null;
        }
        Properties data = new Properties();
        try (FileReader reader = new FileReader(fileName)) {
            data.load(reader);

            String name = data.getProperty("name");
            String className = data.getProperty("class");
            PlayerCharacter player = createPlayer(className, name);
            player.maxHealth = Integer.parseInt(data.getProperty("maxHealth"));
            player.currHealth = player.maxHealth;
            player.Str = Integer.parseInt(data.getProperty("strength"));
            player.Def = Integer.parseInt(data.getProperty("defense"));
            player.Speed = Integer.parseInt(data.getProperty("speed"));
            player.Luck = Integer.parseInt(data.getProperty("luck"));
            player.Faith = Integer.parseInt(data.getProperty("faith"));
            player.Level = Integer.parseInt(data.getProperty("characterLevel", "1"));
            player.experience = Integer.parseInt(data.getProperty("experience", "0"));

            String unlocked = data.getProperty("unlocked", "");
            if (!unlocked.isEmpty()) {
                for (String entry : unlocked.split(",")) {
                    String[] parts = entry.split(":");
                    player.abilities.add(new Ability(parts[0], Integer.parseInt(parts[1])));
                }
            }
            String uses = data.getProperty("uses", "");
            if (!uses.isEmpty()) {
                for (String entry : uses.split(",")) {
                    String[] parts = entry.split(":");
                    player.timesUsed.put(parts[0], Integer.parseInt(parts[1]));
                }
            }

            SaveData save = new SaveData();
            save.player = player;
            save.level = Integer.parseInt(data.getProperty("level"));
            return save;
        } catch (IOException | RuntimeException e) {
            System.out.println("The save file could not be read: " + e.getMessage());
            return null;
        }
    }

    private static PlayerCharacter createPlayer(String className, String name) {
        return switch (className) {
            case "Warrior" -> new Warrior(name);
            case "Guardian" -> new Guardian(name);
            case "Wildcard" -> new Wildcard(name);
            case "Samurai" -> new Samurai(name);
            case "Zealot" -> new Zealot(name);
            case "Outlander" -> new Outlander(name, "Outlander", 150, 1, 1, 1, 1, 10);  // stats are overwritten after
            default -> throw new IllegalArgumentException("Unknown class " + className);
        };
    }
}
