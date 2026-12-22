import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import Gui.QuanLyThuocGUI;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Khánh viết code hiển thị QuanLyThuocGUI tại đây
        SwingUtilities.invokeLater(() -> {
            QuanLyThuocGUI gui = new QuanLyThuocGUI();
            gui.setLocationRelativeTo(null);
            gui.setVisible(true);
        });
    }
}
