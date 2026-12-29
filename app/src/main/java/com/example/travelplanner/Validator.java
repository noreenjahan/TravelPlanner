package com.example.travelplanner;

public class Validator {

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean passwordsMatch(String password, String confirm) {
        return password != null && password.equals(confirm);
    }

    // Dates are YYYY-MM-DD text, so alphabetical order equals date order
    public static boolean isEndNotBeforeStart(String start, String end) {
        if (start == null || end == null) return false;
        return end.compareTo(start) >= 0;
    }

    public static boolean isUpcoming(String endDate, String today) {
        return endDate.compareTo(today) >= 0;
    }

    public static boolean isValidBudget(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        try {
            return Integer.parseInt(text.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}