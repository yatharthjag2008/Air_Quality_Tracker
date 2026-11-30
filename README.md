# Air Quality Alert

A Java command line tool that checks the air quality where you are and tells you in plain words whether it's a good day to head outside.

## Problem and Project Goal

People who like being outside often have no idea whether the air is safe for a run or a walk until they go looking it up. That usually means opening an app or website and searching for their location every single time, so most people just skip it. Smoke from wildfires and everyday pollution can make anyone feel sick, so knowing the air quality shouldn't take that much effort. This project solves that by automatically detecting the user's location, pulling the current air quality from the free Open Meteo Air Quality API, and showing a clear warning when the air gets worse than a level the user picks.

## How it works

When you run the program, it goes through these steps:
- Find your location: It sends a request to IP-API, which uses your IP address to estimate where you are. Gson reads the reply and pulls out your city, latitude, and longitude.
- Get the air quality: It sends those coordinates to the Open Meteo Air Quality API and asks for the current US Air Quality Index (AQI). Gson reads the AQI number out of the reply.
- Ask for your warning level: It shows what each AQI range means (Good, Moderate, Unhealthy, and so on) and asks you to pick a number from 0 to 500. If you type something that isn't a whole number, or it's out of range, it keeps asking.
- Ask about your activity: It asks how active you'll be outside (light, moderate, or intense) and whether you're sensitive to air pollution (y or n). It keeps asking until it gets a valid answer to each.
- Compare and respond: 
   - If the AQI is above your level, you get a warning with the AQI category and a health tip for that range.
   - If it's at or below your level, it tells you the air is currently safe.
- Give advice: It finishes with advice based on the AQI, your activity level, and whether you're sensitive. Harder activity and being sensitive both lower the AQI it considers fine, so the advice gets more careful.

If either web request fails (for example, no internet), or a reply comes back without the data the program needs, it prints a clear error and exits. It doesn't crash.

![System Diagram](updated_System_Diagram.png)

## How to set it up

- Install Java 25 or newer (older versions won't work because the code uses IO.println and IO.readln)
- Check your Java version: java -version
- Install Git if you don't already have it
- Make sure you're connected to the internet, since the program calls two web APIs
- Clone the repo: git clone https://github.com/yatharthjag2008/Air_Quality_Tracker.git
- Go into the folder: cd Air_Quality_Tracker
- Gson is already in the lib folder, so there's nothing else to downloaad
- Compile the program: javac -cp lib/gson-2.13.1.jar -d out AirQualityAlert.java
- Run it on Mac or Linux: java -cp out:lib/gson-2.13.1.jar AirQualityAlert
- Run it on Windows: java -cp "out;lib/gson-2.13.1.jar" AirQualityAlert
- When it asks, type a warning level from 0 to 500, your activity level (light, moderate, or intense), and y or n for whether you're sensitive to air pollution

Example run (warning):

- Program: You're near Aurora (41.7606, -88.3201)
- Program: Current US AQI: 42
- Program: Pick the AQI level you want to be warned above. Here's what the ranges mean:
  - 0 - 50 = Good
  - 51 - 100 = Moderate
  - 101 - 150 = Unhealthy for Sensitive Groups
  - 151 - 200 = Unhealthy
  - 201 - 300 = Very Unhealthy
  - 301 - 500 = Hazardous
- Input: abc
- Program: Please enter a whole number, like 100.
- Input: 30
- Program: How active will you be outside? (light/moderate/intense)
- Input: run
- Program: Please type light, moderate, or intense.
- Input: intense
- Program: Are you sensitive to air pollution, like with asthma? (y/n)
- Input: y
- Program: Warning: The air is Good (AQI 42), which is above your warning level of 30.
- Program: Tip: The air is still good, so it's fine to be active outside.
- Program: Advice: The air should be fine for intense activity outside.

Example run (safe):

- Input: 100
- Input: moderate
- Input: n
- Program: Safe: The air is Good (AQI 42), which is at or below your warning level of 100.
- Program: Advice: The air should be fine for moderate activity outside.


  
## Roadmap

- [x] Detect the user's approximate location using IP-API
- [x] Get current air quality data from the Open Meteo Air Quality API
- [x] Translate the US AQI into plain words (Good, Moderate, Unhealthy, etc.)
- [x] Let the user choose a warning level and show a warning and health tip when the air is worse
- [x] Handle basic errors like no internet connection or invalid input
- [x] Add JUnit tests
- [x] Give advice based on the user's planned activity and sensitivity to air pollution
- [ ] Look up air quality for any location by name, not just the user's own
- [ ] Include weather and temperature details along with the air quality reading
- [ ] Show tomorrow's air quality forecast so users can plan ahead

## Tech Stack

- Language: Java 25
- Libraries: java.net.http (HttpClient) for web requests, Gson for reading JSON, JUnit for tests
- External tools: Open Meteo Air Quality API for air quality data, IP-API for the user's location (both free, no API key)
- Data storage: none, the program doesn't save anything and gets fresh data every time it runs

## Demo video

https://www.youtube.com/watch?v=gWLcgH8odpU

