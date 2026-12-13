package duckkitchen.logic.cooking;

/** One plate being made by hand: what every way of cooking keeps count of. */
public abstract class CookingJob {

    private int mistakes;

    /** @param count mistakes just made */
    public void addMistakes(int count) {
        mistakes += count;
    }

    /** @return mistakes so far */
    public int getMistakes() {
        return mistakes;
    }

    /** @return most mistakes that still give three stars, two stars and one star */
    public int[] limits() {
        return new int[] {0, 2, 4};
    }

    /** @return 3 for a flawless plate, 2 for one or two slips, 1 for up to four, else 0 */
    public int stars() {
        return mistakes == 0 ? 3 : mistakes <= 2 ? 2 : mistakes <= 4 ? 1 : 0;
    }

    /** @return share of the steps done, 0 to 1 */
    public abstract double progress();

    /** @return true once the plate is ready */
    public abstract boolean isDone();
}
