
import components.path.Path;
import components.path.Path.Point;
import components.path.Path1;
import components.simplereader.SimpleReader;
import components.simplereader.SimpleReader1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;

/**
 * Takes destinations and routes you to each using the shortest route.
 * GPSNavigator
 */
public final class GPSNavigator {
    /**
     * No argument constructor to prevent instantiation.
     */
    private GPSNavigator() {

    }

    /**
     * Asks the user for destinations and routes them to each using the shortest
     * path, provided that the user gives their current location.
     *
     * @param args
     *            Unused.
     */
    public static void main(String... args) {
        // Setup inputs and outputs.
        SimpleReader in = new SimpleReader1L();
        SimpleWriter out = new SimpleWriter1L();
        Path locations = new Path1();
        out.println(
                "ADD to input locations, REMOVE to remove previously entered locations, "
                        + "anything else to move on.");
        String nextInput = in.nextLine();
        // Allow the user to add and remove as many locations as they would like.
        while (nextInput.equals("ADD") || nextInput.equals("REMOVE")) {
            if (nextInput.equals("ADD")) {
                out.println("Provide an X coordinate:");
                int x = in.nextInteger();
                out.println("Provide an Y coordinate:");
                int y = in.nextInteger();
                locations.add(locations.length(), x, y);
            } else {
                out.println("Provide an index for the location to remove:");
                int index = in.nextInteger();
                locations.remove(index);
            }
            out.println("ADD to input locations, REMOVE to remove "
                    + "previously entered locations, anything else to move on.");
            nextInput = in.nextLine();
        }
        // Ask the user for their current location
        // and point them to their next closest location.
        while (locations.length() > 0) {

            out.println("What is your current X coordinate?");
            int userX = in.nextInteger();
            out.println("What is your current Y coordinate?");
            int userY = in.nextInteger();

            if (locations.hasPoint(userX, userY)) {
                out.println(
                        "You've reached one of your locations! Removing...");
                boolean foundPoint = false;
                while (!foundPoint) {
                    Point iterate = locations.remove(0);
                    if (userX == iterate.x() && userY == iterate.y()) {
                        foundPoint = true;
                    } else {
                        locations.add(locations.length(), iterate.x(),
                                iterate.y());
                    }
                }
            }

            // Use a dummy point to turn given coordinates into a point.
            locations.add(0, userX, userY);
            Point user = locations.remove(0);

            if (locations.length() > 0) {
                // Find the next closest point.
                Point current = locations.remove(0);
                double bestDist = user.distance(current);
                Point best = current;
                locations.add(0, current.x(), current.y());
                for (int i = 1; i < locations.length(); i++) {
                    current = locations.remove(i);
                    locations.add(i, current.x(), current.y());
                    if (bestDist > user.distance(current)) {
                        bestDist = user.distance(current);
                        best = current;
                    }
                }

                out.println("You are " + bestDist
                        + " away from your next location.");
                int diffX = best.x() - userX;
                int diffY = best.y() - userY;

                if (diffX < 0) {
                    out.println("Head " + (diffX * -1) + " Units west.");
                } else {
                    out.println("Head " + diffX + " Units east.");
                }
                if (diffY < 0) {
                    out.println("Head " + (diffY * -1) + " Units south.");
                } else {
                    out.println("Head " + diffY + " Units north.");
                }

                double angle = Math.atan2((double) diffY, (double) diffX);
                final int degConversion = 180;
                angle *= (degConversion / Math.PI);
                out.println("Or head straight at an angle of " + angle
                        + " degrees from facing east.");
            }
        }

        out.println("You've reached all of your locations!");

        in.close();
        out.close();
    }
}
