# Kreeda Ankana - Sports Ground & Match Organizer

Kreeda Ankana is an Android app built in Kotlin that helps village teams organize ground bookings, post match challenges, and share score updates. It turns a local sports ground into a community sports hub by digitizing slot reservation, challenge posting, and match history.

## Vision

Many villages have good sports grounds for Volleyball and Cricket, but they often remain occupied by the same group all day. There is no simple way to book a slot, find an opponent, or schedule a friendly match with neighboring villages. Kreeda Ankana solves this by creating a digital notice board for the ground.

## Key Features

- Ground Calendar: View time slots and see who has booked the ground.
- Book Slot: Reserve a time range without conflicting with existing bookings.
- Challenge Board: Post and reply to friendly match challenges.
- Score Wall: Record and display the latest match results.
- Bold, sporty UI built with Jetpack Compose.
- Local Room database for team profiles, bookings, and match history.
- Firebase-ready challenge board support for real-time updates.

## App Flow

1. Calendar shows current slot reservations for the ground.
2. Teams can book an open slot for a specific date and time.
3. Users can post a challenge to connect with other teams.
4. Challenges can receive replies from interested opponents.
5. Match results can be recorded on the score wall.

## Technical Implementation

- Kotlin + Android Jetpack Compose for UI.
- Room DB for local storage of bookings, teams, and match results.
- Firebase Database support for remote challenge posting and replies.
- Modular UI screens for calendar, booking, challenge board, and score wall.

## Repository Contents

- `app/` - Android application module.
- `app/src/main/java/com/kreeda/ankana/` - Kotlin source files.
- `app/src/main/res/values/` - theme, colors, strings resources.
- `build.gradle`, `settings.gradle`, `gradle.properties` - project config.

## Getting Started

1. Install Android Studio or the Android SDK.
2. Open this folder as an Android project.
3. Sync Gradle and build the app.
4. Run on an emulator or physical device with Android 8.0+.

## How to Use

- Open the app and select a tab: Calendar, Book Slot, Challenge, or Score Wall.
- In `Book Slot`, enter team name, sport, date, and time. The app prevents duplicate slot bookings.
- In `Challenge Board`, post a new local challenge and reply to posted challenges.
- In `Score Wall`, log match results to preserve the village sports history.

## Notes

- The app includes sample data for teams and bookings to demonstrate the flow.
- Firebase support is included in code, but remote setup is optional for local testing.

## License

This repository is provided as a student project implementation for Kreeda Ankana.

