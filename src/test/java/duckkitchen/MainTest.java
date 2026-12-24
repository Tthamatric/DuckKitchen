package duckkitchen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void thePictureKeepsItsShapeInsideTheWindow() {
        assertEquals(1.0, Main.fit(960, 540));
        assertEquals(2.0, Main.fit(1920, 1080));
        assertEquals(1.0, Main.fit(1600, 540)); // wide window: bars left and right
        assertEquals(0.5, Main.fit(480, 900)); // tall window: bars above and below
    }
}
