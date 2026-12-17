package simshop.presenter;

import simshop.model.SimSale;
import simshop.model.SimShopModel;
import simshop.view.SimShopView;

import java.util.List;

public class SimShopPresenter implements SimShopListener {
    private final SimShopView view;
    private final SimShopModel model;

    public SimShopPresenter(SimShopView view, SimShopModel model) {
        this.view = view;
        this.model = model;
        refreshAll();
    }

    @Override public void onAdd() { addSale(); }
    @Override public void onFilterChanged() { refreshAll(); }
    @Override public void onPeriodChanged() { refreshAll(); }
    @Override public void onStatTariffChanged() { refreshAll(); }

    private void addSale() {
        String[] f = view.formValues();
        String error = model.tryAdd(f[0], f[1], f[2], f[3], f[4], f[5], view.formTariff());
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        refreshAll();
    }

    /** Все показатели, кроме общего числа записей, относятся к одной выборке. */
    private void refreshAll() {
        List<SimSale> filtered = model.filtered(view.filterTariff(), view.filterName());
        List<SimSale> all = model.filtered("Все", "");
        // Сохраняем номера записей журнала при фильтрации, как на макете.
        List<Integer> numbers = filtered.stream().map(s -> all.indexOf(s) + 1).toList();
        view.showTable(filtered, numbers);
        view.showStatus(filtered.size(), all.size(), model.revenue(filtered), model.average(filtered));
        view.showPeriodCount(model.countPeriod(filtered, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(filtered, view.statTariff()));
        view.showTop3(model.top3(filtered));
        view.showUnique(model.uniqueClients(filtered));
    }
}
