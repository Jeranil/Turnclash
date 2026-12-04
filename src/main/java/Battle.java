import java.util.Random;
import java.util.Scanner;

/*
 * One fight between the player and one enemy.
 * Each round both sides pick an action at the same time.
 * Defensive actions (Block, Dodge, Parry, Counterattack) take effect for the whole round,
 * then attacks happen in speed order (fastest first, player wins ties).
 */
public class Battle {
    // ANSI color codes (work in the IntelliJ console and Windows Terminal)
    public static final String RED = "\u001B[31m";
    public static final String RESET = "\u001B[0m";

    private Scanner input;
    private PlayerCharacter player;
    private Enemy enemy;
    private Random rng;
    private int round = 1;

    public Battle(Scanner input, PlayerCharacter player, Enemy enemy, Random rng) {
        this.input = input;
        this.player = player;
        this.enemy = enemy;
        this.rng = rng;
    }

    // returns true if the player wins
    public boolean fight() {
        System.out.printf("%n=== A %s appears! ===%n", enemy.Name);
        while (player.isAlive() && enemy.isAlive()) {
            printStatus();
            Ability playerAction = choosePlayerAction();
            Ability enemyAction = enemy.chooseAction(player, rng);
            System.out.println();
            resolveRound(playerAction, enemyAction);
            player.tickCooldowns();
            enemy.tickCooldowns();
            round++;
        }

        if (player.isAlive()) {
            System.out.printf("%n%s is defeated! You win the battle.%n", enemy.Name);
            return true;
        }
        System.out.printf("%n%s has fallen...%n", player.Name);
        return false;
    }

    private void printStatus() {
        System.out.printf("%n--- Round %d ---%n", round);
        System.out.printf("%-24s HP %d/%d%n", player.Name + " (" + player.ClassName + " Lv" + player.Level + ")", player.currHealth, player.maxHealth);
        System.out.printf("%-24s HP %d/%d%n", enemy.Name, enemy.currHealth, enemy.maxHealth);
    }

    private Ability choosePlayerAction() {
        while (true) {
            System.out.println("Choose your action:");
            for (int i = 0; i < player.abilities.size(); i++) {
                Ability a = player.abilities.get(i);
                if (a.isReady()) {
                    System.out.printf("%d) %s%n", i + 1, a.name);
                } else {
                    // abilities on cooldown are shown in red
                    System.out.printf(RED + "%d) %s (ready in %d turn%s)" + RESET + "%n", i + 1, a.name, a.turnsLeft, a.turnsLeft == 1 ? "" : "s");
                }
            }
            int choice = InputHelper.readInt(input, 1, player.abilities.size());
            Ability a = player.abilities.get(choice - 1);
            if (a.isReady()) {
                return a;
            }
            System.out.printf(RED + "%s is still on cooldown." + RESET + "%n", a.name);
        }
    }

    private void resolveRound(Ability playerAction, Ability enemyAction) {
        announceStance(player, playerAction);
        announceStance(enemy, enemyAction);

        // faster character attacks first, player wins ties
        boolean playerFirst = player.Speed >= enemy.Speed;
        Characters first = playerFirst ? player : enemy;
        Characters second = playerFirst ? enemy : player;
        Ability firstAction = playerFirst ? playerAction : enemyAction;
        Ability secondAction = playerFirst ? enemyAction : playerAction;

        if (isAttack(firstAction)) {
            performAttack(first, firstAction, second, secondAction);
        }
        if (second.isAlive() && first.isAlive() && isAttack(secondAction)) {
            performAttack(second, secondAction, first, firstAction);
        }

        // a parry or counter only works against an attack
        explainWastedCounter(player, playerAction, enemy, enemyAction);
        explainWastedCounter(enemy, enemyAction, player, playerAction);

        // record uses last so an unlock message shows after the round
        player.useAbility(playerAction);
        enemy.useAbility(enemyAction);
    }

    private void announceStance(Characters c, Ability action) {
        switch (action.name) {
            case "Block" -> System.out.printf("%s raises their guard.%n", c.Name);
            case "Dodge" -> System.out.printf("%s gets ready to dodge.%n", c.Name);
            case "Parry" -> System.out.printf("%s readies a parry.%n", c.Name);
            case "Counterattack" -> System.out.printf("%s watches for an opening to counter.%n", c.Name);
            default -> { }
        }
    }

    private void explainWastedCounter(Characters c, Ability action, Characters other, Ability otherAction) {
        boolean waitsForAttack = action.name.equals("Parry") || action.name.equals("Counterattack");
        if (waitsForAttack && c.isAlive() && other.isAlive() && !isAttack(otherAction)) {
            System.out.printf("%s didn't attack, so %s's %s had nothing to catch.%n", other.Name, c.Name, action.name);
        }
    }

    private boolean isAttack(Ability a) {
        return a.name.equals("Attack") || a.name.equals("Heavy Strike");
    }

    private void performAttack(Characters attacker, Ability action, Characters defender, Ability defense) {
        int damage = rollDamage(attacker, defender);
        if (action.name.equals("Heavy Strike")) {
            damage *= 2;
            System.out.printf("%s unleashes a Heavy Strike!%n", attacker.Name);
        }

        switch (defense.name) {
            case "Dodge" -> {
                int chance = Math.max(10, Math.min(80, 40 + defender.Speed - attacker.Speed));
                if (rng.nextInt(100) < chance) {
                    System.out.printf("%s dodges the attack!%n", defender.Name);
                    return;
                }
                System.out.printf("%s tries to dodge but is too slow!%n", defender.Name);
            }
            case "Counterattack" -> {
                int counter = rollDamage(defender, attacker) * 3 / 2;
                attacker.takeDamage(counter);
                System.out.printf("%s sidesteps and counters for %d damage!%n", defender.Name, counter);
                return;
            }
            case "Parry" -> {
                int reflected = damage / 2;
                attacker.takeDamage(reflected);
                System.out.printf("%s parries the blow and reflects %d damage!%n", defender.Name, reflected);
                return;
            }
            case "Block" -> {
                damage /= 2;
                System.out.printf("%s blocks, halving the damage.%n", defender.Name);
            }
            default -> { }
        }

        defender.takeDamage(damage);
        System.out.printf("%s hits %s for %d damage.%n", attacker.Name, defender.Name, damage);
    }

    // damage before randomness and defenses
    public static int baseDamage(Characters attacker, Characters defender) {
        return Math.max(5, attacker.Str - defender.Def / 2);
    }

    // base damage +/- 10%, with a Luck% chance of a critical hit (x1.5)
    private int rollDamage(Characters attacker, Characters defender) {
        int base = baseDamage(attacker, defender);
        int variance = base / 10;
        int damage = base - variance + rng.nextInt(2 * variance + 1);
        if (rng.nextInt(100) < attacker.Luck) {
            damage = damage * 3 / 2;
            System.out.println("Critical hit!");
        }
        return damage;
    }
}
