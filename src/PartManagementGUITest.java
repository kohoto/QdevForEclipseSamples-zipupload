import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;

public class PartManagementGUITest {
    private PartManagementGUI gui;

    @BeforeEach
    void setUp() {
        gui = new PartManagementGUI();
    }

    @Test
    void testAddPart() {
        gui.parts.put("P001", new Part("P001", "テスト部品", "テスト", 10, 100.0));
        assertTrue(gui.parts.containsKey("P001"));
        assertEquals("テスト部品", gui.parts.get("P001").getName());
    }

    @Test
    void testDeletePart() {
        gui.parts.put("P001", new Part("P001", "テスト部品", "テスト", 10, 100.0));
        gui.parts.remove("P001");
        assertFalse(gui.parts.containsKey("P001"));
    }

    @Test
    void testPartsMapInitialization() {
        assertNotNull(gui.parts);
        assertTrue(gui.parts.isEmpty());
    }
}