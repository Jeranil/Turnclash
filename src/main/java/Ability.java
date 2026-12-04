public class Ability {
    String name;
    int cooldown;   // how many rounds the ability can't be used after it is used
    int turnsLeft;  // turns until it can be used again (0 = ready)

    public Ability(String name) {
        this(name, 0);
    }

    public Ability(String name, int cooldown) {
        this.name = name;
        this.cooldown = cooldown;
        this.turnsLeft = 0;
    }

    public boolean isReady() {
        return turnsLeft == 0;
    }

    // starts the cooldown
    // +1 because tick() runs at the end of the same round the ability was used
    public void use() {
        if (cooldown > 0) {
            turnsLeft = cooldown + 1;
        }
    }

    // called once at the end of every round
    public void tick() {
        if (turnsLeft > 0) {
            turnsLeft--;
        }
    }
}
