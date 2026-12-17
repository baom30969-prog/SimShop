package simshop;

import simshop.model.SimShopModel;
import simshop.presenter.SimShopPresenter;
import simshop.view.SwingSimShopView;

import javax.swing.*;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Одинаковый базовый Swing-стиль в Windows, Linux и macOS.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (UnsupportedLookAndFeelException | ReflectiveOperationException ex) {
                System.err.println("Не удалось установить стиль Swing: " + ex.getMessage());
            }
            SwingSimShopView view = new SwingSimShopView();
            SimShopModel model = new SimShopModel();
            SimShopPresenter presenter = new SimShopPresenter(view, model);
            view.setListener(presenter);
            view.setVisible(true);
        });
    }
}
