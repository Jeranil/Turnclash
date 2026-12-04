import java.util.ArrayList;
import java.util.HashMap;

public class Characters {
    String Name;
    String ClassName;
    int Level;
    int currHealth;
    int maxHealth;
    int Str;        //strength value
    int Def;        //defense value
    int Speed;
    int Luck;
    int Faith;
    ArrayList<Ability> abilities;
    HashMap<String, Integer> timesUsed;     // how many times each ability has been used (for unlocks)

    public Characters (String name, String className, int health, int strength, int defense, int speed, int luck, int faith) {
        Name = name;
        ClassName = className;
        maxHealth = health;
        currHealth = maxHealth;
        Str = strength;
        Def = defense;
        Speed = speed;
        Luck = luck;
        Faith = faith;
        abilities = new ArrayList<>();
        timesUsed = new HashMap<>();

        // every character starts with Attack; players unlock the rest by using it
        abilities.add(new Ability("Attack"));       // no cooldown
    }

    public void newAbility(String ability) {
        newAbility(ability, 0);
    }

    public void newAbility(String ability, int cooldown) {
        System.out.println("New ability unlocked: " + ability);
        abilities.add(new Ability(ability, cooldown));
    }

    public boolean hasAbility(String name) {
        return getAbility(name) != null;
    }

    public Ability getAbility(String name) {
        for (Ability a : abilities) {
            if (a.name.equals(name)) {
                return a;
            }
        }
        return null;
    }

    // records a use, starts the cooldown and checks for unlocks
    public void useAbility(Ability a) {
        a.use();
        int count = timesUsed.getOrDefault(a.name, 0) + 1;
        timesUsed.put(a.name, count);
        checkUnlocks(a.name, count);
    }

    // overridden by PlayerCharacter (enemies don't unlock abilities)
    protected void checkUnlocks(String abilityName, int count) {
    }

    public void tickCooldowns() {
        for (Ability a : abilities) {
            a.tick();
        }
    }

    public boolean isAlive() {
        return currHealth > 0;
    }

    public void takeDamage(int damage) {
        currHealth = Math.max(0, currHealth - damage);
        afterDamage();
    }

    // overridden by Boss for its enrage
    protected void afterDamage() {
    }

    public void heal(int amount) {
        currHealth = Math.min(maxHealth, currHealth + amount);
    }

    public void fullHeal() {
        currHealth = maxHealth;
    }
}
