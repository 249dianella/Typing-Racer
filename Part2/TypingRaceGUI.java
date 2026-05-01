import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Main graphical user interface for Part II of the Typing Race Simulator.
 *
 * This class builds the Swing window and provides the startRaceGUI() method
 * required to launch the graphical version of the project.
 *
 * @author Dianella Esguerra
 * @version 1.0
 */
public class TypingRaceGUI
{
    private JFrame frame;

    private JComboBox<String> passageChoice;
    private JTextArea customPassageArea;
    private JSpinner seatSpinner;
    private JCheckBox autocorrectBox;
    private JCheckBox caffeineBox;
    private JCheckBox nightShiftBox;

    private JTextField[] nameFields;
    private JTextField[] symbolFields;
    private JComboBox<String>[] styleBoxes;
    private JComboBox<String>[] keyboardBoxes;
    private JComboBox<String>[] accessoryBoxes;
    private JComboBox<String>[] colourBoxes;

    private JLabel passagePreviewLabel;
    private JPanel typistEditorPanel;

    private JPanel raceRowsPanel;
    private JLabel raceInfoLabel;
    private JProgressBar[] progressBars;
    private JLabel[] passageLabels;
    private JLabel[] statusLabels;

    private JButton startButton;
    private JButton resetButton;

    private javax.swing.Timer raceTimer;
    private ArrayList<GUITypist> typists;
    private ArrayList<GUITypist> finishOrder;

    private CumulativeStats cumulativeStats;
    private JTextArea resultsTextArea;
    private JTextArea leaderboardTextArea;

    private String currentPassage;
    private int turnNumber;
    private long raceStartTime;
    private Random random;

    private static final int MAX_TYPISTS = 6;
    private static final int TIMER_DELAY = 130;
    private static final int NORMAL_SLIDE_BACK = 2;

    private static final Color BACKGROUND = new Color(45, 30, 42);
    private static final Color PANEL = new Color(65, 42, 61);
    private static final Color PANEL_LIGHT = new Color(88, 54, 82);
    private static final Color HOT_PINK = new Color(255, 105, 180);
    private static final Color SOFT_PINK = new Color(255, 192, 203);
    private static final Color DEEP_PINK = new Color(199, 21, 133);
    private static final Color ROSE = new Color(255, 153, 204);
    private static final Color BLUSH = new Color(255, 218, 233);
    private static final Color LILAC_PINK = new Color(224, 170, 255);
    private static final Color TEXT = new Color(255, 238, 247);

