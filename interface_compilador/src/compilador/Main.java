package compilador;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CompilerFrame frame = new CompilerFrame();
            frame.setVisible(true);
        });
    }
}
