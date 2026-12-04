import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CharacterCreationTest {
    @Test
    public void warriorCreationTest() {
        Warrior w = new Warrior("Test");
        assertEquals("Test", w.Name);
        assertEquals("Warrior", w.ClassName);
        assertEquals(150, w.maxHealth);
        assertEquals(150, w.currHealth);
        assertEquals(50, w.Str);
        assertEquals(30, w.Def);
        assertEquals(30, w.Speed);
        assertEquals(5, w.Luck);
        assertEquals(10, w.Faith);
    }
}