    /**
     * Starts the GUI version of the typing race.
     */
    public void startRaceGUI()
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            public void run()
            {
                buildFrame();
            }
        });
    }

    /**
     * Main method for running the GUI directly.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args)
    {
        TypingRaceGUI gui = new TypingRaceGUI();
        gui.startRaceGUI();
    }

    /**
     * Builds the main application window.
     */
    private void buildFrame()
    {
        random = new Random();
        typists = new ArrayList<>();
        finishOrder = new ArrayList<>();
        cumulativeStats = new CumulativeStats();

        frame = new JFrame("Typing Race Simulator - GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1120, 720);
        frame.setMinimumSize(new Dimension(980, 620));
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);

        frame.add(buildTitlePanel(), BorderLayout.NORTH);
        frame.add(buildSetupPanel(), BorderLayout.WEST);
        frame.add(buildRacePanel(), BorderLayout.CENTER);
        frame.add(buildStatsPanel(), BorderLayout.EAST);

        updateEnabledTypistRows();
        updatePassagePreview();
        resetRaceDisplay();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Builds the title area at the top of the GUI.
     *
     * @return the title panel
     */
    private JPanel buildTitlePanel()
    {
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(BACKGROUND);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JLabel title = new JLabel("TYPING RACE SIMULATOR");
        title.setForeground(HOT_PINK);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Pink Swing GUI dashboard for Part II");
        subtitle.setForeground(SOFT_PINK);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        titlePanel.add(title);
        titlePanel.add(subtitle);

        return titlePanel;
    }

    /**
     * Builds the left setup panel containing race and typist configuration.
     *
     * @return setup panel
     */
    private JPanel buildSetupPanel()
    {
        JPanel setupPanel = new JPanel();
        setupPanel.setPreferredSize(new Dimension(390, 650));
        setupPanel.setBackground(PANEL);
        setupPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HOT_PINK, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        setupPanel.setLayout(new BoxLayout(setupPanel, BoxLayout.Y_AXIS));

        setupPanel.add(sectionLabel("Race setup"));

        passageChoice = new JComboBox<>(new String[]{"Short", "Medium", "Long", "Custom"});
        passageChoice.setSelectedItem("Medium");
        passageChoice.addActionListener(e -> updatePassagePreview());

        customPassageArea = new JTextArea("Type your own passage here.", 4, 24);
        styleTextArea(customPassageArea);
        customPassageArea.setLineWrap(true);
        customPassageArea.setWrapStyleWord(true);

        customPassageArea.getDocument().addDocumentListener(new DocumentListener()
        {
            public void insertUpdate(DocumentEvent e)
            {
                useCustomPassage();
            }

            public void removeUpdate(DocumentEvent e)
            {
                useCustomPassage();
            }

            public void changedUpdate(DocumentEvent e)
            {
                useCustomPassage();
            }
        });

        seatSpinner = new JSpinner(new SpinnerNumberModel(3, 2, 6, 1));
        seatSpinner.addChangeListener(e -> updateEnabledTypistRows());

        autocorrectBox = new JCheckBox("Autocorrect: slide back less after mistypes");
        caffeineBox = new JCheckBox("Caffeine Mode: faster first 10 turns, higher burnout risk later");
        nightShiftBox = new JCheckBox("Night Shift: everyone loses some accuracy");
        styleCheckBox(autocorrectBox);
        styleCheckBox(caffeineBox);
        styleCheckBox(nightShiftBox);

        passagePreviewLabel = new JLabel("Selected passage length: ");
        passagePreviewLabel.setForeground(TEXT);
        passagePreviewLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        setupPanel.add(labelledComponent("Passage type", passageChoice));
        setupPanel.add(labelledComponent("Custom passage", new JScrollPane(customPassageArea)));
        setupPanel.add(labelledComponent("Seat count", seatSpinner));
        setupPanel.add(autocorrectBox);
        setupPanel.add(caffeineBox);
        setupPanel.add(nightShiftBox);
        setupPanel.add(Box.createVerticalStrut(6));
        setupPanel.add(passagePreviewLabel);
        setupPanel.add(Box.createVerticalStrut(12));

        setupPanel.add(sectionLabel("Customise typists"));

        JLabel customisationGuide = new JLabel(
                "<html>Each row: <b>Name</b> | <b>Symbol</b> | <b>Typing style</b><br>" +
                        "<b>Keyboard</b> | <b>Accessory</b> | <b>Colour</b></html>");
        customisationGuide.setForeground(TEXT);
        customisationGuide.setFont(new Font("SansSerif", Font.PLAIN, 11));
        customisationGuide.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        setupPanel.add(customisationGuide);
        setupPanel.add(buildTypistEditorPanel());

        JButton previewButton = pinkButton("Preview setup");
        previewButton.addActionListener(e -> showSetupSummary());

        startButton = pinkButton("Start race");
        startButton.addActionListener(e -> startRace());

        resetButton = pinkButton("Reset");
        resetButton.addActionListener(e -> resetRaceDisplay());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        buttonPanel.setBackground(PANEL);
        buttonPanel.add(previewButton);
        buttonPanel.add(startButton);
        buttonPanel.add(resetButton);

        setupPanel.add(Box.createVerticalStrut(10));
        setupPanel.add(buttonPanel);

        return setupPanel;
    }

    /**
     * Builds the typist customisation controls.
     *
     * @return typist editor panel
     */
    private JPanel buildTypistEditorPanel()
    {
        typistEditorPanel = new JPanel();
        typistEditorPanel.setBackground(PANEL);
        typistEditorPanel.setLayout(new GridLayout(MAX_TYPISTS, 1, 0, 8));

        nameFields = new JTextField[MAX_TYPISTS];
        symbolFields = new JTextField[MAX_TYPISTS];
        styleBoxes = new JComboBox[MAX_TYPISTS];
        keyboardBoxes = new JComboBox[MAX_TYPISTS];
        accessoryBoxes = new JComboBox[MAX_TYPISTS];
        colourBoxes = new JComboBox[MAX_TYPISTS];

        String[] defaultNames = {
                "TURBOFINGERS", "QWERTY_QUEEN", "HUNT_N_PECK",
                "PINK_PANTHER", "KEYBOARD_KAT", "SPACEBAR_STAR"
        };

        String[] defaultSymbols = {"A", "B", "C", "D", "E", "F"};

        for (int i = 0; i < MAX_TYPISTS; i++)
        {
            JPanel row = new JPanel(new GridLayout(2, 3, 4, 4));
            row.setBackground(PANEL_LIGHT);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(SOFT_PINK, 1),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)));

            nameFields[i] = new JTextField(defaultNames[i]);
            symbolFields[i] = new JTextField(defaultSymbols[i]);
            styleBoxes[i] = new JComboBox<>(new String[]{
                    "Touch Typist", "Hunt & Peck", "Phone Thumbs", "Voice-to-Text"
            });
            keyboardBoxes[i] = new JComboBox<>(new String[]{
                    "Mechanical", "Membrane", "Touchscreen", "Stenography"
            });
            accessoryBoxes[i] = new JComboBox<>(new String[]{
                    "None", "Wrist Support", "Energy Drink", "Noise-Cancelling"
            });
            colourBoxes[i] = new JComboBox<>(new String[]{
                    "Hot Pink", "Soft Pink", "Deep Pink", "Rose", "Blush", "Lilac Pink"
            });

            colourBoxes[i].setSelectedIndex(i % 6);

            styleTextField(nameFields[i]);
            styleTextField(symbolFields[i]);

            nameFields[i].setToolTipText("Typist name");
            symbolFields[i].setToolTipText("Single character used as the typist cursor");
            styleBoxes[i].setToolTipText("Typing style: changes accuracy, speed and burnout risk");
            keyboardBoxes[i].setToolTipText("Keyboard type: changes speed and mistype behaviour");
            accessoryBoxes[i].setToolTipText("Accessory: gives a performance modifier");
            colourBoxes[i].setToolTipText("Colour used for this typist's progress");

            row.add(nameFields[i]);
            row.add(symbolFields[i]);
            row.add(styleBoxes[i]);
            row.add(keyboardBoxes[i]);
            row.add(accessoryBoxes[i]);
            row.add(colourBoxes[i]);

            typistEditorPanel.add(row);
        }

        return typistEditorPanel;
    }

    /**
     * Builds the central race display panel.
     *
     * @return race display panel
     */
    private JPanel buildRacePanel()
    {
        JPanel racePanel = new JPanel(new BorderLayout(8, 8));
        racePanel.setBackground(PANEL);
        racePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROSE, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        raceInfoLabel = new JLabel("Race display");
        raceInfoLabel.setForeground(TEXT);
        raceInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        raceRowsPanel = new JPanel(new GridLayout(MAX_TYPISTS, 1, 0, 8));
        raceRowsPanel.setBackground(PANEL);

        progressBars = new JProgressBar[MAX_TYPISTS];
        passageLabels = new JLabel[MAX_TYPISTS];
        statusLabels = new JLabel[MAX_TYPISTS];

        for (int i = 0; i < MAX_TYPISTS; i++)
        {
            raceRowsPanel.add(buildRaceRow(i));
        }

        racePanel.add(raceInfoLabel, BorderLayout.NORTH);
        racePanel.add(raceRowsPanel, BorderLayout.CENTER);

        return racePanel;
    }

    /**
     * Builds one visual race row.
     *
     * @param index the row index
     * @return race row panel
     */
    private JPanel buildRaceRow(int index)
    {
        JPanel row = new JPanel(new BorderLayout(5, 5));
        row.setBackground(PANEL_LIGHT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_PINK, 1),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));

        statusLabels[index] = new JLabel("Typist " + (index + 1));
        statusLabels[index].setForeground(TEXT);
        statusLabels[index].setFont(new Font("SansSerif", Font.BOLD, 12));

        progressBars[index] = new JProgressBar(0, 100);
        progressBars[index].setStringPainted(true);
        progressBars[index].setForeground(HOT_PINK);
        progressBars[index].setBackground(BACKGROUND);

        passageLabels[index] = new JLabel(" ");
        passageLabels[index].setOpaque(true);
        passageLabels[index].setBackground(new Color(35, 25, 34));
        passageLabels[index].setForeground(TEXT);
        passageLabels[index].setFont(new Font("Monospaced", Font.PLAIN, 12));
        passageLabels[index].setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        row.add(statusLabels[index], BorderLayout.NORTH);
        row.add(progressBars[index], BorderLayout.CENTER);
        row.add(passageLabels[index], BorderLayout.SOUTH);

        return row;
    }

    /**
     * Starts a GUI race using the current setup choices.
     */
    private void startRace()
    {
        if (raceTimer != null && raceTimer.isRunning())
        {
            raceTimer.stop();
        }

        currentPassage = getSelectedPassage();

        if (currentPassage.trim().length() == 0)
        {
            JOptionPane.showMessageDialog(frame, "Please enter a passage before starting the race.");
            return;
        }

        typists = createTypistsFromInput();
        finishOrder = new ArrayList<>();
        turnNumber = 0;
        raceStartTime = System.currentTimeMillis();

        raceInfoLabel.setText("Running | Length: " + currentPassage.length() +
                " chars | Typists: " + typists.size());

        startButton.setEnabled(false);
        updateRaceDisplay();

        raceTimer = new javax.swing.Timer(TIMER_DELAY, e -> runRaceTurn());
        raceTimer.start();
    }

    /**
     * Creates GUI typists from the current user input.
     *
     * @return list of typists
     */
    private ArrayList<GUITypist> createTypistsFromInput()
    {
        ArrayList<GUITypist> racers = new ArrayList<>();
        int seatCount = (Integer) seatSpinner.getValue();

        for (int i = 0; i < seatCount; i++)
        {
            String name = nameFields[i].getText().trim();

            if (name.length() == 0)
            {
                name = "Typist " + (i + 1);
            }

            String symbolText = symbolFields[i].getText().trim();
            char symbol;

            if (symbolText.length() == 0)
            {
                symbol = (char) ('A' + i);
            }
            else
            {
                symbol = symbolText.charAt(0);
            }

            String style = (String) styleBoxes[i].getSelectedItem();
            String keyboard = (String) keyboardBoxes[i].getSelectedItem();
            String accessory = (String) accessoryBoxes[i].getSelectedItem();
            String colourName = (String) colourBoxes[i].getSelectedItem();

            GUITypist typist = new GUITypist(name, symbol, style, keyboard, accessory, getColour(colourName));
            racers.add(typist);
        }

        return racers;
    }

    /**
     * Runs one turn of the GUI race.
     */
    private void runRaceTurn()
    {
        turnNumber = turnNumber + 1;

        for (GUITypist typist : typists)
        {
            if (!typist.isFinished())
            {
                advanceGUITypist(typist);

                if (typist.getProgress() >= currentPassage.length())
                {
                    typist.setProgress(currentPassage.length());
                    typist.setFinished(true);
                    typist.setFinishMillis(System.currentTimeMillis() - raceStartTime);
                    finishOrder.add(typist);
                }
            }
        }

        updateRaceDisplay();

        if (finishOrder.size() == typists.size())
        {
            raceTimer.stop();
            finishRace();
        }
    }

    /**
     * Advances one typist by one GUI race turn.
     *
     * @param typist the typist to advance
     */
    private void advanceGUITypist(GUITypist typist)
    {
        typist.setJustMistyped(false);

        if (typist.getBurnoutTurnsRemaining() > 0)
        {
            typist.setBurnoutTurnsRemaining(typist.getBurnoutTurnsRemaining() - 1);
            return;
        }

        double currentAccuracy = getCurrentAccuracy(typist);
        double burnoutChance = typist.getBurnoutRisk();

        if (caffeineBox.isSelected() && turnNumber > 10)
        {
            burnoutChance = burnoutChance + 0.025;
        }

        typist.increaseKeyStrokes();

        if (random.nextDouble() < currentAccuracy)
        {
            typist.increaseCorrectStrokes();

            int movement = 1;

            if (random.nextDouble() < typist.getSpeedBoostChance())
            {
                movement = movement + 1;
            }

            if (caffeineBox.isSelected() && turnNumber <= 10)
            {
                movement = movement + 1;
            }

            typist.setProgress(typist.getProgress() + movement);
        }
        else
        {
            typist.increaseMistypes();
            typist.setJustMistyped(true);

            int slideBack = NORMAL_SLIDE_BACK;

            if (autocorrectBox.isSelected())
            {
                slideBack = 1;
            }

            typist.setProgress(typist.getProgress() - slideBack);
        }

        if (random.nextDouble() < burnoutChance)
        {
            typist.increaseBurnoutCount();
            typist.setBurnoutTurnsRemaining(typist.getBurnoutDuration());
            typist.setAccuracy(typist.getAccuracy() - 0.01);
        }
    }

    /**
     * Calculates the current accuracy after global modifiers.
     *
     * @param typist the typist
     * @return current accuracy
     */
    private double getCurrentAccuracy(GUITypist typist)
    {
        double value = typist.getAccuracy();

        if (nightShiftBox.isSelected())
        {
            value = value - 0.08;
        }

        if (typist.getAccessory().equals("Energy Drink"))
        {
            if (typist.getProgress() < currentPassage.length() / 2)
            {
                value = value + 0.08;
            }
            else
            {
                value = value - 0.06;
            }
        }

        return clamp(value);
    }

    /**
     * Finishes the race and announces the winner.
     */
    private void finishRace()
    {
        startButton.setEnabled(true);

        calculateFinalStatistics();
        cumulativeStats.addRaceResult(finishOrder);
        updateStatsPanel();

        if (!finishOrder.isEmpty())
        {
            GUITypist winner = finishOrder.get(0);
            JOptionPane.showMessageDialog(frame,
                    "Winner: " + winner.getName() + "\n" +
                            "Turns: " + turnNumber + "\n" +
                            "Finish time: " + winner.getFinishMillis() + " ms\n" +
                            "WPM: " + String.format("%.1f", winner.getWpm()) + "\n" +
                            "Accuracy: " + String.format("%.1f", winner.getAccuracyPercent()) + "%\n" +
                            "Points earned: " + winner.getPointsEarned(),
                    "Race complete", JOptionPane.INFORMATION_MESSAGE);

            raceInfoLabel.setText("Race complete | Winner: " + winner.getName());
        }
    }


    /**
     * Calculates final WPM, accuracy percentage and reward points for all typists.
     */
    private void calculateFinalStatistics()
    {
        for (int i = 0; i < finishOrder.size(); i++)
        {
            GUITypist typist = finishOrder.get(i);

            double wordsTyped = currentPassage.length() / 5.0;
            double minutesTaken = typist.getFinishMillis() / 60000.0;

            double wpm = 0.0;

            if (minutesTaken > 0.0)
            {
                wpm = wordsTyped / minutesTaken;
            }

            double accuracyPercent = 0.0;

            if (typist.getKeyStrokes() > 0)
            {
                accuracyPercent = (100.0 * typist.getCorrectStrokes()) / typist.getKeyStrokes();
            }

            typist.setWpm(wpm);
            typist.setAccuracyPercent(accuracyPercent);
            typist.setPointsEarned(calculatePoints(i + 1, typist));
        }
    }

    /**
     * Calculates reward points for one typist.
     *
     * Points account for finishing position, WPM, and burnout penalties.
     *
     * @param position finishing position
     * @param typist the typist
     * @return points earned
     */
    private int calculatePoints(int position, GUITypist typist)
    {
        int basePoints = typists.size() - position + 1;
        int speedBonus = 0;

        if (typist.getWpm() >= 80.0)
        {
            speedBonus = 2;
        }
        else if (typist.getWpm() >= 40.0)
        {
            speedBonus = 1;
        }

        int cleanRaceBonus = 0;

        if (typist.getBurnoutCount() == 0)
        {
            cleanRaceBonus = 1;
        }

        int burnoutPenalty = typist.getBurnoutCount();

        int points = basePoints + speedBonus + cleanRaceBonus - burnoutPenalty;

        if (points < 0)
        {
            points = 0;
        }

        return points;
    }

    /**
     * Updates the visible stats and leaderboard panel.
     */
    private void updateStatsPanel()
    {
        if (resultsTextArea != null && leaderboardTextArea != null)
        {
            resultsTextArea.setText(cumulativeStats.buildRaceResultsText(finishOrder));
            leaderboardTextArea.setText(cumulativeStats.buildLeaderboardText());

            resultsTextArea.setCaretPosition(0);
            leaderboardTextArea.setCaretPosition(0);
        }
    }

    /**
     * Updates all progress bars and passage labels.
     */
    private void updateRaceDisplay()
    {
        for (int i = 0; i < MAX_TYPISTS; i++)
        {
            if (i < typists.size())
            {
                GUITypist typist = typists.get(i);
                int percent = (int) ((100.0 * typist.getProgress()) / currentPassage.length());

                if (percent > 100)
                {
                    percent = 100;
                }

                progressBars[i].setVisible(true);
                statusLabels[i].setVisible(true);
                passageLabels[i].setVisible(true);

                progressBars[i].setValue(percent);
                progressBars[i].setString(percent + "%");
                progressBars[i].setForeground(typist.getColour());

                passageLabels[i].setText(buildPassageHtml(typist));

                String status = typist.getSymbol() + "  " + typist.getName() +
                        " | " + typist.getTypingStyle() +
                        " | " + typist.getKeyboardType();

                if (typist.isFinished())
                {
                    status = status + " | finished";
                }
                else if (typist.getBurnoutTurnsRemaining() > 0)
                {
                    status = status + " | BURNT OUT (" + typist.getBurnoutTurnsRemaining() + ")";
                }
                else if (typist.hasJustMistyped())
                {
                    status = status + " | just mistyped";
                }

                statusLabels[i].setText(status);
            }
            else
            {
                progressBars[i].setVisible(false);
                statusLabels[i].setVisible(false);
                passageLabels[i].setVisible(false);
            }
        }
    }

    /**
     * Builds HTML text showing completed and remaining passage text.
     *
     * @param typist the typist
     * @return HTML passage display
     */
    private String buildPassageHtml(GUITypist typist)
    {
        int progress = typist.getProgress();

        if (progress > currentPassage.length())
        {
            progress = currentPassage.length();
        }

        String completed = escapeHtml(currentPassage.substring(0, progress));
        String remaining = escapeHtml(currentPassage.substring(progress));
        String colour = toHtmlColour(typist.getColour());

        return "<html><span style='color:" + colour + "; font-weight:bold;'>" + completed +
                "</span><span style='background-color:#ffb6d9;color:#2d1e2a;'>" + typist.getSymbol() +
                "</span><span style='color:#ffeeF7;'>" + remaining + "</span></html>";
    }

    /**
     * Resets the visual race display.
     */
    private void resetRaceDisplay()
    {
        if (raceTimer != null && raceTimer.isRunning())
        {
            raceTimer.stop();
        }

        currentPassage = getSelectedPassage();
        typists = createPreviewTypists();
        finishOrder = new ArrayList<>();

        startButton.setEnabled(true);
        raceInfoLabel.setText("Ready | Length: " + currentPassage.length() + " chars");

        updateRaceDisplay();
    }

    /**
     * Creates preview typists so the display is not empty before the race.
     *
     * @return preview typists
     */
    private ArrayList<GUITypist> createPreviewTypists()
    {
        ArrayList<GUITypist> previewTypists = new ArrayList<>();
        int seatCount = (Integer) seatSpinner.getValue();

        for (int i = 0; i < seatCount; i++)
        {
            String name = nameFields[i].getText().trim();
            if (name.length() == 0)
            {
                name = "Typist " + (i + 1);
            }

            String symbolText = symbolFields[i].getText().trim();
            char symbol = symbolText.length() == 0 ? (char) ('A' + i) : symbolText.charAt(0);

            previewTypists.add(new GUITypist(
                    name,
                    symbol,
                    (String) styleBoxes[i].getSelectedItem(),
                    (String) keyboardBoxes[i].getSelectedItem(),
                    (String) accessoryBoxes[i].getSelectedItem(),
                    getColour((String) colourBoxes[i].getSelectedItem())
            ));
        }

        return previewTypists;
    }

    /**
     * Updates which typist rows are enabled based on the selected seat count.
     */
    private void updateEnabledTypistRows()
    {
        if (nameFields == null)
        {
            return;
        }

        int seatCount = (Integer) seatSpinner.getValue();

        for (int i = 0; i < MAX_TYPISTS; i++)
        {
            boolean enabled = i < seatCount;

            nameFields[i].setEnabled(enabled);
            symbolFields[i].setEnabled(enabled);
            styleBoxes[i].setEnabled(enabled);
            keyboardBoxes[i].setEnabled(enabled);
            accessoryBoxes[i].setEnabled(enabled);
            colourBoxes[i].setEnabled(enabled);
        }

        if (progressBars != null)
        {
            resetRaceDisplay();
        }
    }

    /**
     * Updates the passage length preview.
     */
    private void updatePassagePreview()
    {
        if (passagePreviewLabel != null)
        {
            String passage = getSelectedPassage();
            passagePreviewLabel.setText("Selected passage length: " + passage.length() + " characters");
        }
    }

    private void useCustomPassage()
    {
        if (passageChoice != null && customPassageArea != null)
        {
            passageChoice.setSelectedItem("Custom");
            updatePassagePreview();

            if (raceTimer == null || !raceTimer.isRunning())
            {
                resetRaceDisplay();
            }
        }
    }

    /**
     * Gets the selected passage text.
     *
     * @return selected passage
     */
    private String getSelectedPassage()
    {
        String selected = (String) passageChoice.getSelectedItem();

        if (selected == null)
        {
            return "The quick brown fox jumps over the lazy dog.";
        }
        else if (selected.equals("Short"))
        {
            return "The quick brown fox jumps over the lazy dog.";
        }
        else if (selected.equals("Medium"))
        {
            return "Pink keyboards clatter quickly as every typist races to finish before burnout strikes.";
        }
        else if (selected.equals("Long"))
        {
            return "Typing races reward focus, rhythm and accuracy. A fast typist can build an early lead, but mistypes and burnout can change the result before the final character is reached.";
        }
        else
        {
            return customPassageArea.getText();
        }
    }

    /**
     * Shows a summary of the current race setup.
     */
    private void showSetupSummary()
    {
        int seatCount = (Integer) seatSpinner.getValue();

        StringBuilder summary = new StringBuilder();
        summary.append("Race setup preview\n\n");
        summary.append("Passage length: ").append(getSelectedPassage().length()).append(" characters\n");
        summary.append("Typists: ").append(seatCount).append("\n");
        summary.append("Autocorrect: ").append(autocorrectBox.isSelected()).append("\n");
        summary.append("Caffeine Mode: ").append(caffeineBox.isSelected()).append("\n");
        summary.append("Night Shift: ").append(nightShiftBox.isSelected()).append("\n\n");

        for (int i = 0; i < seatCount; i++)
        {
            summary.append(i + 1).append(". ");
            summary.append(nameFields[i].getText()).append(" ");
            summary.append("(").append(symbolFields[i].getText()).append(") - ");
            summary.append(styleBoxes[i].getSelectedItem()).append(", ");
            summary.append(keyboardBoxes[i].getSelectedItem()).append(", ");
            summary.append(accessoryBoxes[i].getSelectedItem()).append(", ");
            summary.append(colourBoxes[i].getSelectedItem()).append("\n");
        }

        JOptionPane.showMessageDialog(frame, summary.toString(), "Setup preview", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Builds the right-side statistics and leaderboard panel.
     *
     * @return stats panel
     */
    private JPanel buildStatsPanel()
    {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 10));
        panel.setPreferredSize(new Dimension(330, 650));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HOT_PINK, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        resultsTextArea = buildStatsTextArea("Race results will appear here after a race finishes.");
        leaderboardTextArea = buildStatsTextArea("Leaderboard will appear here after a race finishes.");

        panel.add(wrapStatsArea("Latest race", resultsTextArea));
        panel.add(wrapStatsArea("Leaderboard and history", leaderboardTextArea));

        return panel;
    }

    /**
     * Creates a styled text area for statistics.
     *
     * @param text starting text
     * @return styled text area
     */
    private JTextArea buildStatsTextArea(String text)
    {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(false);
        area.setWrapStyleWord(false);
        area.setBackground(new Color(35, 25, 34));
        area.setForeground(TEXT);
        area.setFont(new Font("Monospaced", Font.PLAIN, 11));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return area;
    }

    /**
     * Wraps a statistics text area with a titled panel and scroll pane.
     *
     * @param title title for the area
     * @param area text area to wrap
     * @return wrapped panel
     */
    private JPanel wrapStatsArea(String title, JTextArea area)
    {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(PANEL);

        JLabel label = new JLabel(title);
        label.setForeground(HOT_PINK);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(BorderFactory.createLineBorder(SOFT_PINK, 1));

        panel.add(label, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Builds a temporary placeholder panel.
     *
     * @param text text to display inside the panel
     * @return placeholder panel
     */


    private JLabel sectionLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setForeground(HOT_PINK);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        return label;
    }

    private JPanel labelledComponent(String labelText, Component component)
    {
        JPanel panel = new JPanel(new BorderLayout(4, 2));
        panel.setBackground(PANEL);

        JLabel label = new JLabel(labelText);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));

        panel.add(label, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(360, 110));

        return panel;
    }

    private JButton pinkButton(String text)
    {
        JButton button = new JButton(text);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBackground(HOT_PINK);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SOFT_PINK, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return button;
    }

    private void styleTextField(JTextField field)
    {
        field.setBackground(new Color(35, 25, 34));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createLineBorder(SOFT_PINK));
    }

    private void styleTextArea(JTextArea area)
    {
        area.setBackground(new Color(35, 25, 34));
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
    }

    private void styleCheckBox(JCheckBox box)
    {
        box.setBackground(PANEL);
        box.setForeground(TEXT);
        box.setFocusPainted(false);
    }

    private Color getColour(String colourName)
    {
        if (colourName.equals("Soft Pink"))
        {
            return SOFT_PINK;
        }
        else if (colourName.equals("Deep Pink"))
        {
            return DEEP_PINK;
        }
        else if (colourName.equals("Rose"))
        {
            return ROSE;
        }
        else if (colourName.equals("Blush"))
        {
            return BLUSH;
        }
        else if (colourName.equals("Lilac Pink"))
        {
            return LILAC_PINK;
        }
        else
        {
            return HOT_PINK;
        }
    }

    private double clamp(double value)
    {
        if (value < 0.0)
        {
            return 0.0;
        }
        else if (value > 1.0)
        {
            return 1.0;
        }
        else
        {
            return value;
        }
    }

    private String escapeHtml(String text)
    {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String toHtmlColour(Color colour)
    {
        return String.format("#%02x%02x%02x", colour.getRed(), colour.getGreen(), colour.getBlue());
    }
}