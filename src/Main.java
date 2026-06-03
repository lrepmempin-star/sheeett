import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            DataManager.getInstance().loadData();
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
