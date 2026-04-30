/**
 * Manual tests for the Typist class.
 *
 */
public class TypistTest
{
    public static void main(String[] args)
    {
        System.out.println("===== Typist class manual tests =====");

        Typist typist = new Typist('①', "TURBOFINGERS", 0.85);

        System.out.println("\nTest 1: Constructor and getters");
        System.out.println("Name: " + typist.getName());
        System.out.println("Symbol: " + typist.getSymbol());
        System.out.println("Accuracy: " + typist.getAccuracy());
        System.out.println("Progress: " + typist.getProgress());
        System.out.println("Burnt out: " + typist.isBurntOut());
        System.out.println("Burnout turns: " + typist.getBurnoutTurnsRemaining());

        System.out.println("\nTest 2: typeCharacter() moves progress forward");
        typist.typeCharacter();
        typist.typeCharacter();
        typist.typeCharacter();
        System.out.println("Progress after typing 3 characters: " + typist.getProgress());

        System.out.println("\nTest 3: slideBack() reduces progress but not below zero");
        typist.slideBack(1);
        System.out.println("Progress after sliding back 1: " + typist.getProgress());
        typist.slideBack(10);
        System.out.println("Progress after sliding back 10 from low progress: " + typist.getProgress());

        System.out.println("\nTest 4: burnOut() and recoverFromBurnout()");
        typist.burnOut(3);
        System.out.println("After burnout starts - burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        typist.recoverFromBurnout();
        System.out.println("After 1 recovery turn - burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        typist.recoverFromBurnout();
        System.out.println("After 2 recovery turns - burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        typist.recoverFromBurnout();
        System.out.println("After 3 recovery turns - burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        System.out.println("\nTest 5: setAccuracy() clamps values between 0.0 and 1.0");
        typist.setAccuracy(1.5);
        System.out.println("Accuracy after setting 1.5: " + typist.getAccuracy());

        typist.setAccuracy(-0.2);
        System.out.println("Accuracy after setting -0.2: " + typist.getAccuracy());

        typist.setAccuracy(0.72);
        System.out.println("Accuracy after setting 0.72: " + typist.getAccuracy());

        System.out.println("\nTest 6: resetToStart() clears progress and burnout");
        typist.typeCharacter();
        typist.typeCharacter();
        typist.burnOut(2);
        System.out.println("Before reset - progress: " + typist.getProgress()
                + ", burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        typist.resetToStart();
        System.out.println("After reset - progress: " + typist.getProgress()
                + ", burnt out: " + typist.isBurntOut()
                + ", turns remaining: " + typist.getBurnoutTurnsRemaining());

        System.out.println("\n===== End of Typist tests =====");
    }
}