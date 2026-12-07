package spmk;

import javax.swing.SwingUtilities;
import spmk.ui.LoginFrame;
import spmk.ui.UiStyle;

public class Main {
    public static void main(String[] args) {
        // FlatLaf bersifat opsional: dipakai bila library-nya ada di classpath.
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null);
        } catch (Throwable ignored) {
            // lanjut dengan tampilan bawaan Java
        }
        UiStyle.installTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
