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
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicProgressBarUI;

/** Les petites fenêtres : l'attente au démarrage, puis celle qui permet de quitter l'application. */
final class DesktopWindow {
    private static final String TITLE = "Les Fragments d'Instants";
    /** Ne contient pas « Les Fragments » : les essais automatiques cherchent ce texte pour la fenêtre finale. */
    private static final String STARTING_TITLE = "Démarrage - Fragments d'Instants";
    private static final Color NIGHT = new Color(0x1A053B);
    private static final Color IVORY = new Color(0xF2E8D5);
    private static final Color FOREST = new Color(0x234236);
    private static final Color GOLD = new Color(0xB08D57);

    /** La fenêtre d'attente, tant qu'elle est affichée. Utilisée seulement par le fil de Swing. */
    private static JFrame startingFrame;

    private DesktopWindow() {
    }

    /** À afficher dès le lancement : elle disparaît avec show ou showError. */
    static void showStarting() {
        SwingUtilities.invokeLater(() -> {
            try {
                buildStarting();
            } catch (Throwable e) {
                System.err.println("Fenêtre de démarrage indisponible : " + e);
            }
        });
    }

    static void show(Runnable open, Runnable quit) {
        SwingUtilities.invokeLater(() -> {
            closeStarting();
            try {
                build(open, quit);
            } catch (Throwable e) {
                // Sans affichage graphique, l'application reste utilisable dans le navigateur.
                System.err.println("Fenêtre indisponible : " + e);
            }
        });
    }

    private static void buildStarting() {
        JProgressBar bar = new JProgressBar();
        bar.setUI(new BasicProgressBarUI()); // même aspect sur les trois systèmes
        bar.setIndeterminate(true);
        bar.setBackground(FOREST);
        bar.setForeground(GOLD);
        bar.setBorder(BorderFactory.createLineBorder(GOLD));

        // Pas d'arrêt en fermant la fenêtre : la base de données est peut-être en train d'être créée.
        startingFrame = frame(STARTING_TITLE, text("L'application démarre, un petit instant…<br>"
                + "Ton navigateur s'ouvrira tout seul."), bar);
        startingFrame.setVisible(true);
    }

    private static void closeStarting() {
        if (startingFrame != null) {
            startingFrame.dispose();
            startingFrame = null;
        }
    }

    private static void build(Runnable open, Runnable quit) {
        JLabel text = text("L'application est ouverte dans ton navigateur.<br>"
                + "Garde cette petite fenêtre pendant que tu l'utilises.");

        JButton openButton = button("Ouvrir l'application", open);
        JButton quitButton = button("Quitter", quit);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(openButton);
        buttons.add(quitButton);

        JFrame frame = frame(TITLE, text, buttons);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                quit.run();
            }
        });
        frame.setVisible(true);
    }

    private static JLabel text(String html) {
        JLabel text = new JLabel("<html><div style='text-align:center'>" + html + "</div></html>",
                SwingConstants.CENTER);
        text.setForeground(IVORY);
        text.setFont(text.getFont().deriveFont(Font.PLAIN, 14f));
        return text;
    }

    /** Une fenêtre aux couleurs de l'application, prête à être affichée. */
    private static JFrame frame(String title, JComponent center, JComponent south) {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(NIGHT);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        content.add(center, BorderLayout.CENTER);
        content.add(south, BorderLayout.SOUTH);

        JFrame frame = new JFrame(title);
        URL icon = DesktopWindow.class.getResource("/desktop-icon.png");
        if (icon != null) {
            frame.setIconImage(new ImageIcon(icon).getImage());
        }
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setContentPane(content);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        return frame;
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
        SwingUtilities.invokeLater(DesktopWindow::closeStarting);
        try {
            JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
        } catch (Throwable e) {
            System.err.println(message);
        }
    }
}
