package com.findora.app;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.ui.common.FindoraInputHelper;

import org.junit.Test;

public class FindoraInputHelperTest {

    @Test
    public void isBlank_handlesNullEmptyAndWhitespace() {
        assertTrue(FindoraInputHelper.isBlank(null));
        assertTrue(FindoraInputHelper.isBlank(""));
        assertTrue(FindoraInputHelper.isBlank("   \t\n  "));
        assertFalse(FindoraInputHelper.isBlank("keys"));
    }
}
