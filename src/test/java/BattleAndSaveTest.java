import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;

public class BattleAndSaveTest {

    // uses Attack the given number of times
    private void attack(PlayerCharacter p, int times) {
        for (int i = 0; i < times; i++) {
            p.useAbility(p.getAbility("Attack"));
        }
    }

    @Test
    public void everyCharacterStartsWithOnlyAttack() {
        Samurai s = new Samurai("Test");
        assertTrue(s.hasAbility("Attack"));
        assertFalse(s.hasAbility("Block"));
        assertFalse(s.hasAbility("Dodge"));
        assertEquals(1, s.abilities.size());
    }

    @Test
    public void fourAttacksUnlockBlock() {
        Guardian g = new Guardian("Test");
        attack(g, 3);
        assertFalse(g.hasAbility("Block"));
        attack(g, 1);
        assertTrue(g.hasAbility("Block"));
        assertFalse(g.hasAbility("Dodge"));
    }

    @Test
    public void tenAttacksUnlockDodge() {
        Wildcard w = new Wildcard("Test");
        attack(w, 9);
        assertFalse(w.hasAbility("Dodge"));
        attack(w, 1);
        assertTrue(w.hasAbility("Dodge"));
    }

    @Test
    public void blockingTwiceUnlocksParry() {
        Warrior w = new Warrior("Test");
        attack(w, 4);                       // unlocks Block
        w.useAbility(w.getAbility("Block"));
        assertFalse(w.hasAbility("Parry"));
        w.useAbility(w.getAbility("Block"));
        assertTrue(w.hasAbility("Parry"));
    }

    @Test
    public void dodgingTwiceUnlocksCounterattack() {
        Samurai s = new Samurai("Test");
        attack(s, 10);                      // unlocks Dodge
        s.useAbility(s.getAbility("Dodge"));
        s.useAbility(s.getAbility("Dodge"));
        assertTrue(s.hasAbility("Counterattack"));
    }

    @Test
    public void enemiesDoNotUnlockAbilities() {
        Enemy e = new Enemy("Goblin", "Goblin", 100, 30, 10, 20, 5, 0);
        e.useAbility(e.getAbility("Block"));
        e.useAbility(e.getAbility("Block"));
        assertFalse(e.hasAbility("Parry"));
    }

    @Test
    public void cooldownCountsDown() {
        Ability parry = new Ability("Parry", 3);
        parry.use();
        parry.tick();                       // end of the round it was used
        for (int round = 1; round <= 3; round++) {
            assertFalse(parry.isReady());   // unavailable for the next 3 rounds
            parry.tick();
        }
        assertTrue(parry.isReady());
    }

    @Test
    public void blockAndDodgeCantBeUsedTwiceInARow() {
        Warrior w = new Warrior("Test");
        attack(w, 10);                      // unlocks Block and Dodge
        w.tickCooldowns();
        Ability block = w.getAbility("Block");
        Ability dodge = w.getAbility("Dodge");
        w.useAbility(block);
        w.useAbility(dodge);
        w.tickCooldowns();                  // end of round
        assertFalse(block.isReady());
        assertFalse(dodge.isReady());
        w.tickCooldowns();                  // next round over
        assertTrue(block.isReady());
        assertTrue(dodge.isReady());
    }

    @Test
    public void attackHasNoCooldown() {
        Warrior w = new Warrior("Test");
        Ability attack = w.getAbility("Attack");
        w.useAbility(attack);
        w.tickCooldowns();
        assertTrue(attack.isReady());
    }

    @Test
    public void enemyNeverPicksBlockOnCooldown() {
        Enemy e = new Enemy("Goblin", "Goblin", 100, 30, 10, 20, 5, 0);
        Warrior w = new Warrior("Test");
        e.currHealth = 10;                  // low health makes it want to block
        e.useAbility(e.getAbility("Block"));
        e.tickCooldowns();
        java.util.Random rng = new java.util.Random(1);
        for (int i = 0; i < 100; i++) {
            assertEquals("Attack", e.chooseAction(w, rng).name);
        }
    }

    @Test
    public void damageIsNeverBelowMinimum() {
        Guardian g = new Guardian("Test");
        Enemy tank = new Enemy("Wall", "Wall", 100, 1, 999, 1, 0, 0);
        assertEquals(5, Battle.baseDamage(g, tank));
    }

    @Test
    public void healthNeverGoesBelowZero() {
        Warrior w = new Warrior("Test");
        w.takeDamage(1000);
        assertEquals(0, w.currHealth);
        assertFalse(w.isAlive());
    }

