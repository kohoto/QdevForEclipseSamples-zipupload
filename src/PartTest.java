import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class PartTest {
    private Part part;

    @BeforeEach
    void setUp() {
        part = new Part("P001", "ネジ", "金具", 100, 10.5);
    }

    @Test
    void testConstructor() {
        assertEquals("P001", part.getId());
        assertEquals("ネジ", part.getName());
        assertEquals("金具", part.getCategory());
        assertEquals(100, part.getQuantity());
        assertEquals(10.5, part.getPrice());
    }

    @Test
    void testSetQuantity() {
        part.setQuantity(200);
        assertEquals(200, part.getQuantity());
    }

    @Test
    void testToTableRow() {
        Object[] row = part.toTableRow();
        assertEquals(5, row.length);
        assertEquals("P001", row[0]);
        assertEquals("ネジ", row[1]);
        assertEquals("金具", row[2]);
        assertEquals(100, row[3]);
        assertEquals(10.5, row[4]);
    }
}