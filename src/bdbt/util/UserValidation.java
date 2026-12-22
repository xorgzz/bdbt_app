package bdbt.util;

import java.util.regex.Pattern;

/**
 * Shared validation and normalization rules for user data used by both
 * registration and the administrator user-management panel.
 */
public final class UserValidation {

    /** Requires local part, '@', domain name, and at least a 2-char TLD (e.g. jan@domena.pl). */
    public static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");

    /** Allows 9–13 digits, or '+' followed by 9–12 digits (10–13 chars total, without spaces). */
    public static final Pattern PHONE_PATTERN =
            Pattern.compile("^(?:\\+[0-9]{9,12}|[0-9]{9,13})$");

    /** Allows letters (including Polish diacritics), digits, '.', '_' and '-'. */
    public static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[\\p{L}0-9._-]{3,30}$");

    private UserValidation() {}

    /** Removes spaces so formatted phone inputs match Oracle's VARCHAR2(15) column and UNIQUE index. */
    public static String normalizePhone(String rawPhone) {
        if (rawPhone == null) {
            return "";
        }
        return rawPhone.replace(" ", "").trim();
    }

    /** Formats a phone number into groups of 3 digits separated by spaces for display in forms. */
    public static String formatPhone(String rawPhone) {
        if (rawPhone == null || rawPhone.isBlank()) {
            return "";
        }
        String cleaned = rawPhone.replaceAll("[^\\d+]", "");
        boolean hasPlus = cleaned.startsWith("+");
        String digits = cleaned.replace("+", "");
        int maxDigits = hasPlus ? 12 : 13;
        if (digits.length() > maxDigits) {
            digits = digits.substring(0, maxDigits);
        }

        StringBuilder grouped = new StringBuilder();
        for (int i = digits.length(); i > 0; i -= 3) {
            int start = Math.max(0, i - 3);
            if (!grouped.isEmpty()) {
                grouped.insert(0, ' ');
            }
            grouped.insert(0, digits.substring(start, i));
        }
        return hasPlus ? "+" + grouped : grouped.toString();
    }

    public static boolean isValidPhone(String normalizedPhone) {
        return normalizedPhone != null && PHONE_PATTERN.matcher(normalizedPhone).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null
                && !email.isEmpty()
                && email.length() <= 100
                && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }
}
