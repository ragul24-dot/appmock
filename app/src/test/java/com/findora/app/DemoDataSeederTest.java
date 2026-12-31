package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.util.ValidationUtils;

import org.junit.Test;

public class DemoDataSeederTest {

    @Test
    public void demoCredentials_matchSpecificationAndAreValid() {
        assertEquals("alex@findora.app", DemoDataSeeder.DEMO_EMAIL);
        assertEquals("password123", DemoDataSeeder.DEMO_PASSWORD);
        assertTrue(ValidationUtils.isValidEmail(DemoDataSeeder.DEMO_EMAIL));
        assertTrue(ValidationUtils.isValidPassword(DemoDataSeeder.DEMO_PASSWORD));
    }
}
