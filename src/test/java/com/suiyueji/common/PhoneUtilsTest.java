package com.suiyueji.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhoneUtilsTest {

    @Test
    void acceptsValidMainlandMobiles() {
        assertTrue(PhoneUtils.isValidMainlandMobile("13800000000"));
        assertTrue(PhoneUtils.isValidMainlandMobile("13012345678"));
        assertTrue(PhoneUtils.isValidMainlandMobile("19999999999"));
    }

    @Test
    void rejectsInvalidValues() {
        assertFalse(PhoneUtils.isValidMainlandMobile(null));
        assertFalse(PhoneUtils.isValidMainlandMobile(""));
        assertFalse(PhoneUtils.isValidMainlandMobile(" 13800000000"));
        assertFalse(PhoneUtils.isValidMainlandMobile("13800000000 "));
        assertFalse(PhoneUtils.isValidMainlandMobile("1380000000"));
        assertFalse(PhoneUtils.isValidMainlandMobile("138000000000"));
        assertFalse(PhoneUtils.isValidMainlandMobile("12800000000"));
        assertFalse(PhoneUtils.isValidMainlandMobile("23800000000"));
        assertFalse(PhoneUtils.isValidMainlandMobile("1380000000a"));
        assertFalse(PhoneUtils.isValidMainlandMobile("+8613800000000"));
    }
}