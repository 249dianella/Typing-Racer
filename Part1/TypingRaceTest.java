/**
 * Manual test runner for the TypingRace class.
 *
 * This class creates three Typist objects, adds them to a race,
 * and starts the textual typing race simulation.
 */
public class TypingRaceTest
{
    public static void main(String[] args)
    {
        Typist typist1 = new Typist('①', "TURBOFINGERS", 0.85);
        Typist typist2 = new Typist('②', "QWERTY_QUEEN", 0.60);
        Typist typist3 = new Typist('③', "HUNT_N_PECK", 0.35);

        TypingRace race = new TypingRace(30);

        race.addTypist(typist1, 1);
        race.addTypist(typist2, 2);
        race.addTypist(typist3, 3);

        race.startRace();
    }
}