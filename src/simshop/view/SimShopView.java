package simshop.view;

import simshop.model.SimSale;
import java.util.List;

public interface SimShopView {
    /** ФИО, серия, номер, код подразделения, телефон, дата. */
    String[] formValues();
    /** Тариф формы не входит в шесть текстовых полей. */
    String formTariff();
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff();
    void showTable(List<SimSale> list);
    /** Дополнительная перегрузка для исходных номеров строк; основной контракт сохранён. */
    default void showTable(List<SimSale> list, List<Integer> numbers) { showTable(list); }
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);
    void showError(String message);
    void clearError();
}
