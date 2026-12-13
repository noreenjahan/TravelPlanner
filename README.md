# Travel Planner App

Android app (Java + XML) for planning trips. Built for Assignments 2 and 3.

## Assignment 2 Features
- Splash screen with logo
- Register with validation, Login, Forgot Password (simulated) and Reset Password
- Multiple accounts stored in SQLite; unregistered logins are refused
- Stay logged in until Logout
- Dashboard with module cards in a GridLayout
- Profile screen with Logout
- Light and dark mode (values-night colors), text in strings.xml
- Layouts: LinearLayout, GridLayout, ConstraintLayout

## Assignment 3 Features
- **Adapter:** custom `TripAdapter` (RecyclerView) showing trips
- **Data source:** SQLite database (`DatabaseHelper`) with `users` and `trips` tables, full add / view / edit / delete
- **Options menu:** Add Trip, Refresh, Profile, Logout (Trips screen toolbar)
- **Popup menu:** three-dot button on each trip (Edit / Delete)
- **Context menu:** long-press a trip (Edit / Delete)
- **Tabs:** Upcoming and Past trips (TabLayout)
- **Navigation drawer:** Dashboard, My Trips, Add Trip, Profile, Logout
- Material date picker for trip dates

## Navigation Flow
Splash -> Login (or Dashboard if already logged in)
Login -> Register / Forgot Password -> Reset Password -> Login
Dashboard -> My Trips (tabs, menus, drawer) -> Add / Edit Trip
Dashboard -> Profile -> Logout -> Login

## Tech
Java, XML, Material Components, RecyclerView, SQLite, SharedPreferences

## Repository
https://github.com/noreenjahan/TravelPlannerApp