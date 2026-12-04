package com.suiyueji.common;

import java.util.regex.Pattern;

public final class PhoneUtils {

    // 11 digits, first digit 1, second digit 3-9 (mainland China mobile numbers)
    private static final Pattern MAINLAND_MOBILE = Pattern.compile("^1[3-9][0-9]{9}$");

    private PhoneUtils() {
    }

    public static boolean isValidMainlandMobile(String phone) {
        return phone != null && MAINLAND_MOBILE.matcher(phone).matches();
    }
}