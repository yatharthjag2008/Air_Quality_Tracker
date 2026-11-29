import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// JUnit tests for the methods that don't need the internet
class AirQualityAlertTest {

    // 50 is the highest AQI that still counts as Good
    @Test
    void describeAqiWorks() {
        assertEquals("Good", AirQualityAlert.describeAqi(50));
    }

    // 301 is the lowest AQI that counts as Hazardous
    @Test
    void healthTipWorks() {
        assertEquals("Stay indoors and avoid all activity outside.", AirQualityAlert.healthTip(301));
    }

    // An AQI equal to the warning level counts as safe
    @Test
    void isAboveWarningLevelWorks() {
        assertFalse(AirQualityAlert.isAboveWarningLevel(100, 100));
    }
}
