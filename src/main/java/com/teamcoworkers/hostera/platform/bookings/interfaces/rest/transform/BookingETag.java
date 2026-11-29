package com.teamcoworkers.hostera.platform.bookings.interfaces.rest.transform;

/** Turns the version of a booking into its ETag, such as {@code "3"}, and reads the {@code If-Match} header. */
public final class BookingETag {
    public static final String IF_MATCH_HEADER = "If-Match";

    private BookingETag() {
    }

    public static String toETag(int version) {
        return "\"" + version + "\"";
    }

    /** @return the version that the request expects, or {@code null} without the header or with {@code *} */
    public static Integer parseIfMatch(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank() || ifMatch.trim().equals("*")) return null;
        var value = ifMatch.trim();
        if (value.startsWith("W/")) value = value.substring(2);
        value = value.replace("\"", "");
        try {
            var version = Integer.parseInt(value);
            if (version > 0) return version;
        } catch (NumberFormatException exception) {
            // reported below
        }
        throw new IllegalArgumentException("If-Match must be the ETag of the booking, such as \"3\"");
    }
}
