package simshop.view;

import simshop.presenter.SimShopListener;
import simshop.model.SimSale;
import simshop.shared.ShopDates;
import simshop.shared.Tariffs;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class SwingSimShopView extends JFrame implements SimShopView {

    public static final String ALL_TARIFFS = "Все";
    private static final Color BACKGROUND = new Color(239, 242, 246);
    private static final Color BORDER = new Color(184, 195, 208);
    private static final Color ACCENT = new Color(45, 107, 171);
    private static final Color TEXT = new Color(32, 42, 56);

    private SimShopListener listener;

    // --- 1. Форма оформления ---
    private JTextField fullNameField;
    private JTextField seriesField;
    private JTextField numberField;
    private JTextField codeField;
    private JTextField phoneField;
    private JTextField dateField;
    private JComboBox<String> formTariffBox;
    private JButton addButton;
    private JLabel errorLabel;

    // --- 2. Фильтры ---
    private JComboBox<String> filterTariffBox;
    private JTextField filterNameField;
    private JLabel filterCountLabel;

    // --- 3. Таблица ---
    private SimSaleTableModel tableModel;
    private JTable table;

    // --- 4. Статистика ---
    private JComboBox<String> periodBox;
    private JLabel periodCountLabel;
    private JComboBox<String> statTariffBox;
    private JLabel tariffRevenueLabel;
    private DefaultListModel<String> top3Model;

    // --- 5. Статус-бар ---
    private JLabel statusRecordsLabel;
    private JLabel statusRevenueLabel;
    private JLabel statusAverageLabel;
    private JLabel statusUniqueLabel;

    public SwingSimShopView() {
        super("Салон связи — оформление SIM-карт");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 660));
        setSize(new Dimension(1280, 800));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        mainPanel.setBackground(BACKGROUND);

        mainPanel.add(buildFormPanel(), BorderLayout.NORTH);
        mainPanel.add(buildCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(buildBottomPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
        wireListeners();
    }

    public void setListener(SimShopListener listener) {
        this.listener = listener;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        styleCard(panel, "Новое оформление");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Строка 1
        fullNameField = new JTextField(25);
        seriesField = new JTextField(8);
        numberField = new JTextField(10);
        codeField = new JTextField(10);

        addLabelAndField(panel, "ФИО клиента", fullNameField, gbc, 0, 0, 3);
        addLabelAndField(panel, "Серия паспорта", seriesField, gbc, 3, 0, 1);
        addLabelAndField(panel, "Номер паспорта", numberField, gbc, 4, 0, 1);
        addLabelAndField(panel, "Код подразделения", codeField, gbc, 5, 0, 1);

        // Строка 2
        phoneField = new JTextField(15);
        dateField = new JTextField(10);
        dateField.setText(ShopDates.TRAINING_DATE.format(ShopDates.FORMAT));
        formTariffBox = new JComboBox<>(Tariffs.ALL.toArray(new String[0]));

        addLabelAndField(panel, "Номер телефона", phoneField, gbc, 0, 1, 1);
        addLabelAndField(panel, "Дата оформления", dateField, gbc, 1, 1, 1);
        addLabelAndField(panel, "Тариф", formTariffBox, gbc, 2, 1, 1);

        addButton = new JButton("Оформить");
        // Принудительно используем базовый UI, чтобы цвета применялись везде
        addButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        addButton.setOpaque(true);
        addButton.setBackground(ACCENT);
        addButton.setForeground(Color.WHITE);
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.setFocusPainted(true);
        addButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        addLabelAndField(panel, " ", addButton, gbc, 3, 1, 1);

        errorLabel = new JLabel(" ", SwingConstants.LEFT);
        errorLabel.setForeground(new Color(175, 35, 35));
        errorLabel.setPreferredSize(new Dimension(245, 36));
        addLabelAndField(panel, " ", errorLabel, gbc, 4, 1, 2);

        return panel;
    }

    private void addLabelAndField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int x, int y, int width) {
        gbc.gridy = y; gbc.gridx = x; gbc.gridwidth = width;
        gbc.weightx = width; // Вес растяжения пропорционален ширине — колонки останутся ровными
        JPanel wrapper = new JPanel(new BorderLayout(0, 3));
        wrapper.setOpaque(false);
        wrapper.add(new JLabel(labelText), BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        panel.add(wrapper, gbc);
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(buildFilterPanel(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 10, 10, 10)));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        filters.setOpaque(false);

        filterTariffBox = new JComboBox<>();
        filterTariffBox.addItem(ALL_TARIFFS);
        for (String t : Tariffs.ALL) filterTariffBox.addItem(t);

        filterTariffBox.setPreferredSize(new Dimension(180, 26));
        filterNameField = new JTextField(22);
        filterCountLabel = new JLabel("Показано 0 из 0 записей");
        filterCountLabel.setFont(filterCountLabel.getFont().deriveFont(Font.BOLD));

        JPanel tarWrapper = new JPanel(new BorderLayout(0, 3));
        tarWrapper.setOpaque(false);
        tarWrapper.add(new JLabel("Тариф"), BorderLayout.NORTH);
        tarWrapper.add(filterTariffBox, BorderLayout.CENTER);

        JPanel nameWrapper = new JPanel(new BorderLayout(0, 3));
        nameWrapper.setOpaque(false);
        nameWrapper.add(new JLabel("ФИО содержит"), BorderLayout.NORTH);
        nameWrapper.add(filterNameField, BorderLayout.CENTER);

        filters.add(tarWrapper);
        filters.add(nameWrapper);
        JLabel hint = new JLabel("Пересчёт автоматический");
        hint.setForeground(Color.DARK_GRAY);
        filters.add(hint);
        panel.add(filters, BorderLayout.CENTER);
        panel.add(filterCountLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        styleCard(panel, "Журнал оформлений (только чтение)");

        tableModel = new SimSaleTableModel();
        table = new JTable(tableModel);
        table.setRowHeight(27);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(220, 226, 233));
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(232, 237, 243));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {45, 105, 250, 155, 110, 90, 145};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Выравнивание по центру для колонок №, Дата, Цена, Тариф
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);
        bottom.add(buildStatsPanel(), BorderLayout.CENTER);
        bottom.add(buildStatusBar(), BorderLayout.SOUTH);
        return bottom;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        panel.setPreferredSize(new Dimension(0, 200));
        panel.setOpaque(false);

        // 1. Оформлено за период
        JPanel p1 = new JPanel(new BorderLayout());
        styleCard(p1, "Оформлено за период");
        periodBox = new JComboBox<>(new String[]{"День", "Неделя", "Месяц", "Год"});
        periodCountLabel = new JLabel("0", SwingConstants.CENTER);
        periodCountLabel.setFont(new Font("Arial", Font.BOLD, 36));
        periodCountLabel.setForeground(ACCENT);

        JPanel p1Top = new JPanel(new BorderLayout(0, 4));
        p1Top.setOpaque(false);
        p1Top.add(new JLabel("Период"), BorderLayout.NORTH);
        p1Top.add(periodBox, BorderLayout.CENTER);
        p1.add(p1Top, BorderLayout.NORTH);
        p1.add(periodCountLabel, BorderLayout.CENTER);
        p1.add(new JLabel("номеров за выбранный период", SwingConstants.CENTER), BorderLayout.SOUTH);

        // 2. Выручка по тарифу
        JPanel p2 = new JPanel(new BorderLayout());
        styleCard(p2, "Выручка по тарифу");
        statTariffBox = new JComboBox<>(Tariffs.ALL.toArray(new String[0]));
        tariffRevenueLabel = new JLabel("0 ₽", SwingConstants.CENTER);
        tariffRevenueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        tariffRevenueLabel.setForeground(ACCENT);

        JPanel p2Top = new JPanel(new BorderLayout(0, 4));
        p2Top.setOpaque(false);
        p2Top.add(new JLabel("Тариф"), BorderLayout.NORTH);
        p2Top.add(statTariffBox, BorderLayout.CENTER);
        p2.add(p2Top, BorderLayout.NORTH);
        p2.add(tariffRevenueLabel, BorderLayout.CENTER);
        p2.add(new JLabel("выручка по выбранному тарифу", SwingConstants.CENTER), BorderLayout.SOUTH);

        // 3. Топ-3 тарифа
        JPanel p3 = new JPanel(new BorderLayout());
        styleCard(p3, "Топ-3 тарифа");
        top3Model = new DefaultListModel<>();
        JList<String> top3List = new JList<>(top3Model);
        top3List.setFont(new Font("Arial", Font.PLAIN, 14));
        top3List.setVisibleRowCount(3);
        top3List.setFixedCellHeight(30);
        JScrollPane topScroll = new JScrollPane(top3List);
        topScroll.setBorder(BorderFactory.createEmptyBorder());
        p3.add(topScroll, BorderLayout.CENTER);

        panel.add(p1);
        panel.add(p2);
        panel.add(p3);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(232, 237, 243));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                new EmptyBorder(12, 8, 12, 8)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        left.setOpaque(false);
        statusRecordsLabel = new JLabel("Записей: 0");
        statusRevenueLabel = new JLabel("Выручка: 0 ₽");
        statusAverageLabel = new JLabel("Средний чек: —");

        Font bold = new Font("Arial", Font.BOLD, 12);
        statusRecordsLabel.setFont(bold);
        statusRevenueLabel.setFont(bold);
        statusAverageLabel.setFont(bold);

        left.add(statusRecordsLabel);
        left.add(statusRevenueLabel);
        left.add(statusAverageLabel);

        statusUniqueLabel = new JLabel("Уникальных клиентов: 0");
        statusUniqueLabel.setFont(bold);
        statusUniqueLabel.setForeground(Color.GRAY);

        p.add(left, BorderLayout.WEST);
        p.add(statusUniqueLabel, BorderLayout.EAST);
        return p;
    }

    private static void styleCard(JPanel panel, String title) {
        panel.setBackground(Color.WHITE);
        var border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER), title);
        border.setTitleColor(TEXT);
        border.setTitleFont(new Font(Font.DIALOG, Font.BOLD, 14));
        panel.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(7, 8, 8, 8)));
    }

    private void wireListeners() {
        addButton.addActionListener(e -> { if (listener != null) listener.onAdd(); });
        filterTariffBox.addActionListener(e -> { if (listener != null) listener.onFilterChanged(); });
        filterNameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { notifyFilterChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { notifyFilterChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { notifyFilterChanged(); }
        });
        periodBox.addActionListener(e -> { if (listener != null) listener.onPeriodChanged(); });
        statTariffBox.addActionListener(e -> { if (listener != null) listener.onStatTariffChanged(); });
    }

    private void notifyFilterChanged() {
        if (listener != null) listener.onFilterChanged();
    }

    // ================= РЕАЛИЗАЦИЯ SimShopView =================

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText()
        };
    }

    @Override
    public String formTariff() {
        return (String) formTariffBox.getSelectedItem();
    }

    @Override public String filterTariff() { return (String) filterTariffBox.getSelectedItem(); }
    @Override public String filterName() { return filterNameField.getText(); }
    @Override public String statPeriod() { return (String) periodBox.getSelectedItem(); }
    @Override public String statTariff() { return (String) statTariffBox.getSelectedItem(); }

    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setData(list, java.util.stream.IntStream.rangeClosed(1, list.size()).boxed().toList());
    }

    @Override
    public void showTable(List<SimSale> list, List<Integer> numbers) {
        tableModel.setData(list, numbers);
    }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        filterCountLabel.setText("Показано " + shown + " из " + total + " записей");
        statusRecordsLabel.setText("Показано " + shown + " из " + total);
        statusRevenueLabel.setText("Выручка: " + revenue + " ₽");
        statusAverageLabel.setText("Средний чек: " + average + ("—".equals(average) ? "" : " ₽"));
    }

    @Override public void showPeriodCount(int n) { periodCountLabel.setText(String.valueOf(n)); }
    @Override public void showTariffRevenue(int sum) { tariffRevenueLabel.setText(sum + " ₽"); }
    @Override public void showUnique(int n) { statusUniqueLabel.setText("Уникальных клиентов: " + n); }

    @Override
    public void showTop3(List<String> lines) {
        top3Model.clear();
        if (lines != null) {
            for (String line : lines) {
                top3Model.addElement(line);
            }
        }
    }

    @Override
    public void showError(String message) {
        if (message == null) {
            clearError();
            return;
        }
        // HTML используется только для переноса длинного сообщения в пределах формы.
        String safe = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        errorLabel.setText("<html><body style='width:175px'>" + safe + "</body></html>");
        errorLabel.setToolTipText(message);
    }

    @Override
    public void clearError() {
        errorLabel.setText(" ");
        errorLabel.setToolTipText(null);
    }

    // ================= МОДЕЛЬ ТАБЛИЦЫ =================

    private static class SimSaleTableModel extends AbstractTableModel {
        private final String[] columns = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"};
        private List<SimSale> data = List.of();
        private List<Integer> numbers = List.of();

        public void setData(List<SimSale> newData, List<Integer> newNumbers) {
            if (newData.size() != newNumbers.size()) throw new IllegalArgumentException("Номера строк");
            data = List.copyOf(newData);
            numbers = List.copyOf(newNumbers);
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }
        @Override public boolean isCellEditable(int row, int col) { return false; }

        @Override
        public Object getValueAt(int rowIndex, int colIndex) {
            SimSale sale = data.get(rowIndex);
            return switch (colIndex) {
                case 0 -> numbers.get(rowIndex);
                case 1 -> sale.date().format(ShopDates.FORMAT);
                case 2 -> sale.fullName();
                case 3 -> sale.phone();
                case 4 -> sale.tariff();
                case 5 -> sale.price();
                case 6 -> sale.passportSeries() + " " + sale.passportNumber();
                default -> throw new IndexOutOfBoundsException(colIndex);
            };
        }
    }
}
