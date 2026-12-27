package ui;

import engine.BoggleGameEngine;
import java.awt.GridLayout;
import engine.GameStateSnapshot;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import model.Coordinate;
import model.Difficulty;
import model.GameMode;
import model.WordSubmission;

public final class BoggleFrame extends JFrame {
    private static final class ThemePalette {
        final Color bgApp;
        final Color bgCard;
        final Color borderSoft;
        final Color borderStrong;
        final Color textPrimary;
        final Color textMuted;
        final Color accentPrimary;
        final Color accentHover;
        final Color accentSoft;
        final Color tileNormal;
        final Color tileHover;
        final Color tileSelected;
        final Color tileSelectedBorder;
        final Color tileReplay;
        final Color tileReplayBorder;
        final Color badgeText;

        ThemePalette(
                Color bgApp,
                Color bgCard,
                Color borderSoft,
                Color borderStrong,
                Color textPrimary,
                Color textMuted,
                Color accentPrimary,
                Color accentHover,
                Color accentSoft,
                Color tileNormal,
                Color tileHover,
                Color tileSelected,
                Color tileSelectedBorder,
                Color tileReplay,
                Color tileReplayBorder,
                Color badgeText
        ) {
            this.bgApp = bgApp;
            this.bgCard = bgCard;
            this.borderSoft = borderSoft;
            this.borderStrong = borderStrong;
            this.textPrimary = textPrimary;
            this.textMuted = textMuted;
            this.accentPrimary = accentPrimary;
            this.accentHover = accentHover;
            this.accentSoft = accentSoft;
            this.tileNormal = tileNormal;
            this.tileHover = tileHover;
            this.tileSelected = tileSelected;
            this.tileSelectedBorder = tileSelectedBorder;
            this.tileReplay = tileReplay;
            this.tileReplayBorder = tileReplayBorder;
            this.badgeText = badgeText;
        }

        static ThemePalette light() {
            return new ThemePalette(
                    new Color(224, 229, 236),
                    new Color(252, 253, 255),
                    new Color(168, 179, 194),
                    new Color(115, 129, 148),
                    new Color(15, 23, 42),
                    new Color(71, 85, 105),
                    new Color(29, 78, 216),
                    new Color(30, 64, 175),
                    new Color(191, 219, 254),
                    new Color(238, 242, 247),
                    new Color(222, 230, 241),
                    new Color(167, 243, 208),
                    new Color(4, 120, 87),
                    new Color(253, 230, 138),
                    new Color(180, 83, 9),
                    Color.WHITE
            );
        }

        static ThemePalette dark() {
            return new ThemePalette(
                    new Color(15, 20, 28),
                    new Color(24, 32, 44),
                    new Color(55, 68, 88),
                    new Color(86, 103, 128),
                    new Color(241, 245, 249),
                    new Color(148, 163, 184),
                    new Color(59, 130, 246),
                    new Color(96, 165, 250),
                    new Color(30, 58, 95),
                    new Color(35, 46, 62),
                    new Color(51, 67, 89),
                    new Color(20, 83, 65),
                    new Color(52, 211, 153),
                    new Color(113, 63, 18),
                    new Color(251, 191, 36),
                    new Color(248, 250, 252)
            );
        }
    }

    private final BoggleGameEngine engine;
    private boolean darkMode = false;
    private boolean paused = false;
    private ThemePalette theme = ThemePalette.light();

    private final CubeTileButton[][] boardButtons = new CubeTileButton[4][4];

    private final JLabel titleLabel = new JLabel("Boggle");
    private final JLabel wordHintLabel = new JLabel("WORD");
    private final JLabel setupSectionLabel = new JLabel("SETUP");
    private final JLabel timerLabel = new JLabel("03:00");
    private final JLabel previewLabel = new JLabel("-");
    private final JLabel metaLabel = new JLabel("SOLO · MEDIUM");
    private final JLabel statusLabel = new JLabel("Ready.");

