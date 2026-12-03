package com.location.map.service;

import java.util.Locale;

/** Country codes are stored upper-case; normalising input keeps "in" and "IN" on the same cache entry. */
public final class CountryCodes {

    private CountryCodes() {
    }

    public static String normalize(String countryCode) {
        return countryCode.trim().toUpperCase(Locale.ROOT);
    }
}
