/**
 * Simple launcher for the Part II graphical typing race.
 *
 * This class provides a small, clear entry point for running the GUI version
 * without needing to interact directly with the main GUI class.
 *
 * @author Dianella Esguerra
 * @version 1.0
 */
public class TypingRaceGUIRunner
{
    /**
     * Launches the graphical typing race.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args)
    {
        TypingRaceGUI gui = new TypingRaceGUI();
        gui.startRaceGUI();
    }
}