import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Stores cumulative race statistics for the GUI leaderboard.
 *
 * This class tracks each typist's total points, races completed,
 * wins, best WPM, average accuracy and burnout history across races.
 *
 * @author Dianella Esguerra
 * @version 1.0
 */
public class CumulativeStats
{
    private LinkedHashMap<String, TypistRecord> records;
    private ArrayList<String> historyRows;
    private int raceNumber;

    /**
     * Creates an empty cumulative statistics tracker.
     */
    public CumulativeStats()
    {
        records = new LinkedHashMap<>();
        historyRows = new ArrayList<>();
        raceNumber = 0;
    }

    /**
     * Adds the results from a completed race into the cumulative records.
     *
     * @param finishOrder typists in finishing order
     */
    public void addRaceResult(ArrayList<GUITypist> finishOrder)
    {
        raceNumber = raceNumber + 1;

        for (int i = 0; i < finishOrder.size(); i++)
        {
            GUITypist typist = finishOrder.get(i);
            int position = i + 1;

            TypistRecord record = getOrCreateRecord(typist.getName());
            record.racesCompleted = record.racesCompleted + 1;
            record.totalPoints = record.totalPoints + typist.getPointsEarned();
            record.totalBurnouts = record.totalBurnouts + typist.getBurnoutCount();
            record.totalAccuracyPercent = record.totalAccuracyPercent + typist.getAccuracyPercent();

            if (position == 1)
            {
                record.wins = record.wins + 1;
            }

            if (typist.getWpm() > record.bestWpm)
            {
                record.bestWpm = typist.getWpm();
            }

            historyRows.add(String.format(
                    "Race %d | %d | %s | %.1f WPM | %.1f%% acc | %d burnout(s) | %d pts",
                    raceNumber,
                    position,
                    typist.getName(),
                    typist.getWpm(),
                    typist.getAccuracyPercent(),
                    typist.getBurnoutCount(),
                    typist.getPointsEarned()));
        }
    }

    /**
     * Builds a text table of the latest race results.
     *
     * @param finishOrder typists in finishing order
     * @return formatted latest race results
     */
    public String buildRaceResultsText(ArrayList<GUITypist> finishOrder)
    {
        if (finishOrder == null || finishOrder.isEmpty())
        {
            return "Race results will appear here after a race finishes.";
        }

        StringBuilder builder = new StringBuilder();

        builder.append("LATEST RACE RESULTS\n");
        builder.append("--------------------------------------------------\n");
        builder.append(String.format("%-4s %-16s %8s %8s %8s %6s\n",
                "Pos", "Typist", "WPM", "Acc %", "Burnout", "Pts"));

        for (int i = 0; i < finishOrder.size(); i++)
        {
            GUITypist typist = finishOrder.get(i);

            builder.append(String.format("%-4d %-16s %8.1f %8.1f %8d %6d\n",
                    i + 1,
                    shorten(typist.getName(), 16),
                    typist.getWpm(),
                    typist.getAccuracyPercent(),
                    typist.getBurnoutCount(),
                    typist.getPointsEarned()));
        }

        return builder.toString();
    }

    /**
     * Builds a text leaderboard ranked by total points.
     *
     * @return formatted leaderboard
     */
    public String buildLeaderboardText()
    {
        if (records.isEmpty())
        {
            return "Leaderboard will appear here after a race finishes.";
        }

        ArrayList<TypistRecord> sortedRecords = new ArrayList<>();

        for (Map.Entry<String, TypistRecord> entry : records.entrySet())
        {
            sortedRecords.add(entry.getValue());
        }

        Collections.sort(sortedRecords, new Comparator<TypistRecord>()
        {
            public int compare(TypistRecord first, TypistRecord second)
            {
                return second.totalPoints - first.totalPoints;
            }
        });

        StringBuilder builder = new StringBuilder();

        builder.append("CUMULATIVE LEADERBOARD\n");
        builder.append("--------------------------------------------------\n");
        builder.append(String.format("%-4s %-14s %6s %6s %8s %10s\n",
                "Rank", "Typist", "Pts", "Wins", "Best", "Title"));

        for (int i = 0; i < sortedRecords.size(); i++)
        {
            TypistRecord record = sortedRecords.get(i);

            builder.append(String.format("%-4d %-14s %6d %6d %8.1f %10s\n",
                    i + 1,
                    shorten(record.name, 14),
                    record.totalPoints,
                    record.wins,
                    record.bestWpm,
                    getTitle(record)));
        }

        builder.append("\nRECENT HISTORY\n");
        builder.append("--------------------------------------------------\n");

        int start = Math.max(0, historyRows.size() - 8);

        for (int i = start; i < historyRows.size(); i++)
        {
            builder.append(historyRows.get(i)).append("\n");
        }

        return builder.toString();
    }

    /**
     * Gets an existing typist record or creates one.
     *
     * @param name typist name
     * @return typist record
     */
    private TypistRecord getOrCreateRecord(String name)
    {
        if (!records.containsKey(name))
        {
            records.put(name, new TypistRecord(name));
        }

        return records.get(name);
    }

    /**
     * Awards a simple title based on cumulative performance.
     *
     * @param record typist record
     * @return title text
     */
    private String getTitle(TypistRecord record)
    {
        if (record.wins >= 3)
        {
            return "Speed Demon";
        }
        else if (record.racesCompleted >= 5 && record.totalBurnouts == 0)
        {
            return "Iron Fingers";
        }
        else if (record.bestWpm >= 80.0)
        {
            return "Rapid";
        }
        else
        {
            return "Rookie";
        }
    }

    /**
     * Shortens long names so the text table stays readable.
     *
     * @param text text to shorten
     * @param maxLength maximum length
     * @return shortened text
     */
    private String shorten(String text, int maxLength)
    {
        if (text.length() <= maxLength)
        {
            return text;
        }

        return text.substring(0, maxLength - 1) + ".";
    }

    /**
     * Private record for one typist's cumulative data.
     */
    private static class TypistRecord
    {
        private String name;
        private int racesCompleted;
        private int wins;
        private int totalPoints;
        private int totalBurnouts;
        private double bestWpm;
        private double totalAccuracyPercent;

        private TypistRecord(String name)
        {
            this.name = name;
            racesCompleted = 0;
            wins = 0;
            totalPoints = 0;
            totalBurnouts = 0;
            bestWpm = 0.0;
            totalAccuracyPercent = 0.0;
        }
    }
}