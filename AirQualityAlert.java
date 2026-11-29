import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;


public class AirQualityAlert {

    // If a server hasn't answered in 10 seconds, it's probably down or the internet is out.
    // Giving up then is better than leaving the user staring at a frozen screen.
    // Each request below uses the same 10 seconds as its limit for getting an answer back.
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final Gson gson = new Gson();

    record Location(String status, String message, String city, double lat, double lon) {}

    // usAqi is an Integer instead of an int so a missing reading comes through as null and we can catch it.
    // An int would quietly turn a missing reading into 0, which looks like perfectly clean air.
    record CurrentReading(@SerializedName("us_aqi") Integer usAqi) {}

    record AirQuality(CurrentReading current) {}

    public static void main(String[] args) {
        String locationJson = getUserLocation();
        Location location = parseCoordinates(locationJson);
        IO.println("You're near " + location.city() + " (" + location.lat() + ", " + location.lon() + ")");

        String airQualityJson = fetchAirQuality(location.lat(), location.lon());
        int aqi = parseAqi(airQualityJson);
        IO.println("Current US AQI: " + aqi);

        int warningLevel = askWarningLevel();
        String activity = askActivityLevel();
        boolean sensitive = askSensitive();

        boolean aboveWarningLevel = isAboveWarningLevel(aqi, warningLevel);

        if (aboveWarningLevel) {
            showWarning(aqi, warningLevel);
        } else {
            showSafe(aqi, warningLevel);
        }

        IO.println("Advice: " + activityAdvice(aqi, activity, sensitive));
    }

