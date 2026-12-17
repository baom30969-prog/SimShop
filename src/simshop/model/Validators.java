package simshop.model;

import simshop.shared.ShopDates;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Validators {
    private Validators() {}

    public static boolean isValidFullName(String s) {
        // Каждое слово состоит из букв; дефис допустим внутри слова.
        return s != null && s.matches("^\\p{L}+(?:-\\p{L}+)*(?: +\\p{L}+(?:-\\p{L}+)*)+$");
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && s.matches("^\\d{4}$");
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && s.matches("^\\d{6}$");
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && s.matches("^\\d{3}-\\d{3}$");
    }

    public static boolean isValidPhone(String s) {
        return s != null && s.matches("^\\+7\\d{10}$");
    }

    public static boolean isValidDate(String s) {
        if (s == null || !s.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) return false;
        try {
            return LocalDate.parse(s, ShopDates.FORMAT).getYear() > 0;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