    @Test
    public void saveAndLoadKeepsCharacter() {
        String file = "test_save.txt";
        Zealot z = new Zealot("Abel");
        attack(z, 4);                       // unlocks Block
        z.useAbility(z.getAbility("Block"));
        z.useAbility(z.getAbility("Block"));   // unlocks Parry
        assertTrue(SaveManager.save(z, 2, file));

        SaveManager.SaveData data = SaveManager.load(file);
        assertNotNull(data);
        assertEquals(2, data.level);
        assertEquals("Abel", data.player.Name);
        assertEquals("Zealot", data.player.ClassName);
        assertEquals(50, data.player.Faith);
        assertTrue(data.player.hasAbility("Block"));
        assertTrue(data.player.hasAbility("Parry"));
        assertFalse(data.player.hasAbility("Dodge"));
        assertTrue(data.player instanceof Zealot);
        new File(file).delete();
    }

    @Test
    public void outlanderPointsAreMultiplied() {
        // 3 strength points, 2 defense, 4 speed, 3 luck
        Outlander o = Outlander.fromPoints("Test", 3, 2, 4, 3);
        assertEquals(30, o.Str);
        assertEquals(20, o.Def);
        assertEquals(40, o.Speed);
        assertEquals(15, o.Luck);
    }

    @Test
    public void outlanderStatIsCappedAtFivePoints() {
        Outlander.statPoints = 8;
        // tries to put 8 points into strength (rejected), then puts 5
        Scanner fakeInput = new Scanner("8\n5\n");
        int strength = Outlander.allocateStats(fakeInput, 1);
        assertEquals(6, strength);              // 1 starting point + 5
        assertEquals(3, Outlander.statPoints);  // 8 - 5 left
    }

    @Test
    public void everyOutlanderPointMustBeSpent() {
        Outlander.statPoints = 8;
        // 0 strength, 0 defense, 0 speed -> speed must take at least 3, luck gets the rest
        Scanner fakeInput = new Scanner("0\n0\n0\n3\n");
        Outlander.allocateStats(fakeInput, 1);
        Outlander.allocateStats(fakeInput, 2);
        int speed = Outlander.allocateStats(fakeInput, 3);   // 0 is rejected, 3 accepted
        int luck = Outlander.allocateStats(fakeInput, 4);    // remaining 5 added automatically
        assertEquals(4, speed);
        assertEquals(6, luck);
        assertEquals(0, Outlander.statPoints);
    }

    @Test
    public void strongestPossibleOutlanderIsNotBroken() {
        // the most anyone can put in one stat is 1 + 5 points
        Outlander o = Outlander.fromPoints("Test", 1 + Outlander.MAX_POINTS_PER_STAT, 1, 1 + 3, 1);
        assertEquals(60, o.Str);
        assertTrue(o.Str <= 60);
    }

    @Test
    public void charactersStartAtLevelOne() {
        Zealot z = new Zealot("Test");
        assertEquals(1, z.Level);
        assertEquals(0, z.experience);
    }

    @Test
    public void hundredExperienceLevelsUp() {
        Warrior w = new Warrior("Test");
        assertEquals(0, w.gainExperience(50));
        assertEquals(1, w.Level);
        assertEquals(1, w.gainExperience(50));
        assertEquals(2, w.Level);
        assertEquals(0, w.experience);
    }

    @Test
    public void statPointAddsOneOutlanderPoint() {
        Warrior w = new Warrior("Test");
        w.applyStatPoint(1);
        assertEquals(60, w.Str);
        w.applyStatPoint(4);
        assertEquals(10, w.Luck);
    }

    @Test
    public void tutorialGivesNoExperience() {
        for (Enemy e : Levels.enemiesFor(Levels.TUTORIAL, false)) {
            assertEquals(0, e.experienceReward);
        }
    }

    @Test
    public void normalEnemiesGiveOneLevelPerLevel() {
        for (int level = 1; level <= 4; level++) {
            int total = 0;
            for (Enemy e : Levels.enemiesFor(level, false)) {
                if (!(e instanceof Boss)) total += e.experienceReward;
            }
            assertEquals(PlayerCharacter.XP_PER_LEVEL, total);
        }
    }

    @Test
    public void saveAndLoadKeepsLevelAndExperience() {
        String file = "test_save_level.txt";
        Samurai s = new Samurai("Kenji");
        s.gainExperience(150);              // level 2 with 50 XP
        assertTrue(SaveManager.save(s, 1, file));
        SaveManager.SaveData data = SaveManager.load(file);
        assertNotNull(data);
        assertEquals(2, data.player.Level);
        assertEquals(50, data.player.experience);
        new File(file).delete();
    }

    @Test
    public void loadingMissingFileReturnsNull() {
        assertNull(SaveManager.load("does_not_exist.txt"));
    }
}
