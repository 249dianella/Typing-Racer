import java.util.concurrent.TimeUnit;
import java.lang.Math;

/**
 * A typing race simulation. Three typists race to complete a passage of text,
 * advancing character by character or sliding backwards when they mistype.
 *
 * This class manages the race mechanics and prints the race to the terminal.
 *
 * @author TyPosaurus, improved by Dianella Esguerra
 * @version 1.0
 */
public class TypingRace
{
    private int passageLength;
    private Typist seat1Typist;
    private Typist seat2Typist;
    private Typist seat3Typist;

    private boolean seat1JustMistyped;
    private boolean seat2JustMistyped;
    private boolean seat3JustMistyped;

    private static final int SLIDE_BACK_AMOUNT = 2;
    private static final int BURNOUT_DURATION = 3;

    /**
     * Constructor for objects of class TypingRace.
     *
     * @param passageLength the number of characters in the passage
     */
    public TypingRace(int passageLength)
    {
        if (passageLength < 1)
        {
            this.passageLength = 1;
        }
        else
        {
            this.passageLength = passageLength;
        }

        seat1Typist = null;
        seat2Typist = null;
        seat3Typist = null;

        seat1JustMistyped = false;
        seat2JustMistyped = false;
        seat3JustMistyped = false;
    }

    /**
     * Seats a typist at the given seat number.
     *
     * @param theTypist the typist to seat
     * @param seatNumber the seat number, from 1 to 3
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        if (seatNumber == 1)
        {
            seat1Typist = theTypist;
        }
        else if (seatNumber == 2)
        {
            seat2Typist = theTypist;
        }
        else if (seatNumber == 3)
        {
            seat3Typist = theTypist;
        }
        else
        {
            System.out.println("Cannot seat typist at seat " + seatNumber + " because there is no such seat.");
        }
    }

    /**
     * Starts the typing race.
     * All typists are reset, then the simulation runs until a typist wins.
     */
    public void startRace()
    {
        boolean finished = false;
        Typist winner = null;
        double originalWinnerAccuracy = 0.0;

        resetTypist(seat1Typist);
        resetTypist(seat2Typist);
        resetTypist(seat3Typist);

        while (!finished)
        {
            seat1JustMistyped = advanceTypist(seat1Typist);
            seat2JustMistyped = advanceTypist(seat2Typist);
            seat3JustMistyped = advanceTypist(seat3Typist);

            printRace();

            winner = getWinner();

            if (winner != null)
            {
                finished = true;
                originalWinnerAccuracy = winner.getAccuracy();
            }

            try
            {
                TimeUnit.MILLISECONDS.sleep(200);
            }
            catch (InterruptedException e)
            {
                System.out.println("Race animation was interrupted.");
            }
        }

        if (winner != null)
        {
            winner.setAccuracy(winner.getAccuracy() + 0.02);

            System.out.println();
            System.out.println("And the winner is... " + winner.getName() + "!");
            System.out.println("Final accuracy: " + String.format("%.2f", winner.getAccuracy())
                    + " (improved from " + String.format("%.2f", originalWinnerAccuracy) + ")");
        }
    }

    /**
     * Resets a typist if the seat is occupied.
     *
     * @param theTypist the typist to reset
     */
    private void resetTypist(Typist theTypist)
    {
        if (theTypist != null)
        {
            theTypist.resetToStart();
        }
    }

