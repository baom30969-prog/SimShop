package simshop.qa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simshop.model.SimSale;
import simshop.model.SimShopModel;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SimShopModelTest {
    private SimShopModel model;
    @BeforeEach void setUp() { model = new SimShopModel(); }
    private List<SimSale> all() { return model.filtered("Все", ""); }
    private void stats(String tariff, String query, int n, int revenue, String avg,
                       int day, int week, int month, int year, int unique) {
        var list = model.filtered(tariff, query);
        assertEquals(n, list.size(), "Количество записей");
        assertEquals(revenue, model.revenue(list), "Выручка");
        assertEquals(avg, model.average(list), "Средний чек");
        assertEquals(day, model.countPeriod(list, "День"), "День");
        assertEquals(week, model.countPeriod(list, "Неделя"), "Неделя");
        assertEquals(month, model.countPeriod(list, "Месяц"), "Месяц");
        assertEquals(year, model.countPeriod(list, "Год"), "Год");
        assertEquals(unique, model.uniqueClients(list), "Уникальные клиенты");
    }
    @Test void noFilters() { stats("Все", "", 12, 9000, "750.00", 4, 8, 6, 11, 9); }
    @Test void unlimited() { stats("Безлим", "", 4, 3600, "900.00", 2, 3, 2, 4, 4); }
    @Test void anna() { stats("Все", "анна", 2, 2400, "1200.00", 1, 1, 1, 2, 1); }
    @Test void start() { stats("Старт", "", 3, 900, "300.00", 1, 2, 1, 2, 2); }
    @Test void combined() { stats("Безлим", "анна", 1, 900, "900.00", 1, 1, 1, 1, 1); }
    @Test void empty() { stats("Все", "яяяя", 0, 0, "—", 0, 0, 0, 0, 0); }
    @Test void caseInsensitiveSubstring() {
        assertEquals(model.filtered("Все", "анна"), model.filtered("Все", "АННА"));
        assertEquals(2, model.filtered("Все", "новик").size());
    }
    @Test void exactSeedRows() {
        String[] expected = {
            "2026-12-03;Анна Смирнова;4512;123456;450-001;+79121234567;Безлим;900",
            "2026-12-03;Иван Петров;4512;234567;450-002;+79121234568;Старт;300",
            "2026-12-03;Ольга Иванова;4513;345678;450-003;+79031112233;Оптимум;500",
            "2026-12-01;Пётр Соколов;4513;456789;450-004;+79031112234;Премиум;1500",
            "2026-11-28;Мария Лебедева;4514;567890;450-005;+79129998877;Безлим;900",
            "2026-11-27;Дмитрий Ким;4514;678901;450-006;+79035556677;Старт;300",
            "2026-11-20;Сергей Волков;4515;789012;450-007;+79261112233;Оптимум;500",
            "2026-10-15;Елена Морозова;4515;890123;450-008;+79261112234;Безлим;900",
            "2026-03-05;Анна Смирнова;4512;123456;450-001;+79121234569;Премиум;1500",
            "2025-12-12;Иван Петров;4512;234567;450-002;+79121234570;Старт;300",
            "2026-12-02;Артём Новиков;4516;901234;450-009;+79811112233;Оптимум;500",
            "2026-12-03;Артём Новиков;4516;901234;450-009;+79811112234;Безлим;900"};
        var actual = all().stream().map(s -> String.join(";", s.date().toString(), s.fullName(), s.passportSeries(), s.passportNumber(), s.departmentCode(), s.phone(), s.tariff(), Integer.toString(s.price()))).toList();
        assertEquals(List.of(expected), actual);
    }
    @Test void revenueByTariff() {
        var list = all();
        assertEquals(900, model.revenueByTariff(list, "Старт"));
        assertEquals(1500, model.revenueByTariff(list, "Оптимум"));
        assertEquals(3600, model.revenueByTariff(list, "Безлим"));
        assertEquals(3000, model.revenueByTariff(list, "Премиум"));
        var filtered = model.filtered("Все", "анна");
        assertEquals(900, model.revenueByTariff(filtered, "Безлим"));
        assertEquals(1500, model.revenueByTariff(filtered, "Премиум"));
        assertEquals(0, model.revenueByTariff(filtered, "Старт"));
        assertEquals(0, model.revenueByTariff(List.of(), "Безлим"));
    }
    @Test void topThreeAndTieBreak() {
        assertEquals(List.of("Безлим — 4", "Оптимум — 3", "Старт — 3"), model.top3(all()));
        assertEquals(List.of("Безлим — 1", "Премиум — 1"), model.top3(model.filtered("Все", "анна")));
        assertEquals(List.of("Старт — 3"), model.top3(model.filtered("Старт", "")));
        assertEquals(List.of(), model.top3(List.of()));
    }
    private SimSale sale(LocalDate date, String name, String series, String number) {
        return new SimSale(date, name, series, number, "450-010", "+79812223344", "Старт", 300);
    }
    @Test void passportPairNotName() {
        var d = LocalDate.of(2026,12,3);
        var list = List.of(sale(d,"Анна Смирнова","4512","123456"),
                sale(d,"Анна Иванова","4512","123456"), sale(d,"Анна Смирнова","4513","123456"),
                sale(d,"Анна Смирнова","4512","123457"));
        assertEquals(3, model.uniqueClients(list));
    }
    @Test void periodBoundaries() {
        for (var day : List.of(LocalDate.of(2026,11,26), LocalDate.of(2026,11,27), LocalDate.of(2026,12,3), LocalDate.of(2026,12,4))) {
            var list = List.of(sale(day,"Егор Орлов","4517","012345"));
            assertEquals(day.equals(LocalDate.of(2026,12,3)) ? 1 : 0, model.countPeriod(list,"День"), day.toString());
            assertEquals(day.equals(LocalDate.of(2026,11,27)) || day.equals(LocalDate.of(2026,12,3)) ? 1 : 0, model.countPeriod(list,"Неделя"), day.toString());
        }
        var dates = List.of(LocalDate.of(2025,12,31),LocalDate.of(2026,1,1),LocalDate.of(2026,11,30),LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),LocalDate.of(2027,1,1));
        var list = dates.stream().map(d -> sale(d,"Егор Орлов","4517","012345")).toList();
        assertEquals(2, model.countPeriod(list,"Месяц"));
        assertEquals(4, model.countPeriod(list,"Год"));
    }
    private String[] valid() { return new String[]{"Егор Орлов","4517","012345","450-010","+79812223344","03.12.2026","Оптимум"}; }
    private String add(String[] f) { return model.tryAdd(f[0],f[1],f[2],f[3],f[4],f[5],f[6]); }
    private void reject(int index, String value, String field) {
        var before = List.copyOf(all());
        var form = valid(); form[index] = value;
        String error = add(form);
        assertNotNull(error, "Ожидалась ошибка: " + value);
        assertTrue(error.startsWith(field + ":"), error);
        assertEquals(before, all(), "Журнал не должен измениться");
    }
    @Test void badName() { reject(0,"Анна1","ФИО"); }
    @Test void badSeries() { reject(1,"451","Серия паспорта"); }
    @Test void badNumber() { reject(2,"12345","Номер паспорта"); }
    @Test void badCode() { reject(3,"450001","Код подразделения"); }
    @Test void badPhonePrefix() { reject(4,"89121234567","Телефон"); }
    @Test void badPhoneLength() { reject(4,"+7912123456","Телефон"); }
    @Test void badDateFormat() { reject(5,"2026-12-03","Дата"); }
    @Test void nonexistentDate() { reject(5,"32.12.2026","Дата"); }
    @Test void badTariff() { reject(6,"Неизвестный","Тариф"); }
    @Test void missingFields() {
        String[] fields={"ФИО","Серия паспорта","Номер паспорта","Код подразделения","Телефон","Дата","Тариф"};
        for(int i=0;i<fields.length;i++) { reject(i,null,fields[i]); reject(i,"",fields[i]); }
    }
    @Test void addEgor() {
        assertNull(add(valid()));
        stats("Все","",13,9500,"730.77",5,9,7,12,10);
        assertEquals(new SimSale(LocalDate.of(2026,12,3),"Егор Орлов","4517","012345","450-010","+79812223344","Оптимум",500), all().get(12));
    }
    @Test void duplicateSeedPhoneEvenWhenFilteredOut() {
        assertEquals(0, model.filtered("Старт","анна").size());
        reject(4,"+79121234567","Телефон");
    }
    @Test void duplicateNewPhone() {
        assertNull(add(valid())); reject(4,"+79812223344","Телефон");
    }
    @Test void existingPassportWithNewPhoneAllowed() {
        var f=valid(); f[0]="Анна Смирнова"; f[1]="4512"; f[2]="123456"; f[3]="450-001";
        assertNull(add(f)); assertEquals(13, all().size()); assertEquals(9, model.uniqueClients(all()));
    }
}
