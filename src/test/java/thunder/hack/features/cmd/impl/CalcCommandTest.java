//package thunder.hack.features.cmd.impl;
//
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class CalcCommandTest {
//
//    // --- addition ---
//
//    @Test
//    void add_twoPositives() {
//        assertEquals("8", CalcCommand.evaluateExpression("5+3"));
//    }
//
//    @Test
//    void add_withZero() {
//        assertEquals("7", CalcCommand.evaluateExpression("7+0"));
//    }
//
//    @Test
//    void add_negativeResult() {
//        assertEquals("-2", CalcCommand.evaluateExpression("-5+3"));
//    }
//
//    // --- subtraction ---
//
//    @Test
//    void subtract_positiveResult() {
//        assertEquals("6", CalcCommand.evaluateExpression("10-4"));
//    }
//
//    @Test
//    void subtract_zeroResult() {
//        assertEquals("0", CalcCommand.evaluateExpression("5-5"));
//    }
//
//    @Test
//    void subtract_negativeResult() {
//        assertEquals("-3", CalcCommand.evaluateExpression("2-5"));
//    }
//
//    // --- multiply (m) ---
//
//    @Test
//    void multiply_twoPositives() {
//        assertEquals("12", CalcCommand.evaluateExpression("3m4"));
//    }
//
//    @Test
//    void multiply_byZero() {
//        assertEquals("0", CalcCommand.evaluateExpression("99m0"));
//    }
//
//    @Test
//    void multiply_byOne() {
//        assertEquals("7", CalcCommand.evaluateExpression("7m1"));
//    }
//
//    // --- divide (d) ---
//
//    @Test
//    void divide_exactDivision() {
//        assertEquals("5", CalcCommand.evaluateExpression("10d2"));
//    }
//
//    @Test
//    void divide_integerTruncation() {
//        // 7 / 2 = 3 in integer division
//        assertEquals("3", CalcCommand.evaluateExpression("7d2"));
//    }
//
//    @Test
//    void divide_byItself_returnsOne() {
//        assertEquals("1", CalcCommand.evaluateExpression("42d42"));
//    }
//
//    // --- edge cases ---
//
//    @Test
//    void divide_byZero_throwsArithmeticException() {
//        assertThrows(ArithmeticException.class,
//                () -> CalcCommand.evaluateExpression("5d0"));
//    }
//
//    @Test
//    void noOperator_throwsIllegalArgumentException() {
//        assertThrows(IllegalArgumentException.class,
//                () -> CalcCommand.evaluateExpression("123"));
//    }
//
//    @Test
//    void largeNumbers() {
//        assertEquals("1000000", CalcCommand.evaluateExpression("500000m2"));
//    }
//}
