import java.util.Random;

public class Enemy extends Characters {
    int experienceReward = 0;   // experience the player gets for beating this enemy

    public Enemy(String name, String className, int health, int strength, int defense, int speed, int luck, int faith) {
        super(name, className, health, strength, defense, speed, luck, faith);
        abilities.add(new Ability("Block", 1));     // can't block two rounds in a row
        abilities.add(new Ability("Dodge", 1));
    }

    // sets the experience reward and returns this enemy (so it can be used inline)
    public Enemy rewards(int experience) {
        experienceReward = experience;
        return this;
    }

    // picks the action that fits the situation best
    public Ability chooseAction(Characters player, Random rng) {
        Ability attack = getAbility("Attack");
        Ability block = getAbility("Block");

        // if an attack would finish the player, always attack
        if (player.currHealth <= Battle.baseDamage(this, player)) {
            return attack;
        }
        // low on health: defend more often (if block isn't on cooldown)
        if (block.isReady() && currHealth <= maxHealth * 30 / 100 && rng.nextInt(100) < 50) {
            return block;
        }
        // otherwise mostly attack, sometimes guard
        if (block.isReady() && rng.nextInt(100) < 20) {
            return block;
        }
        return attack;
    }
}
