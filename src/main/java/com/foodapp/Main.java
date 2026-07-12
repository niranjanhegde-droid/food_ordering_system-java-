package com.foodapp;

import com.foodapp.ui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Nimbus gives a cleaner base than the default Metal L&F for our custom-painted components
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // fall back to default look and feel
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
