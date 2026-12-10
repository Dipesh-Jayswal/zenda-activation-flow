package com.zenda.activation.validation;

import java.util.regex.Pattern;

/**
 * Shared validation regular expressions matching frontend and backend rules.
 */
public final class ValidationPatterns {

    public static final String PHONE_REGEX = "^\\+91[0-9]{10}$";
    public static final String EMAIL_COM_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$";
    public static final String PAN_REGEX = "^[A-Z]{5}[0-9]{4}[A-Z]$";
    public static final String NAME_REGEX = "^[A-Za-z]+(?:\\s+[A-Za-z]+)*$";

    public static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);
    public static final Pattern EMAIL_COM_PATTERN = Pattern.compile(EMAIL_COM_REGEX);
    public static final Pattern PAN_PATTERN = Pattern.compile(PAN_REGEX);
    public static final Pattern NAME_PATTERN = Pattern.compile(NAME_REGEX);

    private ValidationPatterns() {
    }
}
