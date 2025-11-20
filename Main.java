import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск приложения...");

        SwingUtilities.invokeLater(() -> {
            new CombinedSwingApp().setVisible(true);
        });
    }
}