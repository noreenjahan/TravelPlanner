# Travel Planner App

An Android app (Java + XML) for planning trips. Built for Android Application Development, Assignments 2 and 3 plus the extra components (offline storage, cloud sync, web services, WebView, notifications, map).

## Features

### Accounts (Assignment 2)
- Splash screen with logo
- Register with validation (name, email, password, confirm password)
- Login that accepts only registered accounts (multiple accounts stored in SQLite)
- Stay logged in until Logout
- Forgot Password (refuses unregistered emails) and Reset Password
- Dashboard with module cards in a GridLayout
- Profile screen showing the logged-in user, with Logout
- Light and dark mode (values-night colors), all text in strings.xml
- Layouts used: LinearLayout, GridLayout, ConstraintLayout

### Trips (Assignment 3)
- **Adapter:** custom `TripAdapter` with RecyclerView
- **Data source:** SQLite (`DatabaseHelper`) with `users` and `trips` tables; add, view, edit, delete
- **Options menu:** Add Trip, Refresh, Profile, Backup, Restore, Logout
- **Popup menu:** three-dot button on each trip (Weather, View on map, Travel guide, Edit, Delete)
- **Context menu:** long-press a trip for the same actions
- **Tabs:** Upcoming and Past trips (TabLayout)
- **Navigation drawer:** Dashboard, My Trips, Add Trip, Profile, Logout
- Material date picker for trip dates

### Extra components
- **Offline support and cloud sync:** SQLite and SharedPreferences locally, Firebase Firestore backup and restore
- **Web service:** live weather for a trip's destination using the Open-Meteo API (tested with Postman)
- **WebView:** in-app Travel Guide page from Wikivoyage
- **Notifications:** instant alert when a trip is saved, plus a scheduled reminder the day before departure
- **Map:** destination map using osmdroid (OpenStreetMap). Tile loading depends on the free tile server's usage policy

## Navigation Flow

```
Splash -> Login (or Dashboard if already logged in)
Login -> Register
Login -> Forgot Password -> Reset Password -> Login
Login -> Dashboard
Dashboard -> My Trips -> Add / Edit Trip
My Trips -> Weather / Map / Travel Guide
Dashboard -> Add Trip
Dashboard -> Profile -> Logout -> Login
```

## Tech Stack
- Java, XML, Material Components
- RecyclerView, SQLite, SharedPreferences
- Firebase Firestore
- Open-Meteo API (geocoding and weather), HttpURLConnection, JSON
- WebView, AlarmManager, BroadcastReceiver, NotificationCompat
- osmdroid (OpenStreetMap)

## How to Run
1. Open the project in Android Studio and let Gradle sync.
2. Add your own `google-services.json` (Firebase) to the `app` folder.
3. Run on an emulator or phone with internet.
4. Register an account, then log in.

## Known Limitations
- Passwords are stored as plain text in SQLite (acceptable for a class prototype; a real app would use Firebase Auth or hashing).
- Free map tile servers may block or rate-limit apps.
- Firestore is in test mode, so security rules are open.
- All trips are shared across accounts on one device.

## Repository
https://github.com/noreenjahan/TravelPlannerApp