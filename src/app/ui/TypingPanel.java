package app.ui;

import app.service.AuthServices;
import app.service.TypingEngine;
import app.service.TypingEngine.Difficulty;

import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

public class TypingPanel extends Panel {

    private static final Color BG      = LoginPanel.BG;
    private static final Color SURFACE = LoginPanel.SURFACE;
    private static final Color ACCENT  = LoginPanel.ACCENT;
    private static final Color ACCENT2 = LoginPanel.ACCENT2;
    private static final Color TEXT    = LoginPanel.TEXT;
    private static final Color MUTED   = LoginPanel.MUTED;
    private static final Color BORDER  = LoginPanel.BORDER;
    static final Color GREEN  = new Color(0x4f, 0xff, 0xb0);
    static final Color RED    = new Color(0xff, 0x4f, 0x6a);

    // ── Timer options ─────────────────────────────────────────────────────────
    private static final int[]    TIMER_OPTIONS = {15, 30, 60, 120, 300};
    private static final String[] TIMER_LABELS  = {"15s", "30s", "60s", "2m", "5m"};
    private int selectedTimerIdx = 2; // default 60s
    private int totalTime        = 60;
    private int timeLeft         = 60;

    // ── State ─────────────────────────────────────────────────────────────────
    private TypingEngine engine;
    private Timer countdownTimer;
    private String typedText   = "";
    private String savedPrompt = "";
    private String[] savedWords = new String[0];
    private boolean testDone   = false;

    // ── UI ────────────────────────────────────────────────────────────────────
    private StatCard wpmCard, accCard, timerCard, errCard;
    private Label statusLabel, highScoreLabel, userLabel;
    private PromptCanvas promptCanvas;
    private TextField inputField;
    private Button[] diffBtns;
    private Button[] timerBtns;
    private ProgressBar progressBar;

    private static final String[] DIFF_LABELS = {"Easy", "Medium", "Hard", "Code"};
    private int selectedDiffIdx = 0;

    private static final int REFILL_THRESHOLD = 8;

