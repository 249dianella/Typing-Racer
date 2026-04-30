import java.awt.Color;

/**
 * Represents one typist in the graphical typing race.
 *
 * This class stores the typist's configuration choices, race progress,
 * performance statistics, and reward information for the GUI simulation.
 *
 * @author Dianella Esguerra
 * @version 1.0
 */
public class GUITypist
{
    private String name;
    private char symbol;
    private String typingStyle;
    private String keyboardType;
    private String accessory;
    private Color colour;

    private int progress;
    private int burnoutTurnsRemaining;
    private int burnoutDuration;
    private int burnoutCount;
    private int correctStrokes;
    private int keyStrokes;
    private int mistypes;
    private int pointsEarned;

    private boolean justMistyped;
    private boolean finished;

    private long finishMillis;

    private double accuracy;
    private double speedBoostChance;
    private double burnoutRisk;
    private double wpm;
    private double accuracyPercent;

    /**
     * Creates a GUI typist with custom settings.
     *
     * @param name the typist's name
     * @param symbol the typist's display symbol
     * @param typingStyle the chosen typing style
     * @param keyboardType the chosen keyboard type
     * @param accessory the chosen accessory
     * @param colour the typist's display colour
     */
    public GUITypist(String name, char symbol, String typingStyle, String keyboardType, String accessory, Color colour)
    {
        this.name = name;
        this.symbol = symbol;
        this.typingStyle = typingStyle;
        this.keyboardType = keyboardType;
        this.accessory = accessory;
        this.colour = colour;

        accuracy = 0.65;
        speedBoostChance = 0.10;
        burnoutRisk = 0.015;
        burnoutDuration = 3;

        applyAttributeChoices();
        resetForRace();
    }

    /**
     * Applies the selected style, keyboard, and accessory effects.
     */
    private void applyAttributeChoices()
    {
        if (typingStyle.equals("Touch Typist"))
        {
            accuracy = accuracy + 0.15;
            speedBoostChance = speedBoostChance + 0.10;
            burnoutRisk = burnoutRisk + 0.01;
        }
        else if (typingStyle.equals("Hunt & Peck"))
        {
            accuracy = accuracy - 0.15;
            speedBoostChance = speedBoostChance - 0.05;
            burnoutRisk = burnoutRisk - 0.005;
        }
        else if (typingStyle.equals("Phone Thumbs"))
        {
            accuracy = accuracy - 0.05;
            speedBoostChance = speedBoostChance + 0.08;
        }
        else if (typingStyle.equals("Voice-to-Text"))
        {
            accuracy = accuracy + 0.07;
            speedBoostChance = speedBoostChance - 0.02;
        }

        if (keyboardType.equals("Mechanical"))
        {
            accuracy = accuracy + 0.03;
            speedBoostChance = speedBoostChance + 0.05;
        }
        else if (keyboardType.equals("Touchscreen"))
        {
            accuracy = accuracy - 0.08;
            speedBoostChance = speedBoostChance + 0.04;
        }
        else if (keyboardType.equals("Stenography"))
        {
            accuracy = accuracy + 0.04;
            speedBoostChance = speedBoostChance + 0.18;
            burnoutRisk = burnoutRisk + 0.015;
        }

        if (accessory.equals("Wrist Support"))
        {
            burnoutDuration = 2;
        }
        else if (accessory.equals("Noise-Cancelling"))
        {
            accuracy = accuracy + 0.08;
        }

        accuracy = clamp(accuracy);

        if (speedBoostChance < 0.0)
        {
            speedBoostChance = 0.0;
        }

        if (burnoutRisk < 0.002)
        {
            burnoutRisk = 0.002;
        }
    }

    /**
     * Resets race-specific state while keeping customisation choices.
     */
    public void resetForRace()
    {
        progress = 0;
        burnoutTurnsRemaining = 0;
        burnoutCount = 0;
        correctStrokes = 0;
        keyStrokes = 0;
        mistypes = 0;
        pointsEarned = 0;
        justMistyped = false;
        finished = false;
        finishMillis = 0;
        wpm = 0.0;
        accuracyPercent = 0.0;
    }

    /**
     * Clamps a value to the range 0.0 to 1.0.
     *
     * @param value the value to clamp
     * @return clamped value
     */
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

    public String getName()
    {
        return name;
    }

    public char getSymbol()
    {
        return symbol;
    }

    public String getTypingStyle()
    {
        return typingStyle;
    }

    public String getKeyboardType()
    {
        return keyboardType;
    }

    public String getAccessory()
    {
        return accessory;
    }

    public Color getColour()
    {
        return colour;
    }

    public int getProgress()
    {
        return progress;
    }

    public void setProgress(int progress)
    {
        if (progress < 0)
        {
            this.progress = 0;
        }
        else
        {
            this.progress = progress;
        }
    }

    public int getBurnoutTurnsRemaining()
    {
        return burnoutTurnsRemaining;
    }

    public void setBurnoutTurnsRemaining(int burnoutTurnsRemaining)
    {
        if (burnoutTurnsRemaining < 0)
        {
            this.burnoutTurnsRemaining = 0;
        }
        else
        {
            this.burnoutTurnsRemaining = burnoutTurnsRemaining;
        }
    }

    public int getBurnoutDuration()
    {
        return burnoutDuration;
    }

    public int getBurnoutCount()
    {
        return burnoutCount;
    }

    public void increaseBurnoutCount()
    {
        burnoutCount = burnoutCount + 1;
    }

    public int getCorrectStrokes()
    {
        return correctStrokes;
    }

    public void increaseCorrectStrokes()
    {
        correctStrokes = correctStrokes + 1;
    }

    public int getKeyStrokes()
    {
        return keyStrokes;
    }

    public void increaseKeyStrokes()
    {
        keyStrokes = keyStrokes + 1;
    }

    public int getMistypes()
    {
        return mistypes;
    }

    public void increaseMistypes()
    {
        mistypes = mistypes + 1;
    }

    public int getPointsEarned()
    {
        return pointsEarned;
    }

    public void setPointsEarned(int pointsEarned)
    {
        this.pointsEarned = pointsEarned;
    }

    public boolean hasJustMistyped()
    {
        return justMistyped;
    }

    public void setJustMistyped(boolean justMistyped)
    {
        this.justMistyped = justMistyped;
    }

    public boolean isFinished()
    {
        return finished;
    }

    public void setFinished(boolean finished)
    {
        this.finished = finished;
    }

    public long getFinishMillis()
    {
        return finishMillis;
    }

    public void setFinishMillis(long finishMillis)
    {
        this.finishMillis = finishMillis;
    }

    public double getAccuracy()
    {
        return accuracy;
    }

    public void setAccuracy(double accuracy)
    {
        this.accuracy = clamp(accuracy);
    }

    public double getSpeedBoostChance()
    {
        return speedBoostChance;
    }

    public double getBurnoutRisk()
    {
        return burnoutRisk;
    }

    public double getWpm()
    {
        return wpm;
    }

    public void setWpm(double wpm)
    {
        this.wpm = wpm;
    }

    public double getAccuracyPercent()
    {
        return accuracyPercent;
    }

    public void setAccuracyPercent(double accuracyPercent)
    {
        this.accuracyPercent = accuracyPercent;
    }
}