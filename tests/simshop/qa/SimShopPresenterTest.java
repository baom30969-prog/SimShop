package simshop.qa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simshop.model.SimSale;
import simshop.model.SimShopModel;
import simshop.presenter.SimShopPresenter;
import simshop.view.SimShopView;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Fake View: тестируем координацию слоёв без Swing и без Mockito. */
class SimShopPresenterTest {
    private FakeView view;
    private SimShopPresenter presenter;
    @BeforeEach void setUp() { view=new FakeView(); presenter=new SimShopPresenter(view,new SimShopModel()); }
    @Test void initialRefresh() {
        assertEquals(12,view.rows.size()); assertEquals(12,view.total); assertEquals(9000,view.revenue);
        assertEquals("750.00",view.average); assertEquals(4,view.periodCount); assertEquals(900,view.tariffRevenue); assertEquals(9,view.unique);
        assertEquals(List.of("Безлим — 4","Оптимум — 3","Старт — 3"),view.top);
    }
    @Test void filterRefreshesEverything() {
        view.name="анна"; view.statTariff="Безлим"; presenter.onFilterChanged();
        assertEquals(2,view.rows.size()); assertEquals(2,view.shown); assertEquals(12,view.total);
        assertEquals(2400,view.revenue); assertEquals("1200.00",view.average); assertEquals(1,view.periodCount);
        assertEquals(900,view.tariffRevenue); assertEquals(1,view.unique);
        assertEquals(List.of("Безлим — 1","Премиум — 1"),view.top); assertEquals(List.of(1,9),view.numbers);
    }
    @Test void bothStatCombosUseFilteredList() {
        view.name="анна"; presenter.onFilterChanged(); view.period="Год"; presenter.onPeriodChanged();
        assertEquals(2,view.periodCount); view.statTariff="Премиум"; presenter.onStatTariffChanged(); assertEquals(1500,view.tariffRevenue);
        view.tariff="Безлим"; presenter.onFilterChanged(); assertEquals(1,view.periodCount); assertEquals(0,view.tariffRevenue);
    }
    @Test void emptySelection() {
        view.name="яяяя"; presenter.onFilterChanged();
        assertEquals(List.of(),view.rows); assertEquals(0,view.shown); assertEquals(12,view.total);
        assertEquals(0,view.revenue); assertEquals("—",view.average); assertEquals(0,view.periodCount);
        assertEquals(0,view.tariffRevenue); assertEquals(0,view.unique); assertEquals(List.of(),view.top);
    }
    @Test void rejectedThenCorrectedAndDuplicate() {
        view.form[5]="32.12.2026"; presenter.onAdd(); assertNotNull(view.error); assertTrue(view.error.startsWith("Дата:")); assertEquals(12,view.total);
        view.form[5]="03.12.2026"; presenter.onAdd(); assertNull(view.error); assertEquals(13,view.total);
        assertEquals(9500,view.revenue); assertEquals("730.77",view.average); assertEquals(5,view.periodCount); assertEquals(10,view.unique);
        presenter.onAdd(); assertNotNull(view.error); assertTrue(view.error.startsWith("Телефон:")); assertEquals(13,view.total);
    }
    @Test void addWhileFilteredPreservesFilter() {
        view.name="анна"; presenter.onFilterChanged(); presenter.onAdd();
        assertEquals(2,view.rows.size()); assertEquals(13,view.total); assertEquals(2400,view.revenue); assertEquals(1,view.unique);
        view.name=""; presenter.onFilterChanged(); assertEquals(13,view.rows.size());
    }
    private static class FakeView implements SimShopView {
        String[] form={"Егор Орлов","4517","012345","450-010","+79812223344","03.12.2026"};
        String tariff="Все",name="",period="День",statTariff="Старт",error,average;
        int shown,total,revenue,periodCount,tariffRevenue,unique;
        List<SimSale> rows; List<Integer> numbers; List<String> top;
        public String[] formValues(){return form;}
        public String formTariff(){return "Оптимум";}
        public String filterTariff(){return tariff;}
        public String filterName(){return name;}
        public String statPeriod(){return period;}
        public String statTariff(){return statTariff;}
        public void showTable(List<SimSale> list){rows=List.copyOf(list);}
        public void showTable(List<SimSale> list,List<Integer> nums){showTable(list);numbers=List.copyOf(nums);}
        public void showStatus(int shown,int total,int revenue,String average){this.shown=shown;this.total=total;this.revenue=revenue;this.average=average;}
        public void showPeriodCount(int n){periodCount=n;}
        public void showTariffRevenue(int sum){tariffRevenue=sum;}
        public void showTop3(List<String> lines){top=List.copyOf(lines);}
        public void showUnique(int n){unique=n;}
        public void showError(String message){error=message;}
        public void clearError(){error=null;}
    }
}
