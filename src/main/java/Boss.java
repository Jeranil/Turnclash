import java.util.Random;

public class Boss extends Enemy {
    boolean enraged = false;

    public Boss(String name, String className, int health, int strength, int defense, int speed, int luck, int faith) {
        super(name, className, health, strength, defense, speed, luck, faith);
        abilities.add(new Ability("Heavy Strike", 3));  // double damage, 3 turn cooldown
    }

    @Override
    public Ability chooseAction(Characters player, Random rng) {
        // finish the player off if possible
        if (player.currHealth <= Battle.baseDamage(this, player)) {
            return getAbility("Attack");
        }
        Ability heavy = getAbility("Heavy Strike");
        if (heavy.isReady()) {
            return heavy;
        }
        return super.chooseAction(player, rng);
    }

    // once below half health the boss gets stronger
    @Override
    protected void afterDamage() {
        if (!enraged && isAlive() && currHealth <= maxHealth / 2) {
            enraged = true;
            Str += Str / 4;
            System.out.printf("%s becomes enraged! Its attacks grow stronger.%n", Name);
        }
    }
}
