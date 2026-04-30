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

    private static final Color BACKGROUND = new Color(45, 30, 42);
    private static final Color PANEL = new Color(65, 42, 61);
    private static final Color HOT_PINK = new Color(255, 105, 180);
    private static final Color SOFT_PINK = new Color(255, 192, 203);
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
        frame.setSize(1050, 700);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BACKGROUND);

        frame.add(buildTitlePanel(), BorderLayout.NORTH);
        frame.add(buildPlaceholderPanel("Race setup panel will go here"), BorderLayout.WEST);
        frame.add(buildPlaceholderPanel("Race display will go here"), BorderLayout.CENTER);
        frame.add(buildPlaceholderPanel("Stats and leaderboard will go here"), BorderLayout.EAST);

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
}