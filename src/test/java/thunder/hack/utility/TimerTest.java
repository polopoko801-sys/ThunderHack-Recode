package thunder.hack.utility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimerTest {

    @Test
    void freshTimer_hasNotPassedMs() {
        Timer timer = new Timer();
        assertFalse(timer.passedMs(500));
    }

    @Test
    void freshTimer_hasNotPassedSeconds() {
        Timer timer = new Timer();
        assertFalse(timer.passedS(1.0));
    }

    @Test
    void passedMs_afterSetMs_returnsTrue() {
        Timer timer = new Timer();
        timer.setMs(1000);
        assertTrue(timer.passedMs(999));
    }

    @Test
    void passedS_afterSetMs_returnsTrue() {
        Timer timer = new Timer();
        timer.setMs(2000);
        assertTrue(timer.passedS(1.9));
    }

    @Test
    void reset_clearsElapsedTime() {
        Timer timer = new Timer();
        timer.setMs(5000);
        timer.reset();
        assertFalse(timer.passedMs(100));
    }

    @Test
    void getPassedTimeMs_afterSetMs_isAccurate() {
        Timer timer = new Timer();
        timer.setMs(500);
        long passed = timer.getPassedTimeMs();
        assertTrue(passed >= 500 && passed < 600,
                "Expected ~500ms, got: " + passed);
    }

    @Test
    void every_afterSetMs_returnsTrueAndResetsTimer() {
        Timer timer = new Timer();
        timer.setMs(1000);
        assertTrue(timer.every(999));
        // after auto-reset it should NOT pass immediately
        assertFalse(timer.passedMs(500));
    }

    @Test
    void every_notYetPassed_returnsFalse() {
        Timer timer = new Timer();
        assertFalse(timer.every(10000));
    }

    @Test
    void getMs_convertsNanosToMillis() {
        Timer timer = new Timer();
        assertEquals(1L, timer.getMs(1_000_000L));
        assertEquals(0L, timer.getMs(999_999L));
        assertEquals(1000L, timer.getMs(1_000_000_000L));
    }

    @Test
    void setMs_zero_timeLooksLikeReset() {
        Timer timer = new Timer();
        timer.setMs(0);
        assertFalse(timer.passedMs(50));
    }
}
