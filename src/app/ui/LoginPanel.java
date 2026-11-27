package app.ui;

import app.service.AuthServices;
import java.awt.*;
import java.awt.event.*;

public class LoginPanel extends Panel {

    static final Color BG      = new Color(0x0a, 0x0a, 0x0f);
    static final Color SURFACE = new Color(0x13, 0x13, 0x1a);
    static final Color ACCENT  = new Color(0x7c, 0x6f, 0xff);
    static final Color ACCENT2 = new Color(0xff, 0x6f, 0x91);
    static final Color TEXT    = new Color(0xf0, 0xef, 0xff);
    static final Color MUTED   = new Color(0x6b, 0x6a, 0x85);
    static final Color BORDER  = new Color(0x2a, 0x2a, 0x38);

    private final Runnable onStart;
    private TextField nameField;
    private Label statusLabel;

    public LoginPanel(Runnable onStart) {
        this.onStart = onStart;
        setBackground(BG);
        setLayout(null);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { buildUI(); }
            @Override public void componentShown(ComponentEvent e)   { buildUI(); }
        });
    }

    void buildUI() {
        int W = getWidth(), H = getHeight();
        if (W < 10 || H < 10) return;
        removeAll();

        int cx = W / 2, cy = H / 2;

        Label logo = new Label("Speedster Typing Test", Label.CENTER);
        logo.setFont(new Font("Monospaced", Font.BOLD, 35));
        logo.setForeground(TEXT); logo.setBackground(BG);
        logo.setBounds(cx - 220, cy - 200, 440, 80);
        add(logo);

        Label sub = new Label("Typing Speed Tester  -  Java AWT Edition", Label.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(MUTED); sub.setBackground(BG);
        sub.setBounds(cx - 260, cy - 115, 520, 26);
        add(sub);

        Label prompt = new Label("Enter your name to begin:", Label.CENTER);
        prompt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        prompt.setForeground(TEXT); prompt.setBackground(BG);
        prompt.setBounds(cx - 160, cy - 60, 320, 22);
        add(prompt);

        nameField = new TextField();
        nameField.setFont(new Font("Monospaced", Font.PLAIN, 16));
        nameField.setBackground(SURFACE); nameField.setForeground(TEXT);
        nameField.setBounds(cx - 160, cy - 32, 320, 38);
        nameField.addActionListener(e -> handleStart());
        add(nameField);

        Button btn = new Button("START TEST");
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(ACCENT); btn.setForeground(Color.WHITE);
        btn.setBounds(cx - 110, cy + 20, 220, 42);
        btn.addActionListener(e -> handleStart());
        add(btn);

        statusLabel = new Label("", Label.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        statusLabel.setForeground(ACCENT2); statusLabel.setBackground(BG);
        statusLabel.setBounds(cx - 220, cy + 74, 440, 22);
        add(statusLabel);

        Label footer = new Label("© 2026 Speedster Typing Test  |  4 Difficulty Modes  |  5 Timer Options  |  All Rights Reserved", Label.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(MUTED); footer.setBackground(BG);
        footer.setBounds(cx - 270, H - 46, 540, 20);
        add(footer);

        nameField.requestFocus();
        validate(); repaint();
    }

    private void handleStart() {
        String name = nameField != null ? nameField.getText().trim() : "";
        if (name.isEmpty()) {
            if (statusLabel != null) statusLabel.setText("Please enter your name first!");
            return;
        }
        AuthServices.getInstance().setCurrentUser(name);
        onStart.run();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        int W = getWidth(), H = getHeight();
        g.setColor(ACCENT);
        g.fillRect(0, 0, 5, H);
        g.setColor(new Color(0x7c, 0x6f, 0xff, 35));
        g.fillOval(W - 220, -90, 340, 340);
        g.setColor(new Color(0xff, 0x6f, 0x91, 25));
        g.fillOval(W - 150, -20, 210, 210);
    }
}
