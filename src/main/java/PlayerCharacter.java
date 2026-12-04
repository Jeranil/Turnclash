public abstract class PlayerCharacter extends Characters {
    // uses needed to unlock each ability (the same for every class for now)
    public static final int ATTACKS_FOR_BLOCK = 4;
    public static final int ATTACKS_FOR_DODGE = 10;
    public static final int UNLOCK_USES = 2;        // blocks for Parry, dodges for Counterattack

    public static final int XP_PER_LEVEL = 100;
    int experience = 0;     // experience toward the next level

    public PlayerCharacter(String name, String className, int health, int strength, int defense, int speed, int luck, int faith) {
        super(name, className, health, strength, defense, speed, luck, faith);
        Level = 1;
    }

    // adds experience and returns how many times the character leveled up
    public int gainExperience(int amount) {
        experience += amount;
        int levelsGained = 0;
        while (experience >= XP_PER_LEVEL) {
            experience -= XP_PER_LEVEL;
            Level++;
            levelsGained++;
        }
        return levelsGained;
    }

    // spends one stat point, worth the same as an Outlander point
    // 1 = strength, 2 = defense, 3 = speed, 4 = luck
    public void applyStatPoint(int stat) {
        if (stat == 1) {
            Str += Outlander.STAT_MULTIPLIER;
        } else if (stat == 2) {
            Def += Outlander.STAT_MULTIPLIER;
        } else if (stat == 3) {
            Speed += Outlander.STAT_MULTIPLIER;
        } else {
            Luck += Outlander.LUCK_MULTIPLIER;
        }
    }

    // attack -> block and dodge, block -> parry, dodge -> counterattack
    @Override
    protected void checkUnlocks(String abilityName, int count) {
        if (abilityName.equals("Attack") && count >= ATTACKS_FOR_BLOCK && !hasAbility("Block")) {
            newAbility("Block", 1);
        }
        if (abilityName.equals("Attack") && count >= ATTACKS_FOR_DODGE && !hasAbility("Dodge")) {
            newAbility("Dodge", 1);
        }
        if (abilityName.equals("Block") && count >= UNLOCK_USES && !hasAbility("Parry")) {
            newAbility("Parry", 3);
        } else if (abilityName.equals("Dodge") && count >= UNLOCK_USES && !hasAbility("Counterattack")) {
            newAbility("Counterattack", 3);
        }
    }
}
