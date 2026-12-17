package simshop.model;

import simshop.shared.Tariffs;
import simshop.shared.ShopDates;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class SimShopModel {

    // учебная дата-опора для периодов
    private static final LocalDate ANCHOR = ShopDates.TRAINING_DATE;

    private final List<SimSale> journal = new ArrayList<>();

    public SimShopModel() {
        // Стартовый журнал из раздаточного листа преподавателя.
        String[] rows = {
            "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим",
            "03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт",
            "03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум",
            "01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум",
            "28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим",
            "27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт",
            "20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум",
            "15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим",
            "05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум",
            "12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт",
            "02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум",
            "03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим"
        };
        for (String row : rows) {
            String[] f = row.split("; ", -1);
            String error = addValidated(f[1], f[2], f[3], f[4], f[5], f[0], f[6]);
            if (error != null) throw new IllegalStateException("Стартовые данные: " + error);
        }
    }

    /** tariff = "Все" или имя тарифа; nameQuery пустая/null = без фильтра. Возвращает новый список. */
    public List<SimSale> filtered(String tariff, String nameQuery) {
        List<SimSale> result = new ArrayList<>();
        boolean allTariffs = tariff == null || "Все".equals(tariff);
        boolean noName = nameQuery == null || nameQuery.isEmpty();
        String q = noName ? null : nameQuery.toLowerCase(Locale.ROOT);
        for (SimSale s : journal) {
            if (!allTariffs && !s.tariff().equals(tariff)) continue;
            if (q != null && !s.fullName().toLowerCase(Locale.ROOT).contains(q)) continue;
            result.add(s);
        }
        return result;
    }

    /** null = запись добавлена; иначе текст ошибки с названием поля. */
    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        return addValidated(fullName, series, number, code, phone, dateText, tariff);
    }

    private String addValidated(String fullName, String series, String number, String code,
                                String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName))
            return "ФИО: минимум два слова из букв";
        if (!Validators.isValidPassportSeries(series))
            return "Серия паспорта: должно быть ровно 4 цифры";
        if (!Validators.isValidPassportNumber(number))
            return "Номер паспорта: должно быть ровно 6 цифр";
        if (!Validators.isValidDepartmentCode(code))
            return "Код подразделения: формат 123-456";
        if (!Validators.isValidPhone(phone))
            return "Телефон: формат +7XXXXXXXXXX";
        if (!Validators.isValidDate(dateText))
            return "Дата: формат ДД.ММ.ГГГГ и существующая дата";
        if (tariff == null || !Tariffs.ALL.contains(tariff))
            return "Тариф: выберите один из списка";

        // Паспорт НЕ уникален: один клиент может оформить несколько номеров/тарифов.
        // Телефон уникален: на каждый номер — только один тариф.
        for (SimSale s : journal) {
            if (s.phone().equals(phone))
                return "Телефон: номер уже оформлен";
        }

        LocalDate date = LocalDate.parse(dateText, ShopDates.FORMAT);
        int price = Tariffs.price(tariff);
        journal.add(new SimSale(date, fullName, series, number, code,
                phone, tariff, price));
        return null;
    }

    /** period: "День","Неделя","Месяц","Год". Считает только по переданному списку. */
    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || period == null) return 0;
        LocalDate weekStart = ANCHOR.minusDays(6); // 27.11.2026
        int count = 0;
        for (SimSale s : list) {
            LocalDate d = s.date();
            boolean ok;
            switch (period) {
                case "День":
                    ok = d.equals(ANCHOR);
                    break;
                case "Неделя":
                    ok = !d.isBefore(weekStart) && !d.isAfter(ANCHOR);
                    break;
                case "Месяц":
                    ok = YearMonth.from(d).equals(YearMonth.from(ANCHOR));
                    break;
                case "Год":
                    ok = d.getYear() == ANCHOR.getYear();
                    break;
                default:
                    ok = false;
            }
            if (ok) count++;
        }
        return count;
    }

    public int revenue(List<SimSale> list) {
        if (list == null) return 0;
        int sum = 0;
        for (SimSale s : list) sum += s.price();
        return sum;
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) return "—";
        return String.format(Locale.US, "%.2f", (double) revenue(list) / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || tariff == null) return 0;
        int sum = 0;
        for (SimSale s : list) {
            if (s.tariff().equals(tariff)) sum += s.price();
        }
        return sum;
    }

    /** "Безлим — 4"; убывание числа, при равенстве — по алфавиту тарифа. Не больше 3. */
    public List<String> top3(List<SimSale> list) {
        List<String> result = new ArrayList<>();
        if (list == null) return result;
        Map<String, Integer> counts = new HashMap<>();
        for (SimSale s : list) counts.merge(s.tariff(), 1, Integer::sum);
        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .forEach(e -> result.add(e.getKey() + " — " + e.getValue()));
        return result;
    }

    /** По паре серия+номер паспорта, не по ФИО. */
    public int uniqueClients(List<SimSale> list) {
        if (list == null) return 0;
        Set<String> keys = new HashSet<>();
        for (SimSale s : list) keys.add(s.passportSeries() + "|" + s.passportNumber());
        return keys.size();
    }
}
