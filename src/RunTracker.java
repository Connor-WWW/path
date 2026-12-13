
import components.path.Path;
import components.path.Path.Point;
import components.path.Path1;
import components.sequence.Sequence;
import components.sequence.Sequence1L;
import components.simplereader.SimpleReader;
import components.simplereader.SimpleReader1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;

/**
 * Tracks the progress of a run, including distance, time, and other relevant
 * metrics.
 *
 * Example use case of Path.
 *
 * @author Connor Weske
 */
public class RunTracker {

    /**
     * Path that contains all of the run's checkpoints and their locations.
     */
    private Path checkpoints;

    /**
     * Sequence that contains all of the user's times for each checkpoint.
     */
    private Sequence<Double> times;

    /**
     * Represents the index of the checkpoint the runner is currently at.
     */
    private int currentCheckpoint;

    /**
     * Creator of initial representation.
     */
    private void createNewRep() {
        this.checkpoints = new Path1();
        this.times = new Sequence1L<>();
        this.currentCheckpoint = 0;
    }

    /**
     * No-argument constructor.
     */
    public RunTracker() {
        this.createNewRep();
    }

    /**
     * Adds a checkpoint to the end of the run.
     *
     * @param xPos
     *            The x coordinate of this checkpoint.
     * @param yPos
     *            The y coordinate of this checkpoint.
     * @updates this
     * @requires this checkpoint wasn't just added previously.
     * @ensures this = #this + given checkpoint.
     */
    public void addCheckpoint(int xPos, int yPos) {
        this.checkpoints.add(this.checkpoints.length(), xPos, yPos);
    }

    /**
     * Removes a checkpoint at index within the run.
     *
     * @param index
     *            The index of the checkpoint within the run.
     * @updates this
     * @requires {@code 0 <= index and index < |this|}
     * @ensures #this[0, index) * #this[index + 1, |#this|)
     */
    public void removeCheckpoint(int index) {
        this.checkpoints.remove(index);
    }

    /**
     * Clears out old times and sets the current checkpoint to the start of the
     * run.
     *
     * @updates this
     */
    public void startRun() {
        this.times.clear();
        this.currentCheckpoint = 0;
    }

    /**
     * Records the given time for the current checkpoint and advances to the
     * next checkpoint, if there's more. Returns true only if at the end of the
     * run.
     *
     * @param time
     *            The time to record for the current checkpoint.
     * @return whether the final checkpoint was just completed.
     * @updates this
     * @ensures given time is captured for the currentCheckpoint and the run
     *          advances to the next checkpoint if there's more, otherwise
     *          returns true.
     */
    public boolean reachedCheckpoint(double time) {
        boolean output = false;
        this.times.add(this.currentCheckpoint, time);
        this.currentCheckpoint++;
        if (this.currentCheckpoint == this.checkpoints.length()) {
            output = true;
            this.currentCheckpoint--;
        }
        return output;
    }

    /**
     * Reports the current euclidean distance from the start of the run to the
     * current checkpoint.
     *
     * @return euclidean distance from run start to current checkpoint.
     * @requires run contains checkpoints and the current checkpoint is a valid
     *           checkpoint.
     * @ensures currentDistance = sums of euclidean distances between all past
     *          checkpoints to this checkpoint.
     */
    public double currentDistance() {
        double output = 0.0;
        if (this.currentCheckpoint != 0) {
            Point first = this.checkpoints.remove(0);
            this.checkpoints.add(0, first.x(), first.y());
            for (int i = 1; i < this.currentCheckpoint + 1; i++) {
                Point next = this.checkpoints.remove(i);
                this.checkpoints.add(i, next.x(), next.y());
                output += next.distance(first);
                first = next;
            }
        }
        return output;
    }

    /**
     * Reports the current elapsed time between all previous checkpoints up to
     * the current checkpoint.
     *
     * @return total elapsed time from the start of the run to the current
     *         checkpoint.
     * @requires run contains checkpoints and the current checkpoint is a valid
     *           checkpoint.
     * @ensures currentTime = sums of all previous checkpoints' times and the
     *          current checkpoint's time.
     */
    public double currentTime() {
        double output = 0.0;
        if (this.checkpoints.length() > 0) {
            int timeLength = this.times.length();
            for (int i = 0; i < timeLength; i++) {
                double current = this.times.remove(i);
                output += current;
                this.times.add(i, current);
            }
        }
        return output;
    }

    /**
     * Reports the run's total euclidean distance.
     *
     * @return Sum of all of the distances from the first checkpoint through all
     *         checkpoints until the end of the run.
     */
    public double totalDistance() {
        return this.checkpoints.totalDistance();
    }

    /**
     * Keeps track of the user's run, allowing the modification of checkpoints,
     * records the time it takes to make it to each of these checkpoints,
     * mid-run time and distance totals, and outputs final time, distance, and
     * average speed at the end of the run.
     *
     * @param args
     *            Unused.
     */
    public static void main(String... args) {
        SimpleReader in = new SimpleReader1L();
        SimpleWriter out = new SimpleWriter1L();
        RunTracker run = new RunTracker();
        out.println("ADD to add a checkpoint, REMOVE to remove a checkpoint, "
                + "anything else to continue.");
        String firstInput = in.nextLine();
        while (firstInput.equals("ADD") || firstInput.equals("REMOVE")) {
            if (firstInput.equals("ADD")) {
                out.println("Provide an X Coordinate.");
                int x = in.nextInteger();
                out.println("Provide an Y Coordinate.");
                int y = in.nextInteger();
                run.addCheckpoint(x, y);
            } else {
                out.println("Provide index of checkpoint to remove.");
                int index = in.nextInteger();
                run.removeCheckpoint(index);
            }
            out.println(
                    "ADD to add a checkpoint, REMOVE to remove a checkpoint, "
                            + "anything else to continue.");
            firstInput = in.nextLine();
        }
        run.startRun();

        out.println("LOG to enter a time for the current checkpoint,"
                + " TIME for current time, DIST for current distance,"
                + " anything else to end the run early.");

        firstInput = in.nextLine();

        while (firstInput.equals("LOG") || firstInput.equals("TIME")
                || firstInput.equals("DIST")) {
            boolean completeRun = false;
            if (firstInput.equals("LOG")) {
                out.println("Please provide a time: ");
                double time = in.nextDouble();
                completeRun = run.reachedCheckpoint(time);
                if (completeRun) {
                    out.println("You've reached the last checkpoint.");
                    firstInput = "END";
                }
            } else if (firstInput.equals("TIME")) {
                out.println("Current run time: " + run.currentTime());
            } else {
                out.println("Current run distance: " + run.currentDistance());
            }
            if (!completeRun) {
                out.println("LOG to enter a time for the current checkpoint,"
                        + " TIME for current time, DIST for current distance,"
                        + " anything else to end the run early.");
                firstInput = in.nextLine();
            }
        }

        double totalTime = run.currentTime();
        double totalDistance = run.totalDistance();
        double pace = totalDistance / totalTime;

        out.println("Final time: " + totalTime);
        out.println("Total distance: " + totalDistance);
        out.println("Average speed: " + pace);

        in.close();
        out.close();
    }
}
