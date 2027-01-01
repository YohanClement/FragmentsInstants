package com.fragmentsinstants.desktop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicButtonUI;

/** La petite fenêtre qui montre que l'application tourne, et qui permet de la quitter. */
final class DesktopWindow {
    private static final String TITLE = "Les Fragments d'Instants";
    private static final Color NIGHT = new Color(0x1A053B);
    private static final Color IVORY = new Color(0xF2E8D5);
    private static final Color FOREST = new Color(0x234236);
    private static final Color GOLD = new Color(0xB08D57);

    private DesktopWindow() {
    }

    static void show(Runnable open, Runnable quit) {
        SwingUtilities.invokeLater(() -> {
            try {
                build(open, quit);
            } catch (Throwable e) {
                // Sans affichage graphique, l'application reste utilisable dans le navigateur.
                System.err.println("Fenêtre indisponible : " + e);
            }
        });
    }

    private static void build(Runnable open, Runnable quit) {
        JLabel text = new JLabel("<html><div style='text-align:center'>L'application est ouverte dans ton "
                + "navigateur.<br>Garde cette petite fenêtre pendant que tu l'utilises.</div></html>",
                SwingConstants.CENTER);
        text.setForeground(IVORY);
        text.setFont(text.getFont().deriveFont(Font.PLAIN, 14f));

        JButton openButton = button("Ouvrir l'application", open);
        JButton quitButton = button("Quitter", quit);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(openButton);
        buttons.add(quitButton);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(NIGHT);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        content.add(text, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        JFrame frame = new JFrame(TITLE);
        URL icon = DesktopWindow.class.getResource("/desktop-icon.png");
        if (icon != null) {
            frame.setIconImage(new ImageIcon(icon).getImage());
        }
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                quit.run();
            }
        });
        frame.setContentPane(content);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.setUI(new BasicButtonUI()); // même aspect sur les trois systèmes
        button.setBackground(FOREST);
        button.setForeground(IVORY);
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 13f));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD), BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        button.addActionListener(event -> action.run());
        return button;
    }

    static void showError(String message) {
        try {
            JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
        } catch (Throwable e) {
            System.err.println(message);
        }
    }
}