    private final FlatActionButton themeToggleBtn = new FlatActionButton("Dark Mode", false);
    private final FlatActionButton newGameBtn = new FlatActionButton("New Game", true);
    private final FlatActionButton pauseBtn = new FlatActionButton("Pause", false);
    private final FlatActionButton submitBtn = new FlatActionButton("Submit  ·  Enter", false);
    private final FlatActionButton clearBtn = new FlatActionButton("Clear · Esc", false);
    private final FlatActionButton switchBtn = new FlatActionButton("Next Player", false);
    private final FlatActionButton saveBtn = new FlatActionButton("Save", false);
    private final FlatActionButton loadBtn = new FlatActionButton("Load", false);
    private final FlatActionButton rulesBtn = new FlatActionButton("Help", false);
    private final FlatActionButton replayBtn = new FlatActionButton("Replay Selected Path", false);

    private final RoundedCardPanel headerCard = new RoundedCardPanel(16);
    private final RoundedCardPanel boardCard = new RoundedCardPanel(20);
    private final RoundedCardPanel controlsCard = new RoundedCardPanel(18);
    private final RoundedCardPanel infoCard = new RoundedCardPanel(18);
    private final RoundedCardPanel statusCard = new RoundedCardPanel(12);

    private final JPanel headerLeftPanel = new JPanel();
    private final JPanel headerCenterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    private final JPanel headerRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JPanel boardGridPanel = new JPanel(new GridLayout(4, 4, 12, 12));
    private final JPanel twoColPanel = new JPanel(new GridLayout(1, 2, 8, 0));
    private final JPanel ioRowPanel = new JPanel(new GridLayout(1, 3, 6, 0));

    private final JTextArea scoreArea = new JTextArea();
    private final JTextArea missedArea = new JTextArea();
    private final DefaultListModel<WordSubmission> submissionModel = new DefaultListModel<>();
    private final JList<WordSubmission> submissionList = new JList<>(submissionModel);

    private final JScrollPane replayScrollPane = new JScrollPane(submissionList);
    private final JScrollPane scoreScrollPane = new JScrollPane(scoreArea);
    private final JScrollPane missedScrollPane = new JScrollPane(missedArea);
    private final JTabbedPane infoTabs = new JTabbedPane();

    private final JComboBox<GameMode> modeCombo = new JComboBox<>(GameMode.values());
    private final JComboBox<Difficulty> difficultyCombo = new JComboBox<>(Difficulty.values());

    private final UserPrompter prompter;
    private GameStateSnapshot lastSnapshot;
    private Timer replayTimer;
    private List<Coordinate> replayHighlightedPath = List.of();

    public BoggleFrame(BoggleGameEngine engine) {
        this(engine, new SwingPrompter());
    }

