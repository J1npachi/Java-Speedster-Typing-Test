package app.ui;

import java.awt.*;
import java.awt.event.*;

public class MainFrame extends Frame {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 660;

    private LoginPanel loginPanel;
    private TypingPanel typingPanel;
    private CardLayout cardLayout;

    public MainFrame() {
        super("Speedster Typing Test - Java AWT Edition ");

        cardLayout = new CardLayout();
        setLayout(cardLayout);
        setBackground(LoginPanel.BG);

        // Make maximizable / resizable
        setResizable(true);
        setMinimumSize(new Dimension(700, 500));

        loginPanel = new LoginPanel(this::showTypingPanel);
        typingPanel = new TypingPanel();

        add(loginPanel, "login");
        add(typingPanel, "test");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        // Center on screen
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation((screen.width - WIDTH) / 2, (screen.height - HEIGHT) / 2);
        setSize(WIDTH, HEIGHT);
        setVisible(true);

        // Show login first
        cardLayout.show(this, "login");

        // Trigger buildUI after frame is visible and sized
        EventQueue.invokeLater(() -> {
            loginPanel.buildUI();
        });
    }

    private void showTypingPanel() {
        cardLayout.show(this, "test");
        EventQueue.invokeLater(() -> {
            typingPanel.buildUI();
            typingPanel.requestFocusInWindow();
        });
    }
}



