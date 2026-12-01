import ui.SmartDeliveryUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String operatorName = SmartDeliveryUI.showLoginAndGetUser(null);
            if (operatorName != null) {
                new SmartDeliveryUI(operatorName).setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}