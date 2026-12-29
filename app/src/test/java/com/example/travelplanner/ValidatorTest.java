package com.example.travelplanner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidatorTest {

    // ---- Email ----
    @Test
    public void email_valid() {
        assertTrue(Validator.isValidEmail("reena@gmail.com"));
    }

    @Test
    public void email_missingAtSign() {
        assertFalse(Validator.isValidEmail("reenagmail.com"));
    }

    @Test
    public void email_missingDomain() {
        assertFalse(Validator.isValidEmail("reena@"));
    }

    @Test
    public void email_empty() {
        assertFalse(Validator.isValidEmail(""));
    }

    @Test
    public void email_null() {
        assertFalse(Validator.isValidEmail(null));
    }

    // ---- Password ----
    @Test
    public void password_sixCharsIsValid() {
        assertTrue(Validator.isValidPassword("abc123"));
    }

    @Test
    public void password_fiveCharsIsInvalid() {
        assertFalse(Validator.isValidPassword("abc12"));
    }

    @Test
    public void passwords_match() {
        assertTrue(Validator.passwordsMatch("abc123", "abc123"));
    }

    @Test
    public void passwords_doNotMatch() {
        assertFalse(Validator.passwordsMatch("abc123", "abc124"));
    }

    // ---- Dates ----
    @Test
    public void dates_endAfterStart() {
        assertTrue(Validator.isEndNotBeforeStart("2026-12-20", "2026-12-27"));
    }

    @Test
    public void dates_sameDayAllowed() {
        assertTrue(Validator.isEndNotBeforeStart("2026-12-20", "2026-12-20"));
    }

    @Test
    public void dates_endBeforeStart() {
        assertFalse(Validator.isEndNotBeforeStart("2026-12-20", "2026-12-10"));
    }

    @Test
    public void trip_endingTodayIsUpcoming() {
        assertTrue(Validator.isUpcoming("2026-12-19", "2026-12-19"));
    }

    @Test
    public void trip_endedYesterdayIsPast() {
        assertFalse(Validator.isUpcoming("2026-12-18", "2026-12-19"));
    }

    // ---- Budget ----
    @Test
    public void budget_validNumber() {
        assertTrue(Validator.isValidBudget("800"));
    }

    @Test
    public void budget_letters() {
        assertFalse(Validator.isValidBudget("abc"));
    }

    @Test
    public void budget_zeroOrNegative() {
        assertFalse(Validator.isValidBudget("0"));
        assertFalse(Validator.isValidBudget("-50"));
    }

    @Test
    public void budget_empty() {
        assertFalse(Validator.isValidBudget(""));
    }
}