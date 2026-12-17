package simshop.shared;

import java.util.List;

/**
 * Справочник тарифов и цен. Общий для view (комбо тарифов) и model (цена по тарифу).
 * При добавлении/изменении тарифа правится только этот файл.
 */
public final class Tariffs {

    /** Порядок отображения в комбо и валидации. */
    public static final List<String> ALL = List.of(
            "Старт", "Оптимум", "Безлим", "Премиум"
    );

    public static int price(String tariff) {
        if (tariff == null) return 0;
        switch (tariff) {
            case "Старт":   return 300;
            case "Оптимум": return 500;
            case "Безлим":  return 900;
            case "Премиум": return 1500;
            default:        return 0;
        }
    }
    private Tariffs() {
    }
}