    /**
     * Simulates one turn for a typist.
     *
     * @param theTypist the typist to advance
     * @return true if the typist mistyped this turn
     */
    private boolean advanceTypist(Typist theTypist)
    {
        boolean justMistyped = false;

        if (theTypist == null)
        {
            return false;
        }

        if (theTypist.isBurntOut())
        {
            theTypist.recoverFromBurnout();
            return false;
        }

        if (Math.random() < theTypist.getAccuracy())
        {
            theTypist.typeCharacter();
        }
        else
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);
            justMistyped = true;
        }

        if (Math.random() < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);
            theTypist.setAccuracy(theTypist.getAccuracy() - 0.01);
        }

        return justMistyped;
    }

    /**
     * Returns true if the given typist has reached or passed the finish.
     *
     * @param theTypist the typist to check
     * @return true if the typist has completed the race
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        if (theTypist == null)
        {
            return false;
        }

        return theTypist.getProgress() >= passageLength;
    }

    /**
     * Returns the winning typist, or null if nobody has finished yet.
     *
     * @return the winning typist, or null
     */
    private Typist getWinner()
    {
        if (raceFinishedBy(seat1Typist))
        {
            return seat1Typist;
        }
        else if (raceFinishedBy(seat2Typist))
        {
            return seat2Typist;
        }
        else if (raceFinishedBy(seat3Typist))
        {
            return seat3Typist;
        }
        else
        {
            return null;
        }
    }

    /**
     * Prints the current state of the race.
     */
    private void printRace()
    {
        System.out.print('\u000C');

        System.out.println("  TYPING RACE - passage length: " + passageLength + " chars");
        multiplePrint('=', passageLength + 3);
        System.out.println();

        printSeat(seat1Typist, seat1JustMistyped);
        System.out.println();

        printSeat(seat2Typist, seat2JustMistyped);
        System.out.println();

        printSeat(seat3Typist, seat3JustMistyped);
        System.out.println();

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [~] = burnt out    [<] = just mistyped");
    }

    /**
     * Prints one typist's lane.
     *
     * @param theTypist the typist whose lane should be printed
     * @param justMistyped true if the typist mistyped this turn
     */
    private void printSeat(Typist theTypist, boolean justMistyped)
    {
        if (theTypist == null)
        {
            System.out.print("| empty seat |");
            return;
        }

        int visibleProgress = theTypist.getProgress();

        if (visibleProgress > passageLength)
        {
            visibleProgress = passageLength;
        }

        String marker = Character.toString(theTypist.getSymbol());

        if (theTypist.isBurntOut())
        {
            marker = marker + "~";
        }
        else if (justMistyped)
        {
            marker = marker + " [<]";
        }

        int spacesBefore = visibleProgress;

        if (spacesBefore > passageLength - marker.length())
        {
            spacesBefore = passageLength - marker.length();
        }

        if (spacesBefore < 0)
        {
            spacesBefore = 0;
        }

        int spacesAfter = passageLength - spacesBefore - marker.length();

        if (spacesAfter < 0)
        {
            spacesAfter = 0;
        }

        System.out.print('|');
        multiplePrint(' ', spacesBefore);
        System.out.print(marker);
        multiplePrint(' ', spacesAfter);
        System.out.print('|');
        System.out.print(' ');

        if (theTypist.isBurntOut())
        {
            String turnLabel = "turns";

            if (theTypist.getBurnoutTurnsRemaining() == 1)
            {
                turnLabel = "turn";
            }

            System.out.print(theTypist.getName()
                    + " (Accuracy: " + String.format("%.2f", theTypist.getAccuracy()) + ")"
                    + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " " + turnLabel + ")");
        }
        else if (justMistyped)
        {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + String.format("%.2f", theTypist.getAccuracy()) + ")"
                    + " <- just mistyped");
        }
        else
        {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + String.format("%.2f", theTypist.getAccuracy()) + ")");
        }
    }

    /**
     * Prints a character a given number of times.
     *
     * @param aChar the character to print
     * @param times how many times to print it
     */
    private void multiplePrint(char aChar, int times)
    {
        int i = 0;

        while (i < times)
        {
            System.out.print(aChar);
            i = i + 1;
        }
    }

    /**
     * Main method used to run the textual typing race simulation.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args)
    {
        Typist typist1 = new Typist('①', "TURBOFINGERS", 0.85);
        Typist typist2 = new Typist('②', "QWERTY_QUEEN", 0.60);
        Typist typist3 = new Typist('③', "HUNT_N_PECK", 0.35);

        TypingRace race = new TypingRace(40);

        race.addTypist(typist1, 1);
        race.addTypist(typist2, 2);
        race.addTypist(typist3, 3);

        race.startRace();
    }
}