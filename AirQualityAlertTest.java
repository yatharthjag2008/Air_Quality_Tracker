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

    // Good air is fine for everyone, even a sensitive person doing intense activity
    @Test
    void activityAdviceGoodAirIsFine() {
        assertEquals("The air should be fine for intense activity outside.",
                AirQualityAlert.activityAdvice(40, "intense", true));
    }

    // An AQI of 120 is fine for most people doing moderate activity, but a sensitive person should take it easier
    @Test
    void activityAdviceSensitiveIsMoreCareful() {
        assertEquals("Take it easier: shorten your moderate activity outside or take more breaks.",
                AirQualityAlert.activityAdvice(120, "moderate", true));
    }
}
