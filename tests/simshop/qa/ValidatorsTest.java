package simshop.qa;

import org.junit.jupiter.api.Test;
import simshop.model.Validators;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;

/** Проверка классов эквивалентности и граничных значений. */
class ValidatorsTest {
    private void check(Predicate<String> validator, String[] good, String... bad) {
        for (String s : good) assertTrue(validator.test(s), "Допустимое значение: " + s);
        assertFalse(validator.test(null), "null");
        assertFalse(validator.test(""), "Пустая строка");
        for (String s : bad) assertFalse(validator.test(s), "Недопустимое значение: " + s);
    }

    @Test void fullName() {
        check(Validators::isValidFullName, new String[]{"Анна Смирнова", "Анна-Мария Смирнова", "Пётр Иванов Сидоров"},
                "Анна1", "Анна1 Смирнова", "Анна", "Анна_ Смирнова", "- -", "Анна Смирнова!", " Анна Смирнова");
    }
    @Test void passportSeries() {
        check(Validators::isValidPassportSeries, new String[]{"4512", "0001"}, "451", "45123", "45а2", "4512 ", "x4512");
    }
    @Test void passportNumber() {
        check(Validators::isValidPassportNumber, new String[]{"012345", "123456"}, "12345", "1234567", "12345a", " 123456");
    }
    @Test void departmentCode() {
        check(Validators::isValidDepartmentCode, new String[]{"450-001", "000-000"}, "450001", "45-001", "450-01", "450–001", "450-001 ");
    }
    @Test void phone() {
        check(Validators::isValidPhone, new String[]{"+79812223344"}, "89121234567", "+7912123456", "+791212345678", "79121234567", "+7 9121234567", " +79812223344", "+79812223344 ", "+7(981)2223344");
    }
    @Test void date() {
        check(Validators::isValidDate, new String[]{"03.12.2026", "29.02.2024", "29.02.2000", "31.12.2026"},
                "2026-12-03", "32.12.2026", "31.04.2026", "29.02.2026", "29.02.1900", "00.12.2026", "03.13.2026", "3.12.2026", "03.12.2026 ");
    }
}