    public BoggleFrame(BoggleGameEngine engine, UserPrompter prompter) {
        super("26 Boggle");
        this.engine = engine;
        this.prompter = prompter;
        this.difficultyCombo.setSelectedItem(engine.getDifficulty());

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new CloseHandler());
        setLayout(new BorderLayout(16, 16));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(16, 18, 14, 18));

        add(buildHeaderBar(), BorderLayout.NORTH);
        add(buildBoardCard(), BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);

        configureComboBoxes();
        configureTabbedPaneUI();
        wireActions();
        installKeyBindings();
        applyTheme();

        pack();
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
        render(engine.snapshot());
    }

    private JPanel buildHeaderBar() {
        headerCard.setLayout(new BorderLayout(12, 0));
        headerCard.setBorder(new EmptyBorder(12, 18, 12, 18));

        headerLeftPanel.setOpaque(false);
        headerLeftPanel.setLayout(new BoxLayout(headerLeftPanel, BoxLayout.Y_AXIS));
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        metaLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        headerLeftPanel.add(titleLabel);
        headerLeftPanel.add(metaLabel);

        headerCenterPanel.setOpaque(false);
        wordHintLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        previewLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        headerCenterPanel.add(wordHintLabel);
        headerCenterPanel.add(previewLabel);

        headerRightPanel.setOpaque(false);
        timerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        configureButtonSize(themeToggleBtn, 32, 12);
        themeToggleBtn.setPreferredSize(new Dimension(112, 32));
        themeToggleBtn.setMaximumSize(new Dimension(112, 32));
        headerRightPanel.add(timerLabel);
        headerRightPanel.add(themeToggleBtn);

        headerCard.add(headerLeftPanel, BorderLayout.WEST);
        headerCard.add(headerCenterPanel, BorderLayout.CENTER);
        headerCard.add(headerRightPanel, BorderLayout.EAST);
        return headerCard;
    }

    private JPanel buildBoardCard() {
        boardCard.setLayout(new BorderLayout());
        boardCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        boardGridPanel.setOpaque(false);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                final int row = r;
                final int col = c;
                CubeTileButton tile = new CubeTileButton();
                tile.addActionListener(new CubeClickHandler(new Coordinate(row, col)));
                boardButtons[r][c] = tile;
                boardGridPanel.add(tile);
            }
        }

        boardCard.add(boardGridPanel, BorderLayout.CENTER);
        return boardCard;
    }

    private JPanel buildSidePanel() {
        JPanel side = new JPanel(new BorderLayout(0, 12));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(320, 0));

        controlsCard.setLayout(new BoxLayout(controlsCard, BoxLayout.Y_AXIS));
        controlsCard.setBorder(new EmptyBorder(14, 14, 14, 14));

        setupSectionLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        setupSectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlsCard.add(setupSectionLabel);
        controlsCard.add(Box.createVerticalStrut(6));

        configureCombo(modeCombo, 34);
        configureCombo(difficultyCombo, 34);
        controlsCard.add(modeCombo);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(difficultyCombo);
        controlsCard.add(Box.createVerticalStrut(12));

        configureButtonSize(newGameBtn, 40, 13);
        configureButtonSize(pauseBtn, 34, 12);
        configureButtonSize(submitBtn, 34, 12);
        configureButtonSize(clearBtn, 34, 12);
        configureButtonSize(switchBtn, 34, 12);
        configureButtonSize(saveBtn, 32, 12);
        configureButtonSize(loadBtn, 32, 12);
        configureButtonSize(rulesBtn, 32, 12);
        configureButtonSize(replayBtn, 36, 12);

        twoColPanel.setOpaque(false);
        twoColPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        twoColPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        twoColPanel.add(clearBtn);
        twoColPanel.add(switchBtn);

        ioRowPanel.setOpaque(false);
        ioRowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        ioRowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ioRowPanel.add(saveBtn);
        ioRowPanel.add(loadBtn);
        ioRowPanel.add(rulesBtn);

        controlsCard.add(newGameBtn);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(pauseBtn);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(submitBtn);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(twoColPanel);
        controlsCard.add(Box.createVerticalStrut(8));
        controlsCard.add(ioRowPanel);

        infoCard.setLayout(new BorderLayout(0, 8));
        infoCard.setBorder(new EmptyBorder(12, 12, 12, 12));

        infoTabs.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

        scoreArea.setEditable(false);
        scoreArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        scoreArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        missedArea.setEditable(false);
        missedArea.setLineWrap(true);
        missedArea.setWrapStyleWord(true);
        missedArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        missedArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        submissionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        submissionList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel row = new JLabel(value.getWord().toUpperCase() + "  ·  " + value.getPlayerName());
            row.setOpaque(true);
            row.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            row.setBorder(new EmptyBorder(7, 10, 7, 10));
            row.setBackground(isSelected ? theme.accentSoft : theme.tileNormal);
            row.setForeground(isSelected ? theme.accentPrimary : theme.textPrimary);
            return row;
        });

        infoTabs.addTab("Replay", replayScrollPane);
        infoTabs.addTab("Scores", scoreScrollPane);
        infoTabs.addTab("Missed", missedScrollPane);

        infoCard.add(infoTabs, BorderLayout.CENTER);
        infoCard.add(replayBtn, BorderLayout.SOUTH);

        side.add(controlsCard, BorderLayout.NORTH);
        side.add(infoCard, BorderLayout.CENTER);
        return side;
    }

    private JPanel buildStatusBar() {
        statusCard.setLayout(new BorderLayout());
        statusCard.setBorder(new EmptyBorder(8, 14, 8, 14));

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        statusCard.add(statusLabel, BorderLayout.CENTER);
        return statusCard;
    }

    private void configureComboBoxes() {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setOpaque(true);
                setBackground(isSelected ? theme.accentSoft : theme.tileNormal);
                setForeground(isSelected ? theme.accentPrimary : theme.textPrimary);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        };
        for (JComboBox<?> combo : List.of(modeCombo, difficultyCombo)) {
            combo.setRenderer(renderer);
            combo.setUI(new ThemedComboBoxUI());
        }
    }

    private void configureTabbedPaneUI() {
        infoTabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                contentBorderInsets = new Insets(0, 0, 0, 0);
                tabAreaInsets = new Insets(0, 0, 6, 0);
            }

            @Override
            protected void paintTabBackground(
                    Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected
            ) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? theme.accentSoft : theme.tileNormal);
                g2.fill(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, 10, 10));
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(
                    Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected
            ) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? theme.accentPrimary : theme.borderSoft);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, 10, 10));
                g2.dispose();
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // Scroll pane borders already frame the tab content cleanly.
            }
        });
    }

    private void wireActions() {
        themeToggleBtn.addActionListener(e -> {
            darkMode = !darkMode;
            theme = darkMode ? ThemePalette.dark() : ThemePalette.light();
            applyTheme();
        });

        // Mode and difficulty take effect only when New Game is pressed.
        newGameBtn.addActionListener(e -> handleNewGame());

        pauseBtn.addActionListener(e -> togglePause());

        submitBtn.addActionListener(e -> {
            if (!paused) {
                engine.submitCurrentWord();
            }
        });
        clearBtn.addActionListener(e -> {
            if (paused) {
                return;
            }
            stopReplay();
            engine.clearSelection();
        });
        switchBtn.addActionListener(e -> {
            if (!paused) {
                engine.switchPlayer();
            }
        });

        saveBtn.addActionListener(e -> {
            stopReplay();
            handleSave();
        });
        loadBtn.addActionListener(e -> {
            stopReplay();
            handleLoad();
        });
        rulesBtn.addActionListener(e -> showRulesDialog());
        replayBtn.addActionListener(e -> {
            if (!paused) {
                replaySelectedSubmission();
            }
        });
    }

    private void togglePause() {
        if (lastSnapshot == null || (!lastSnapshot.roundActive() && !engine.isPaused())) {
            statusLabel.setText("No active round to pause.");
            return;
        }
        if (!engine.isPaused()) {
            stopReplay();
            engine.pauseRound();
        } else {
            engine.resumeRound();
        }
    }

    private void syncPauseButton() {
        boolean activeRound = lastSnapshot != null && lastSnapshot.roundActive();
        pauseBtn.setText(paused ? "Resume" : "Pause");
        pauseBtn.setEnabled(activeRound || paused);
        submitBtn.setEnabled(!paused && activeRound);
        clearBtn.setEnabled(!paused && activeRound);
        switchBtn.setEnabled(!paused && activeRound);
        replayBtn.setEnabled(!paused);
    }

    private void applyTheme() {
        getContentPane().setBackground(theme.bgApp);

        headerCard.setColors(theme.bgCard, theme.borderStrong);
        boardCard.setColors(theme.bgCard, theme.borderStrong);
        controlsCard.setColors(theme.bgCard, theme.borderStrong);
        infoCard.setColors(theme.bgCard, theme.borderStrong);
        statusCard.setColors(theme.bgCard, theme.borderStrong);

        titleLabel.setForeground(theme.textPrimary);
        metaLabel.setForeground(theme.textMuted);
        wordHintLabel.setForeground(theme.textMuted);
        previewLabel.setForeground(theme.textPrimary);
        timerLabel.setForeground(theme.accentPrimary);
        setupSectionLabel.setForeground(theme.textMuted);
        statusLabel.setForeground(theme.textPrimary);

        themeToggleBtn.setText(darkMode ? "Light Mode" : "Dark Mode");
        themeToggleBtn.applyColors(theme.tileNormal, theme.tileHover, theme.borderStrong, theme.textPrimary, theme.textMuted);

        newGameBtn.applyColors(theme.accentPrimary, theme.accentHover, theme.accentPrimary, theme.badgeText, theme.badgeText);

        for (FlatActionButton btn : List.of(pauseBtn, submitBtn, clearBtn, switchBtn, replayBtn)) {
            btn.applyColors(theme.tileNormal, theme.tileHover, theme.borderSoft, theme.textPrimary, theme.textMuted);
        }

        for (FlatActionButton btn : List.of(saveBtn, loadBtn, rulesBtn)) {
            btn.applyColors(theme.bgApp, theme.tileHover, theme.borderSoft, theme.textPrimary, theme.textMuted);
        }

        for (JComboBox<?> combo : List.of(modeCombo, difficultyCombo)) {
            combo.setOpaque(true);
            combo.setBackground(theme.tileNormal);
            combo.setForeground(theme.textPrimary);
            combo.setBorder(BorderFactory.createLineBorder(theme.borderSoft, 1));
            combo.repaint();
        }

        infoTabs.setBackground(theme.bgCard);
        infoTabs.setForeground(theme.textPrimary);
        for (int i = 0; i < infoTabs.getTabCount(); i++) {
            infoTabs.setBackgroundAt(i, i == infoTabs.getSelectedIndex() ? theme.accentSoft : theme.tileNormal);
            infoTabs.setForegroundAt(i, i == infoTabs.getSelectedIndex() ? theme.accentPrimary : theme.textPrimary);
        }

        for (JTextArea area : List.of(scoreArea, missedArea)) {
            area.setBackground(theme.tileNormal);
            area.setForeground(theme.textPrimary);
            area.setCaretColor(theme.textPrimary);
        }

        submissionList.setBackground(theme.tileNormal);
        submissionList.setForeground(theme.textPrimary);

        for (JScrollPane pane : List.of(replayScrollPane, scoreScrollPane, missedScrollPane)) {
            pane.getViewport().setBackground(theme.tileNormal);
            pane.setBorder(BorderFactory.createLineBorder(theme.borderSoft, 1));
        }

        paintBoard();
        infoTabs.revalidate();
        repaint();
    }

    private void installKeyBindings() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "submitWord");
        am.put("submitWord", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!paused) {
                    engine.submitCurrentWord();
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "undoCube");
        am.put("undoCube", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (paused) {
                    return;
                }
                stopReplay();
                engine.undoLastCoordinate();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSelection");
        am.put("clearSelection", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (paused) {
                    return;
                }
                stopReplay();
                engine.clearSelection();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "togglePause");
        am.put("togglePause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePause();
            }
        });
    }

    private void replaySelectedSubmission() {
        WordSubmission selected = submissionList.getSelectedValue();
        if (selected == null) {
            statusLabel.setText("Select a word from the Replay tab first.");
            return;
        }
        stopReplay();

        List<Coordinate> fullPath = selected.getPath();
        final int[] step = {0};
        replayTimer = new Timer(280, e -> {
            if (step[0] >= fullPath.size()) {
                stopReplay();
                statusLabel.setText("Replay finished: " + selected.getWord().toUpperCase());
                return;
            }
            step[0]++;
            replayHighlightedPath = fullPath.subList(0, step[0]);
            paintBoard();
            statusLabel.setText("Replaying " + selected.getWord().toUpperCase() + " (" + step[0] + "/" + fullPath.size() + ")");
        });
        replayTimer.setInitialDelay(0);
        replayTimer.start();
    }

    private void stopReplay() {
        if (replayTimer != null && replayTimer.isRunning()) {
            replayTimer.stop();
        }
        replayHighlightedPath = List.of();
        if (lastSnapshot != null) {
            paintBoard();
        }
    }

    private void handleNewGame() {
        stopReplay();
        if (!confirmDiscard()) {
            return;
        }
        submissionModel.clear();
        engine.startNewRound((GameMode) modeCombo.getSelectedItem(),
                (Difficulty) difficultyCombo.getSelectedItem());
    }

    /** Pauses a running round while a dialog is open. */
    private boolean pauseForDialog() {
        boolean pauseNow = engine.isRoundActive() && !engine.isPaused();
        if (pauseNow) {
            engine.pauseRound();
        }
        return pauseNow;
    }

    private void resumeAfterDialog(boolean pausedByDialog) {
        if (pausedByDialog) {
            engine.resumeRound();
        }
    }

    /** Returns true if it is safe to replace or close the current game. */
    private boolean confirmDiscard() {
        if (!engine.hasUnsavedChanges()) {
            return true;
        }
        boolean pausedByDialog = pauseForDialog();
        UserPrompter.UnsavedChoice choice = prompter.askUnsavedChanges(this);
        boolean proceed = choice == UserPrompter.UnsavedChoice.DISCARD
                || (choice == UserPrompter.UnsavedChoice.SAVE && saveToChosenFile());
        resumeAfterDialog(pausedByDialog);
        return proceed;
    }

    private void handleSave() {
        boolean pausedByDialog = pauseForDialog();
        saveToChosenFile();
        resumeAfterDialog(pausedByDialog);
    }

    private boolean saveToChosenFile() {
        Path file = prompter.chooseSaveFile(this);
        if (file == null || (Files.exists(file) && !prompter.confirmOverwrite(this, file))) {
            return false;
        }
        try {
            engine.saveGame(file);
            return true;
        } catch (IOException ex) {
            prompter.showError(this, "Save failed: " + ex.getMessage());
            return false;
        }
    }

    private void handleLoad() {
        if (!confirmDiscard()) {
            return;
        }
        boolean pausedByDialog = pauseForDialog();
        Path file = prompter.chooseLoadFile(this);
        if (file != null) {
            try {
                engine.loadGame(file);
                modeCombo.setSelectedItem(engine.getMode());
                difficultyCombo.setSelectedItem(engine.getDifficulty());
                return;
            } catch (IOException ex) {
                prompter.showError(this, "Load failed: " + ex.getMessage());
            }
        }
        resumeAfterDialog(pausedByDialog);
    }

    private void handleClose() {
        if (confirmDiscard()) {
            stopReplay();
            engine.shutdown();
            dispose();
        }
    }

    private void refreshSubmissions(List<WordSubmission> submissions) {
        boolean same = submissionModel.size() == submissions.size();
        for (int i = 0; same && i < submissions.size(); i++) {
            same = submissionModel.get(i) == submissions.get(i);
        }
        // Rebuild only on change, so a timer tick does not clear the selected word.
        if (!same) {
            submissionModel.clear();
            submissions.forEach(submissionModel::addElement);
        }
    }

    private void showRulesDialog() {
        String rules = "- Connect adjacent cubes (horizontal, vertical, diagonal).\n"
                + "- Each cube can be used once per word; 'Qu' counts as one cube.\n"
                + "- Competitive mode cancels duplicate words across players.\n"
                + "- Points by length: 3-4 = 1, 5 = 2, 6 = 3, 7 = 5, 8+ = 11.\n"
                + "- Easy: 300 s, 3+ letters. Medium: 180 s, 3+. Hard: 90 s, 4+.\n"
                + "- Shortcuts: Enter = submit, Backspace = undo, Esc = clear, P = pause/resume.";
        JOptionPane.showMessageDialog(this, rules, "Rules and help", JOptionPane.INFORMATION_MESSAGE);
    }

    public void render(GameStateSnapshot state) {
        this.lastSnapshot = state;
        this.paused = state.roundActive() && engine.isPaused();

        int mins = state.remainingSeconds() / 60;
        int secs = state.remainingSeconds() % 60;
        timerLabel.setText(String.format("%02d:%02d", mins, secs));

        String word = paused ? "PAUSED" : (state.currentWordPreview().isEmpty() ? "-" : state.currentWordPreview());
        previewLabel.setText(word);
        metaLabel.setText(state.mode().name().replace('_', ' ') + " · " + state.difficulty().name() + " · " + state.activePlayer());
        statusLabel.setText(paused ? "Game paused. Press P or Resume to continue." : state.lastMessage());

        syncPauseButton();
        paintBoard();

        refreshSubmissions(state.submissions());

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : state.scoresByPlayer().entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append(" pts\n");
        }
        sb.append("\n");
        List<String> players = new ArrayList<>(state.foundWordsByPlayer().keySet());
        for (String player : players) {
            Set<String> words = state.foundWordsByPlayer().get(player);
            sb.append(player).append(": ").append(words.isEmpty() ? "-" : String.join(", ", words)).append("\n");
        }
        scoreArea.setText(sb.toString());

        if (state.roundActive()) {
            missedArea.setText("Available after the round ends.");
        } else if (state.missedWords().isEmpty()) {
            missedArea.setText("No missed words recorded.");
        } else {
            int limit = Math.min(40, state.missedWords().size());
            String text = String.join(", ", state.missedWords().subList(0, limit));
            if (state.missedWords().size() > limit) {
                text += " (+" + (state.missedWords().size() - limit) + " more)";
            }
            missedArea.setText(text);
        }
    }

    private void paintBoard() {
        if (lastSnapshot == null) {
            return;
        }
        boolean replaying = !paused && !replayHighlightedPath.isEmpty();
        List<Coordinate> activePath = replaying ? replayHighlightedPath : lastSnapshot.selectedPath();

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                Coordinate coord = new Coordinate(r, c);
                CubeTileButton tile = boardButtons[r][c];
                tile.setText(paused ? "?" : lastSnapshot.board().getCubeAt(coord).getDisplayLabel());

                int step = paused ? -1 : activePath.indexOf(coord);
                if (step >= 0) {
                    tile.setStepNumber(step + 1);
                    tile.applyPalette(
                            replaying ? theme.tileReplay : theme.tileSelected,
                            replaying ? theme.tileReplayBorder : theme.tileSelectedBorder,
                            theme.tileHover,
                            theme.borderStrong,
                            theme.textPrimary,
                            theme.textMuted,
                            theme.accentPrimary,
                            theme.badgeText
                    );
                } else {
                    tile.setStepNumber(null);
                    tile.applyPalette(
                            theme.tileNormal,
                            theme.borderSoft,
                            theme.tileHover,
                            theme.borderStrong,
                            theme.textPrimary,
                            theme.textMuted,
                            theme.accentPrimary,
                            theme.badgeText
                    );
                }
                tile.setEnabled(!paused && (replaying || lastSnapshot.roundActive()));
            }
        }
    }

    private static void configureCombo(JComboBox<?> combo, int height) {
        combo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        combo.setPreferredSize(new Dimension(260, height));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static void configureButtonSize(FlatActionButton btn, int height, int fontSize) {
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        btn.setPreferredSize(new Dimension(120, height));
        btn.setMinimumSize(new Dimension(80, height));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private final class ThemedComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton("▾") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(theme.tileNormal);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(theme.textMuted);
                    g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                    FontMetrics fm = g2.getFontMetrics();
                    String s = getText();
                    g2.drawString(s, (getWidth() - fm.stringWidth(s)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            };
            arrow.setBorder(BorderFactory.createEmptyBorder());
            arrow.setFocusPainted(false);
            arrow.setContentAreaFilled(false);
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(theme.tileNormal);
            g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g2.dispose();
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object item = comboBox.getSelectedItem();
            String text = item == null ? "" : item.toString();

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(theme.textPrimary);
            g2.setFont(comboBox.getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = bounds.x + 10;
            int ty = bounds.y + (bounds.height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }

    private static final class FlatActionButton extends JButton {
        private final boolean primary;
        private Color fill = new Color(238, 242, 247);
        private Color hoverFill = new Color(222, 230, 241);
        private Color borderColor = new Color(168, 179, 194);
        private Color textColor = new Color(15, 23, 42);
        private Color disabledTextColor = new Color(100, 116, 139);
        private boolean hovered = false;

        FlatActionButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void applyColors(Color fill, Color hoverFill, Color borderColor, Color textColor, Color disabledTextColor) {
            this.fill = fill;
            this.hoverFill = hoverFill;
            this.borderColor = borderColor;
            this.textColor = textColor;
            this.disabledTextColor = disabledTextColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color activeFill = (hovered && isEnabled()) ? hoverFill : fill;
            RoundRectangle2D rect = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10);
            g2.setColor(activeFill);
            g2.fill(rect);

            g2.setColor(primary ? activeFill : borderColor);
            g2.setStroke(new BasicStroke(primary ? 1.5f : 1.1f));
            g2.draw(rect);

            g2.setFont(getFont());
            g2.setColor(isEnabled() ? textColor : disabledTextColor);
            FontMetrics fm = g2.getFontMetrics();
            String label = getText() == null ? "" : getText();
            int tx = (getWidth() - fm.stringWidth(label)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, tx, ty);

            g2.dispose();
        }
    }

    private static final class RoundedCardPanel extends JPanel {
        private final int radius;
        private Color fill = Color.WHITE;
        private Color borderColor = Color.GRAY;

        RoundedCardPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        void setColors(Color fill, Color borderColor) {
            this.fill = fill;
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, radius, radius);
            g2.setColor(fill);
            g2.fill(shape);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class CubeTileButton extends JButton {
        private Color surfaceColor = new Color(238, 242, 247);
        private Color borderColor = new Color(168, 179, 194);
        private Color hoverColor = new Color(222, 230, 241);
        private Color hoverBorderColor = new Color(115, 129, 148);
        private Color textColor = new Color(15, 23, 42);
        private Color disabledTextColor = new Color(71, 85, 105);
        private Color badgeColor = new Color(29, 78, 216);
        private Color badgeTextColor = Color.WHITE;
        private boolean hovered = false;
        private Integer stepNumber = null;

        CubeTileButton() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(96, 96));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void applyPalette(
                Color surfaceColor,
                Color borderColor,
                Color hoverColor,
                Color hoverBorderColor,
                Color textColor,
                Color disabledTextColor,
                Color badgeColor,
                Color badgeTextColor
        ) {
            this.surfaceColor = surfaceColor;
            this.borderColor = borderColor;
            this.hoverColor = hoverColor;
            this.hoverBorderColor = hoverBorderColor;
            this.textColor = textColor;
            this.disabledTextColor = disabledTextColor;
            this.badgeColor = badgeColor;
            this.badgeTextColor = badgeTextColor;
            repaint();
        }

        void setStepNumber(Integer stepNumber) {
            this.stepNumber = stepNumber;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean canHover = hovered && isEnabled() && stepNumber == null;
            Color fill = canHover ? hoverColor : surfaceColor;
            RoundRectangle2D card = new RoundRectangle2D.Float(1.5f, 1.5f, getWidth() - 3f, getHeight() - 3f, 18, 18);
            g2.setColor(fill);
            g2.fill(card);

            g2.setColor(canHover ? hoverBorderColor : borderColor);
            g2.setStroke(new BasicStroke(stepNumber != null ? 2.6f : 1.8f));
            g2.draw(card);

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            g2.setColor(isEnabled() ? textColor : disabledTextColor);
            FontMetrics fm = g2.getFontMetrics();
            String label = getText() == null ? "" : getText();
            int tx = (getWidth() - fm.stringWidth(label)) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, tx, ty);

            if (stepNumber != null) {
                int badgeSize = 22;
                int bx = getWidth() - badgeSize - 8;
                int by = 8;
                g2.setColor(badgeColor);
                g2.fillOval(bx, by, badgeSize, badgeSize);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
                g2.setColor(badgeTextColor);
                String s = String.valueOf(stepNumber);
                FontMetrics sfm = g2.getFontMetrics();
                g2.drawString(s, bx + (badgeSize - sfm.stringWidth(s)) / 2, by + (badgeSize - sfm.getHeight()) / 2 + sfm.getAscent());
            }

            g2.dispose();
        }
    }

    private final class CubeClickHandler implements ActionListener {
        private final Coordinate coordinate;

        private CubeClickHandler(Coordinate coordinate) {
            this.coordinate = coordinate;
        }

        @Override
        public void actionPerformed(ActionEvent event) {
            if (!paused) {
                stopReplay();
                engine.toggleCoordinate(coordinate);
            }
        }
    }

    private final class CloseHandler extends WindowAdapter {
        @Override
        public void windowClosing(WindowEvent event) {
            handleClose();
        }
    }
}
