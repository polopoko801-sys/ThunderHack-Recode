package thunder.hack.utility.math;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MathUtilityTest {

    // --- getDistance ---

    @Test
    void getDistance_samePoint_returnsZero() {
        assertEquals(0.0, MathUtility.getDistance(1, 2, 3, 1, 2, 3), 1e-9);
    }

    @Test
    void getDistance_knownValues() {
        // 3-4-5 right triangle on XZ plane
        assertEquals(5.0, MathUtility.getDistance(0, 0, 0, 3, 0, 4), 1e-9);
    }

    @Test
    void getDistance_negativeCoordinates() {
        assertEquals(5.0, MathUtility.getDistance(-3, 0, 0, 0, 0, 4), 1e-9);
    }

    // --- clamp ---

    @Test
    void clampInt_belowMin_returnsMin() {
        assertEquals(0, MathUtility.clamp(-5, 0, 10));
    }

    @Test
    void clampInt_aboveMax_returnsMax() {
        assertEquals(10, MathUtility.clamp(99, 0, 10));
    }

    @Test
    void clampInt_withinRange_returnsSame() {
        assertEquals(5, MathUtility.clamp(5, 0, 10));
    }

    @Test
    void clampFloat_belowMin_returnsMin() {
        assertEquals(0.0f, MathUtility.clamp(-1.0f, 0.0f, 1.0f));
    }

    @Test
    void clampFloat_aboveMax_returnsMax() {
        assertEquals(1.0f, MathUtility.clamp(5.0f, 0.0f, 1.0f));
    }

    @Test
    void clampDouble_withinRange_returnsSame() {
        assertEquals(0.5, MathUtility.clamp(0.5, 0.0, 1.0), 1e-9);
    }

    // --- round(double, int) ---

    @Test
    void roundDouble_twoPlaces() {
        assertEquals(3.14, MathUtility.round(3.14159, 2), 1e-9);
    }

    @Test
    void roundDouble_zero_places() {
        assertEquals(4.0, MathUtility.round(3.5, 0), 1e-9);
    }

    @Test
    void roundDouble_negative_value() {
        assertEquals(-3.14, MathUtility.round(-3.14159, 2), 1e-9);
    }

    // --- round(float, int) ---

    @Test
    void roundFloat_twoPlaces_floorsDown() {
        // uses FLOOR mode
        assertEquals(3.14f, MathUtility.round(3.149f, 2), 1e-4f);
    }

    @Test
    void roundFloat_negativePlaces_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> MathUtility.round(1.0f, -1));
    }

    // --- roundToDecimal ---

    @Test
    void roundToDecimal_zeroPoint_returnsFloor() {
        assertEquals(3.0, MathUtility.roundToDecimal(3.9, 0), 1e-9);
    }

    @Test
    void roundToDecimal_twoPoints() {
        assertEquals(2.57, MathUtility.roundToDecimal(2.567, 2), 1e-9);
    }

    // --- square ---

    @Test
    void square_positive() {
        assertEquals(25.0, MathUtility.square(5.0), 1e-9);
    }

    @Test
    void square_negative() {
        assertEquals(9.0, MathUtility.square(-3.0), 1e-9);
    }

    @Test
    void square_zero() {
        assertEquals(0.0, MathUtility.square(0.0), 1e-9);
    }

    // --- degToRad ---

    @Test
    void degToRad_zero() {
        assertEquals(0.0, MathUtility.degToRad(0), 1e-9);
    }

    @Test
    void degToRad_180degrees() {
        assertEquals(Math.PI, MathUtility.degToRad(180), 1e-6);
    }

    @Test
    void degToRad_360degrees() {
        assertEquals(2 * Math.PI, MathUtility.degToRad(360), 1e-6);
    }

    // --- wrap(float) ---

    @Test
    void wrap_angleInRange_unchanged() {
        assertEquals(90.0f, MathUtility.wrap(90.0f), 1e-4f);
    }

    @Test
    void wrap_above180_wrapsNegative() {
        assertEquals(-90.0f, MathUtility.wrap(270.0f), 1e-4f);
    }

    @Test
    void wrap_below_minus180_wrapsPositive() {
        assertEquals(90.0f, MathUtility.wrap(-270.0f), 1e-4f);
    }

    @Test
    void wrap_exactly360_returnsZero() {
        assertEquals(0.0f, MathUtility.wrap(360.0f), 1e-4f);
    }

    // --- lerp ---

    @Test
    void lerp_atZero_returnsStart() {
        assertEquals(10.0f, MathUtility.lerp(0.0f, 10.0f, 20.0f), 1e-4f);
    }

    @Test
    void lerp_atOne_returnsEnd() {
        assertEquals(20.0f, MathUtility.lerp(1.0f, 10.0f, 20.0f), 1e-4f);
    }

    @Test
    void lerp_atHalf_returnsMidpoint() {
        assertEquals(15.0f, MathUtility.lerp(0.5f, 10.0f, 20.0f), 1e-4f);
    }

    // --- random ---

    @Test
    void randomDouble_inRange() {
        for (int i = 0; i < 100; i++) {
            double val = MathUtility.random(5.0, 10.0);
            assertTrue(val >= 5.0 && val < 10.0,
                    "Expected value in [5, 10), got: " + val);
        }
    }

    @Test
    void randomFloat_inRange() {
        for (int i = 0; i < 100; i++) {
            float val = MathUtility.random(0.0f, 1.0f);
            assertTrue(val >= 0.0f && val < 1.0f,
                    "Expected value in [0, 1), got: " + val);
        }
    }

    // --- sortByValue ---

    @Test
    void sortByValue_ascending() {
        Map<String, Integer> map = Map.of("a", 3, "b", 1, "c", 2);
        LinkedHashMap<String, Integer> sorted = MathUtility.sortByValue(map, false);
        int[] values = sorted.values().stream().mapToInt(Integer::intValue).toArray();
        assertArrayEquals(new int[]{1, 2, 3}, values);
    }

    @Test
    void sortByValue_descending() {
        Map<String, Integer> map = Map.of("a", 3, "b", 1, "c", 2);
        LinkedHashMap<String, Integer> sorted = MathUtility.sortByValue(map, true);
        int[] values = sorted.values().stream().mapToInt(Integer::intValue).toArray();
        assertArrayEquals(new int[]{3, 2, 1}, values);
    }

//    @Test
//    void sortByValue_emptyMap_returnsEmpty() {
//        assertTrue(MathUtility.sortByValue(Map.of(), false).isEmpty());
//    }
}
