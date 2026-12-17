package simshop.shared;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Учебная дата и единый формат дат приложения. */
public final class ShopDates {
    public static final LocalDate TRAINING_DATE = LocalDate.of(2026, 12, 3);
    public static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private ShopDates() {}
}