    // Finds roughly where the user is from their IP address, so they never have to type in a location
    public static String getUserLocation() {
        try {
            // IP-API's free plan only works over http, not https, so this link can't be a secure one
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://ip-api.com/json/?fields=status,message,city,lat,lon"))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                IO.println("Error: Location request failed (HTTP " + response.statusCode() + ")");
                System.exit(1);
            }

            return response.body();

        } catch (Exception e) {
            // e.getMessage() is sometimes null, so we show the kind of error instead, which is never empty.
            // Without a location there's nothing else the program can do, so it stops here instead of retrying.
            // If the internet is out, trying again right away won't help, and the user can just run it again.
            IO.println("Error: Could not get your location (" + e.getClass().getSimpleName()
                    + "). Check your internet connection and try again.");
            System.exit(1);
            return null;
        }
    }


    // Turns the location reply into a Location object.
    // If the lookup failed, it stops here so we never ask for the air quality at a made-up spot.
    public static Location parseCoordinates(String json) {
       
        Location location = gson.fromJson(json, Location.class);

        if (location == null) {
            IO.println("Error: Could not find your location - empty reply");
            System.exit(1);
        }

        if (!location.status().equals("success")) {
            IO.println("Error: Could not find your location - " + location.message());
            System.exit(1);
        }


        return location;


    }

    // Asks Open-Meteo for the air quality right where the user is.
    // We use Open-Meteo because it's free and doesn't need an API key.
    public static String fetchAirQuality(double lat, double lon) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://air-quality-api.open-meteo.com/v1/air-quality"
                            + "?latitude=" + lat + "&longitude=" + lon + "&current=us_aqi"))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                IO.println("Error: Air quality request failed (HTTP " + response.statusCode() + ")");
                System.exit(1);
            }

            return response.body();

        } catch (Exception e) {
            // Same idea as in getUserLocation: show the kind of error, since the message can be null,
            // and stop instead of retrying.
            IO.println("Error: Could not get the air quality (" + e.getClass().getSimpleName()
                    + "). Check your internet connection and try again.");
            System.exit(1);
            return null;
        }
    }

    // Pulls the AQI number out of the reply. If any part of it is missing, it stops with a clear message,
    // because guessing a number could end up telling someone that bad air is safe.
    public static int parseAqi(String json) {
        AirQuality airQuality = gson.fromJson(json, AirQuality.class);

        if (airQuality == null || airQuality.current() == null || airQuality.current().usAqi() == null) {
            IO.println("Error: No air quality reading is available for your location");
            System.exit(1);
        }

        return airQuality.current().usAqi();
    }

    // Uses the EPA's official cutoffs, so the words match what people see in weather apps and on the news
    public static String describeAqi(int aqi) {
        if (aqi <= 50) {
            return "Good";
        } else if (aqi <= 100) {
            return "Moderate";
        } else if (aqi <= 150) {
            return "Unhealthy for Sensitive Groups";
        } else if (aqi <= 200) {
            return "Unhealthy";
        } else if (aqi <= 300) {
            return "Very Unhealthy";
        } else {
            return "Hazardous";
        }
    }

    // Everyone handles bad air differently, so the user picks their own warning level.
    // It keeps asking until it gets a whole number from 0 to 500, since that's the whole AQI scale.
    public static int askWarningLevel() {
        IO.println("Pick the AQI level you want to be warned above.");
        IO.println("You can enter any whole number from 0 to 500. Here's what the ranges mean:");
        IO.println("  0 - 50    = Good");
        IO.println("  51 - 100  = Moderate");
        IO.println("  101 - 150 = Unhealthy for Sensitive Groups");
        IO.println("  151 - 200 = Unhealthy");
        IO.println("  201 - 300 = Very Unhealthy");
        IO.println("  301 - 500 = Hazardous");

        while (true) {
            String input = IO.readln("Your warning level (0 - 500): ");

            if (input == null) {
                IO.println("Error: No warning level was entered");
                System.exit(1);
            }

            try {
                int level = Integer.parseInt(input.strip());

                if (level >= 0 && level <= 500) {
                    return level;
                }

                IO.println("Please enter a number from 0 to 500.");
            } catch (NumberFormatException e) {
                IO.println("Please enter a whole number, like 100.");
            }
        }
    }

    // Harder exercise means breathing in more air, so how active the user will be changes the advice.
    // It keeps asking until they type light, moderate, or intense.
    public static String askActivityLevel() {
        while (true) {
            String input = IO.readln("How active will you be outside? (light/moderate/intense): ");

            if (input == null) {
                IO.println("Error: No activity level was entered");
                System.exit(1);
            }

            String activity = input.strip().toLowerCase();

            if (activity.equals("light") || activity.equals("moderate") || activity.equals("intense")) {
                return activity;
            }

            IO.println("Please type light, moderate, or intense.");
        }
    }

    // People with asthma or heart or lung problems feel bad air sooner, so their advice needs to be more careful.
    // It keeps asking until they type y or n.
    public static boolean askSensitive() {
        while (true) {
            String input = IO.readln("Are you sensitive to air pollution, like with asthma? (y/n): ");

            if (input == null) {
                IO.println("Error: No answer was entered");
                System.exit(1);
            }

            String answer = input.strip().toLowerCase();

            if (answer.equals("y")) {
                return true;
            } else if (answer.equals("n")) {
                return false;
            }

            IO.println("Please type y or n.");
        }
    }

    // A walk and a run in the same air are very different, so the advice fits the person, not just the AQI
    public static String activityAdvice(int aqi, String activity, boolean sensitive) {
        // The highest AQI that's still fine for each activity level. It's lower for harder activity
        // because you breathe in more air when you push yourself.
        int limit = 200;
        if (activity.equals("moderate")) {
            limit = 150;
        } else if (activity.equals("intense")) {
            limit = 100;
        }

        // Sensitive people feel bad air sooner, so their limit is lower
        if (sensitive) {
            limit = limit - 50;
        }

        if (aqi <= limit) {
            return "The air should be fine for " + activity + " activity outside.";
        } else if (aqi <= limit + 50) {
            return "Take it easier: shorten your " + activity + " activity outside or take more breaks.";
        } else {
            return "Move your " + activity + " activity indoors or save it for another day.";
        }
    }

    // This uses > instead of >= so the warning only shows once the air is actually worse than the user's level.
    // An AQI right at their level is what they said they're okay with.
    public static boolean isAboveWarningLevel(int aqi, int warningLevel) {
        return aqi > warningLevel;
    }


    // Adds a health tip to the warning, because just saying the air is bad doesn't tell the user what to do about it
    public static void showWarning(int aqi, int warningLevel) {
        IO.println("Warning: The air is " + describeAqi(aqi) + " (AQI " + aqi
                + "), which is above your warning level of " + warningLevel + ".");
        IO.println("Tip: " + healthTip(aqi));
    }

    // Says so when the air is fine too, so the user isn't left wondering if the check even ran
    public static void showSafe(int aqi, int warningLevel) {
        IO.println("Safe: The air is " + describeAqi(aqi) + " (AQI " + aqi
                + "), which is at or below your warning level of " + warningLevel + ".");
    }

    // The tips follow the EPA's advice for each category, so they get stronger as the air gets worse
    public static String healthTip(int aqi) {
        if (aqi <= 50) {
            return "The air is still good, so it's fine to be active outside.";
        } else if (aqi <= 100) {
            return "If you are unusually sensitive to air pollution, take it easier during long or hard activity outside.";
        } else if (aqi <= 150) {
            return "Children, older adults, and people with asthma or heart or lung disease should cut back on long or hard activity outside.";
        } else if (aqi <= 200) {
            return "Cut back on long or hard activity outside, and take more breaks.";
        } else if (aqi <= 300) {
            return "Avoid long or hard activity outside, and move what you can indoors.";
        } else {
            return "Stay indoors and avoid all activity outside.";
        }
    }
}