    public TypingPanel() {
        engine = new TypingEngine(Difficulty.EASY);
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

        int pad = 28;
        int y   = 14;

        // ── Header ────────────────────────────────────────────────────────────
        Label logo = new Label("Speedster Typing Test");
        logo.setFont(new Font("Monospaced", Font.BOLD, 22));
        logo.setForeground(TEXT); logo.setBackground(BG);
        logo.setBounds(pad, y, 450, 28);
        add(logo);

        userLabel = new Label("Player: " + AuthServices.getInstance().getCurrentUser(), Label.RIGHT);
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userLabel.setForeground(MUTED); userLabel.setBackground(BG);
        userLabel.setBounds(W - 260, y, 232, 28);
        add(userLabel);

        y += 38;

        // ── Difficulty + Timer (same row) ─────────────────────────────────────────
        Label diffLbl = new Label("Difficulty:");
        diffLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        diffLbl.setForeground(MUTED); diffLbl.setBackground(BG);
        diffLbl.setBounds(pad, y + 6, 70, 18);
        add(diffLbl);

        diffBtns = new Button[4];
        int bw = 75, bh = 28, gap = 6;
        for (int i = 0; i < 4; i++) {
            Button b = new Button(DIFF_LABELS[i]);
            b.setFont(new Font("SansSerif", Font.BOLD, 11));
            b.setBounds(pad + 76 + i * (bw + gap), y, bw, bh);
            styleBtn(b, i == selectedDiffIdx);
            final int idx = i;
            b.addActionListener(e -> switchDifficulty(idx));
            diffBtns[i] = b;
            add(b);
        }

        Label timeLbl = new Label("Timer:");
        timeLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        timeLbl.setForeground(MUTED); timeLbl.setBackground(BG);
        int tw = 50;
        int timerRowWidth = TIMER_OPTIONS.length * (tw + gap);
        timeLbl.setBounds(W - pad - timerRowWidth - 52, y + 6, 50, 18);
        add(timeLbl);

        timerBtns = new Button[TIMER_OPTIONS.length];
        for (int i = 0; i < TIMER_OPTIONS.length; i++) {
            Button b = new Button(TIMER_LABELS[i]);
            b.setFont(new Font("SansSerif", Font.BOLD, 11));
            b.setBounds(W - pad - timerRowWidth + i * (tw + gap), y, tw, bh);
            styleBtn(b, i == selectedTimerIdx);
            final int idx = i;
            b.addActionListener(e -> switchTimer(idx));
            timerBtns[i] = b;
            add(b);
        }

        y += 42;

        // ── Stat cards ────────────────────────────────────────────────────────
        int cardW = (W - pad * 2 - 30) / 4;
        int cardH = 72;

        wpmCard   = new StatCard("WPM",      "0",    ACCENT);
        accCard   = new StatCard("ACCURACY", "100%", GREEN);
        timerCard = new StatCard("TIME",     TIMER_LABELS[selectedTimerIdx], TEXT);
        errCard   = new StatCard("ERRORS",   "0",    RED);

        wpmCard.setBounds  (pad,                   y, cardW, cardH); add(wpmCard);
        accCard.setBounds  (pad + (cardW+10),       y, cardW, cardH); add(accCard);
        timerCard.setBounds(pad + (cardW+10)*2,     y, cardW, cardH); add(timerCard);
        errCard.setBounds  (pad + (cardW+10)*3,     y, cardW, cardH); add(errCard);

        y += cardH + 12;

        // ── Progress bar ──────────────────────────────────────────────────────
        progressBar = new ProgressBar();
        progressBar.setBounds(pad, y, W - pad * 2, 6);
        add(progressBar);
        y += 14;

        // ── Prompt canvas ─────────────────────────────────────────────────────
        int promptH = Math.max(100, H - y - 112);
        promptCanvas = new PromptCanvas(engine.getCurrentWords());
        promptCanvas.setBounds(pad, y, W - pad * 2, promptH);
        add(promptCanvas);
        y += promptH + 10;

        // ── Input field ───────────────────────────────────────────────────────
        inputField = new TextField();
        inputField.setFont(new Font("Monospaced", Font.PLAIN, 15));
        inputField.setBackground(new Color(0x1c, 0x1c, 0x26));
        inputField.setForeground(TEXT);
        inputField.setBounds(pad, y, W - pad * 2, 40);
        inputField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { handleTyping(); }
        });
        add(inputField);
        y += 52;

        // ── Controls ─────────────────────────────────────────────────────────
        Button resetBtn = new Button("Reset");
        resetBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        resetBtn.setBackground(SURFACE); resetBtn.setForeground(MUTED);
        resetBtn.setBounds(W - pad - 190, y, 85, 28);
        resetBtn.addActionListener(e -> resetTest());
        add(resetBtn);

        Button newBtn = new Button("New Test");
        newBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        newBtn.setBackground(ACCENT); newBtn.setForeground(Color.WHITE);
        newBtn.setBounds(W - pad - 95, y, 95, 28);
        newBtn.addActionListener(e -> newTest());
        add(newBtn);

        statusLabel = new Label("", Label.LEFT);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel.setForeground(ACCENT2); statusLabel.setBackground(BG);
        statusLabel.setBounds(pad, y + 4, W - pad * 2 - 210, 20);
        add(statusLabel);

        highScoreLabel = new Label("Best: -- WPM", Label.RIGHT);
        highScoreLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        highScoreLabel.setForeground(MUTED); highScoreLabel.setBackground(BG);
        highScoreLabel.setBounds(W - pad - 200, y + 32, 200, 20);
        add(highScoreLabel);

        savedPrompt = engine.getPrompt();
        savedWords  = engine.getCurrentWords().clone();

        updateHighScore();
        inputField.requestFocus();
        validate(); repaint();
    }

    // ── Button styling ────────────────────────────────────────────────────────
    private void styleBtn(Button b, boolean active) {
        if (active) { b.setBackground(new Color(0x2a, 0x24, 0x55)); b.setForeground(ACCENT); }
        else        { b.setBackground(SURFACE); b.setForeground(MUTED); }
    }

    private void switchDifficulty(int idx) {
        selectedDiffIdx = idx;
        for (int i = 0; i < diffBtns.length; i++) styleBtn(diffBtns[i], i == idx);
        engine.setDifficulty(Difficulty.values()[idx]);
        savedPrompt = engine.getPrompt();
        savedWords  = engine.getCurrentWords().clone();
        clearTest(engine.getCurrentWords());
    }

    private void switchTimer(int idx) {
        selectedTimerIdx = idx;
        totalTime = TIMER_OPTIONS[idx];
        timeLeft  = totalTime;
        for (int i = 0; i < timerBtns.length; i++) styleBtn(timerBtns[i], i == idx);
        if (timerCard != null) { timerCard.setValue(TIMER_LABELS[idx]); timerCard.repaint(); }
        clearTest(engine.getCurrentWords());
    }

    // ── Typing ────────────────────────────────────────────────────────────────
    private void handleTyping() {
        if (testDone || inputField == null) return;
        typedText = inputField.getText();

        if (!typedText.isEmpty() && !engine.isStarted()) {
            engine.start();
            startCountdown();
        }

        int completedWords = engine.getCompletedWordCount(typedText);
        int totalWords     = engine.getTotalWordCount();
        if (totalWords - completedWords <= REFILL_THRESHOLD) {
            engine.appendMoreWords();
            if (promptCanvas != null) promptCanvas.setWords(engine.getCurrentWords());
        }

        int    wpm    = engine.computeWPM(typedText.length());
        double acc    = engine.computeAccuracy(typedText);
        int    errors = engine.computeErrors(typedText);

        if (wpmCard != null) { wpmCard.setValue(String.valueOf(wpm));          wpmCard.repaint(); }
        if (accCard != null) { accCard.setValue(String.format("%.0f%%", acc)); accCard.repaint(); }
        if (errCard != null) { errCard.setValue(String.valueOf(errors));        errCard.repaint(); }

        if (promptCanvas != null) {
            promptCanvas.setTyped(typedText);
            promptCanvas.setWordStates(engine.getWordStates(typedText));
            promptCanvas.setCurrentWordTyped(engine.getCurrentWordTyped(typedText));
            promptCanvas.setCompletedWordCount(completedWords);
            promptCanvas.repaint();
        }
        if (progressBar != null) progressBar.repaint();
    }

    private void startCountdown() {
        timeLeft = totalTime;
        countdownTimer = new Timer(true);
        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                timeLeft--;
                EventQueue.invokeLater(() -> {
                    if (timerCard != null) {
                        timerCard.setValueColor(timeLeft <= 10 ? RED : TEXT);
                        timerCard.setValue(formatTime(timeLeft));
                        timerCard.repaint();
                    }
                    if (progressBar != null) progressBar.repaint();
                });
                if (timeLeft <= 0) { cancel(); EventQueue.invokeLater(() -> finishTest()); }
            }
        }, 1000, 1000);
    }

    private String formatTime(int s) {
        if (s >= 60) return (s / 60) + "m " + (s % 60) + "s";
        return s + "s";
    }

    private void finishTest() {
        if (testDone) return;
        testDone = true;
        if (countdownTimer != null) countdownTimer.cancel();
        if (inputField != null) inputField.setEnabled(false);

        int    wpm = engine.computeWPM(typedText.length());
        double acc = engine.computeAccuracy(typedText);
        boolean nr = AuthServices.getInstance().saveResult(wpm, acc);

        if (statusLabel != null)
            statusLabel.setText(String.format("Done!  %d WPM  |  %.0f%% accuracy%s",
                    wpm, acc, nr ? "  ** NEW HIGH SCORE! **" : ""));
        updateHighScore();
    }

    private void resetTest() { clearTest(savedWords); }

    private void newTest() {
        engine.generatePrompt();
        savedPrompt = engine.getPrompt();
        savedWords  = engine.getCurrentWords().clone();
        clearTest(engine.getCurrentWords());
    }

    private void clearTest(String[] words) {
        if (countdownTimer != null) countdownTimer.cancel();
        testDone  = false;
        typedText = "";
        timeLeft  = totalTime;
        engine.reset();

        if (inputField   != null) { inputField.setEnabled(true); inputField.setText(""); inputField.requestFocus(); }
        if (wpmCard      != null) { wpmCard.setValue("0");    wpmCard.repaint(); }
        if (accCard      != null) { accCard.setValue("100%"); accCard.repaint(); }
        if (timerCard    != null) { timerCard.setValue(TIMER_LABELS[selectedTimerIdx]); timerCard.setValueColor(TEXT); timerCard.repaint(); }
        if (errCard      != null) { errCard.setValue("0");    errCard.repaint(); }
        if (statusLabel  != null) statusLabel.setText("");
        if (promptCanvas != null) {
            promptCanvas.setWords(words);
            promptCanvas.setTyped("");
            promptCanvas.setWordStates(null);
            promptCanvas.setCompletedWordCount(0);
            promptCanvas.repaint();
        }
        if (progressBar  != null) progressBar.repaint();
        updateHighScore();
    }

    private void updateHighScore() {
        int hs = AuthServices.getInstance().getHighScore();
        if (highScoreLabel != null)
            highScoreLabel.setText(hs > 0 ? "Best: " + hs + " WPM" : "Best: -- WPM");
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setColor(ACCENT);
        g.fillRect(0, 0, 5, getHeight());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Inner Canvas classes
    // ══════════════════════════════════════════════════════════════════════════

    static class StatCard extends Canvas {
        private final String label;
        private String value;
        private Color  valueColor;

        StatCard(String label, String value, Color valueColor) {
            this.label = label; this.value = value; this.valueColor = valueColor;
            setBackground(SURFACE);
        }
        void setValue(String v)     { this.value = v; }
        void setValueColor(Color c) { this.valueColor = c; }

        @Override public void paint(Graphics g) {
            int W = getWidth(), H = getHeight();
            g.setColor(SURFACE); g.fillRect(0, 0, W, H);
            g.setColor(BORDER);  g.drawRect(0, 0, W-1, H-1);
            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.drawString(label, 12, 18);
            g.setColor(valueColor);
            g.setFont(new Font("Monospaced", Font.BOLD, 24));
            g.drawString(value, 12, H - 14);
        }
    }

    class PromptCanvas extends Canvas {
        private String[] words;
        private String   typed            = "";
        private int[]    wordStates       = null;
        private String   currentWordTyped = "";
        private int      completedCount   = 0;

        PromptCanvas(String[] words) { this.words = words; setBackground(SURFACE); }

        void setWords(String[] w)             { this.words = w; }
        void setTyped(String t)               { this.typed = t; }
        void setWordStates(int[] s)           { this.wordStates = s; }
        void setCurrentWordTyped(String w)    { this.currentWordTyped = w; }
        void setCompletedWordCount(int count) { this.completedCount = count; }

        @Override
        public void paint(Graphics g) {
            int W = getWidth(), H = getHeight();
            g.setColor(SURFACE); g.fillRect(0, 0, W, H);
            g.setColor(BORDER);  g.drawRect(0, 0, W-1, H-1);

            if (words == null || words.length == 0) return;

            g.setFont(new Font("Monospaced", Font.PLAIN, 15));
            FontMetrics fm = g.getFontMetrics();
            int spaceW = fm.charWidth(' ');
            int lineH  = fm.getHeight() + 8;
            int xOff   = 16, maxX = W - 16;

            // Layout all words into lines
            int[] lineOfWord = new int[words.length];
            int curLine = 0, curX = xOff;
            for (int i = 0; i < words.length; i++) {
                int ww = fm.stringWidth(words[i]);
                if (curX + ww > maxX && curX > xOff) { curLine++; curX = xOff; }
                lineOfWord[i] = curLine;
                curX += ww + spaceW;
            }

            // Find current word line for scrolling
            int currentWordLine = 0;
            for (int i = 0; i < words.length; i++) {
                int state = (wordStates != null && i < wordStates.length) ? wordStates[i] : -1;
                if (state == 0) { currentWordLine = lineOfWord[i]; break; }
            }

            int scrollLine = Math.max(0, currentWordLine - 1);
            int yStart = 14 + fm.getAscent() - scrollLine * lineH;

            curLine = 0; curX = xOff;
            for (int i = 0; i < words.length; i++) {
                String word = words[i];
                int ww = fm.stringWidth(word);
                if (curX + ww > maxX && curX > xOff) { curLine++; curX = xOff; }
                int drawY = yStart + curLine * lineH;
                if (drawY + lineH < 0)  { curX += ww + spaceW; continue; }
                if (drawY - fm.getAscent() > H) break;

                int state = (wordStates != null && i < wordStates.length) ? wordStates[i] : -1;

                if (state == 0) {
                    g.setColor(new Color(0x7c, 0x6f, 0xff, 40));
                    g.fillRect(curX - 2, drawY - fm.getAscent() - 2, ww + 4, fm.getAscent() + fm.getDescent() + 4);
                    g.setColor(ACCENT);
                    g.fillRect(curX - 2, drawY + fm.getDescent() + 1, ww + 4, 2);
                    for (int ci = 0; ci < word.length(); ci++) {
                        char ch = word.charAt(ci);
                        int cx = curX + fm.stringWidth(word.substring(0, ci));
                        if (ci < currentWordTyped.length()) {
                            g.setColor(currentWordTyped.charAt(ci) == ch ? GREEN : RED);
                        } else { g.setColor(TEXT); }
                        g.drawString(String.valueOf(ch), cx, drawY);
                    }
                } else if (state == 1) {
                    g.setColor(GREEN);
                    g.drawString(word, curX, drawY);
                } else if (state == 2) {
                    g.setColor(new Color(0xff, 0x4f, 0x6a, 40));
                    g.fillRect(curX - 1, drawY - fm.getAscent(), ww + 2, fm.getAscent() + fm.getDescent());
                    g.setColor(RED);
                    g.drawString(word, curX, drawY);
                } else {
                    g.setColor(MUTED);
                    g.drawString(word, curX, drawY);
                }
                curX += ww + spaceW;
            }
        }
    }

    class ProgressBar extends Canvas {
        ProgressBar() { setBackground(BORDER); }
        @Override public void paint(Graphics g) {
            int W = getWidth(), H = getHeight();
            g.setColor(BORDER); g.fillRect(0, 0, W, H);
            float pct = totalTime > 0 ? (float)(totalTime - timeLeft) / totalTime : 0;
            g.setColor(ACCENT); g.fillRect(0, 0, (int)(W * pct), H);
        }
    }
}