package simshop.qa;

import org.junit.jupiter.api.Test;
import simshop.model.SimShopModel;
import simshop.presenter.SimShopPresenter;
import simshop.view.SwingSimShopView;
import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Интеграционные проверки настоящего окна на EDT. Без робота и сторонних GUI-библиотек. */
class SwingSimShopViewTest {
    private void withWindow(java.util.function.Consumer<SwingSimShopView> test) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Нужна графическая среда");
        SwingUtilities.invokeAndWait(() -> {
            var v=new SwingSimShopView();
            v.setListener(new SimShopPresenter(v,new SimShopModel()));
            try {v.setVisible(true); test.accept(v);} finally {v.dispose();}
        });
    }
    private <T> T field(SwingSimShopView v,String name,Class<T> type) {
        try {var f=SwingSimShopView.class.getDeclaredField(name); f.setAccessible(true); return type.cast(f.get(v));}
        catch(ReflectiveOperationException e){throw new AssertionError("Изменился элемент UI: "+name,e);}
    }
    private void text(SwingSimShopView v,String name,String value){field(v,name,JTextField.class).setText(value);}
    private void select(SwingSimShopView v,String name,String value){field(v,name,JComboBox.class).setSelectedItem(value);}
    private String label(SwingSimShopView v,String name){return field(v,name,JLabel.class).getText();}
    private JTable table(SwingSimShopView v){return field(v,"table",JTable.class);}
    private void click(SwingSimShopView v){field(v,"addButton",JButton.class).doClick(0);}
    @Test void tableIsReadOnlyAndDatesFormatted() throws Exception {
        withWindow(v->{var t=table(v);assertEquals(12,t.getRowCount());assertEquals(7,t.getColumnCount());assertEquals("03.12.2026",t.getValueAt(0,1));
            for(int row=0;row<t.getRowCount();row++)for(int col=0;col<t.getColumnCount();col++)assertFalse(t.isCellEditable(row,col));});
    }
    @Test void filterAndCombosRecalculateAutomatically() throws Exception {
        withWindow(v->{text(v,"filterNameField","АННА");assertEquals(2,table(v).getRowCount());assertEquals(9,table(v).getValueAt(1,0));
            assertEquals("Выручка: 2400 ₽",label(v,"statusRevenueLabel"));assertEquals("Средний чек: 1200.00 ₽",label(v,"statusAverageLabel"));assertEquals("Уникальных клиентов: 1",label(v,"statusUniqueLabel"));
            select(v,"periodBox","Год");assertEquals("2",label(v,"periodCountLabel"));select(v,"statTariffBox","Премиум");assertEquals("1500 ₽",label(v,"tariffRevenueLabel"));
            assertEquals("[Безлим — 1, Премиум — 1]",field(v,"top3Model",DefaultListModel.class).toString());
            select(v,"filterTariffBox","Безлим");assertEquals(1,table(v).getRowCount());assertEquals("0 ₽",label(v,"tariffRevenueLabel"));
            text(v,"filterNameField","яяяя");assertEquals(0,table(v).getRowCount());assertEquals("Средний чек: —",label(v,"statusAverageLabel"));assertEquals("0",label(v,"periodCountLabel"));assertEquals(0,field(v,"top3Model",DefaultListModel.class).size());});
    }
    @Test void redErrorAndSuccessfulAdd() throws Exception {
        withWindow(v->{String[] fields={"fullNameField","seriesField","numberField","codeField","phoneField","dateField"};
            String[] values={"Егор Орлов","4517","012345","450-010","+79812223344","32.12.2026"};
            for(int i=0;i<fields.length;i++)text(v,fields[i],values[i]);select(v,"formTariffBox","Оптимум");click(v);
            var error=field(v,"errorLabel",JLabel.class);assertTrue(error.getText().contains("Дата:"));assertTrue(error.getForeground().getRed()>error.getForeground().getGreen());assertEquals(12,table(v).getRowCount());
            text(v,"dateField","03.12.2026");click(v);assertTrue(error.getText().isBlank());assertEquals(13,table(v).getRowCount());assertEquals("Выручка: 9500 ₽",label(v,"statusRevenueLabel"));
            click(v);assertTrue(error.getText().contains("Телефон:"));assertEquals(13,table(v).getRowCount());});
    }
}
