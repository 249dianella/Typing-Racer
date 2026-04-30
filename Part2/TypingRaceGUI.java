import javax.swing.*;
import java.awt.*;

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

    private static final int MAX_TYPISTS = 6;

    private static final Color BACKGROUND = new Color(45, 30, 42);
    private static final Color PANEL = new Color(65, 42, 61);
    private static final Color PANEL_LIGHT = new Color(88, 54, 82);
    private static final Color HOT_PINK = new Color(255, 105, 180);
    private static final Color SOFT_PINK = new Color(255, 192, 203);
    private static final Color DEEP_PINK = new Color(199, 21, 133);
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
        frame = new JFrame("Typing Race Simulator - GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 720);
        frame.setMinimumSize(new Dimension(950, 620));
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);

        frame.add(buildTitlePanel(), BorderLayout.NORTH);
        frame.add(buildSetupPanel(), BorderLayout.WEST);
        frame.add(buildPlaceholderPanel("Race display will go here"), BorderLayout.CENTER);
        frame.add(buildPlaceholderPanel("Stats and leaderboard will go here"), BorderLayout.EAST);

        updateEnabledTypistRows();
        updatePassagePreview();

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
        setupPanel.add(buildTypistEditorPanel());

        JButton previewButton = pinkButton("Preview setup");
        previewButton.addActionListener(e -> showSetupSummary());
        setupPanel.add(Box.createVerticalStrut(10));
        setupPanel.add(previewButton);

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
     * Builds a temporary placeholder panel.
     *
     * @param text text to display inside the panel
     * @return placeholder panel
     */
    private JPanel buildPlaceholderPanel(String text)
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(HOT_PINK, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }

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
        button.setBackground(HOT_PINK);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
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
}