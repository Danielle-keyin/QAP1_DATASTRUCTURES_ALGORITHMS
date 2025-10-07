import java.util.*;

public class Main {
    public static void main(String[] args) {
        // size wasnt given so went with this
        Theater theater = new Theater(8, 12);
        Scanner sc = new Scanner(System.in);

        System.out.println("================================================");
        System.out.println("      Welcome to The Runtime Reel Theater");
        System.out.println("   Where every performance executes smoothly!");
        System.out.println("================================================");
        System.out.println();
        theater.printChart();

        while (true) {
            System.out.println();
            System.out.println("Choose an option:");
            System.out.println("1) Display seating chart");
            System.out.println("2) Reserve a seat");
            System.out.println("3) Cancel a reservation");
            System.out.println("4) Quit");
            System.out.print("> ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    theater.printChart();
                    break;
                case "2":
                    System.out.print("Enter seat to reserve (ex: B5, C3): ");
                    String toReserve = sc.nextLine().trim();
                    Theater.ActionResult r = theater.reserve(toReserve);
                    if (r == Theater.ActionResult.SUCCESS) {
                        System.out.println("Reserved " + toReserve.toUpperCase());
                    } else if (r == Theater.ActionResult.ALREADY_TAKEN) {
                        System.out.println("Sorry, " + toReserve.toUpperCase() + " is already reserved.");
                        String suggestion = theater.suggestNearestAvailable(toReserve);
                        if (suggestion != null) {
                            System.out.println("How about this near by seat? " + suggestion);
                            System.out.print("Reserve " + suggestion + "? (y/n): ");
                            String yn = sc.nextLine().trim().toLowerCase();
                            if (yn.startsWith("y")) {
                                theater.reserve(suggestion);
                                System.out.println("Reserved " + suggestion);
                            }
                        } else {
                            System.out.println("Fully booked.");
                        }
                    } else {
                        System.out.println("Invalid seat format or out of range.");
                    }
                    theater.printChart();
                    break;
                case "3":
                    System.out.print("Enter seat to cancel (ex: B5): ");
                    String toCancel = sc.nextLine().trim();
                    Theater.ActionResult c = theater.cancel(toCancel);
                    if (c == Theater.ActionResult.SUCCESS) {
                        System.out.println("Canceled reservation for " + toCancel.toUpperCase());
                    } else if (c == Theater.ActionResult.NOT_RESERVED) {
                        System.out.println(toCancel.toUpperCase() + " was not reserved.");
                    } else {
                        System.out.println("Invalid seat format or out of range.");
                    }
                    theater.printChart();
                    break;
                case "4":
                    System.out.println("Thanks for visiting The Runtime Reel Theater!");
                    System.out.println("May your code always compile and your seats always be available! :D");
                    return;
                default:
                    System.out.println("Please choose 1–4.");
            }
        }
    }
}


class Theater {
    private final boolean[][] seats;
    private final int rows;
    private final int cols;

    enum ActionResult { SUCCESS, ALREADY_TAKEN, NOT_RESERVED, INVALID }

    Theater(int rows, int cols) {
        if (rows <= 0 || cols <= 0 || rows > 26) {
            throw new IllegalArgumentException("Rows 1–26, Cols > 0 required.");
        }
        this.rows = rows;
        this.cols = cols;
        this.seats = new boolean[rows][cols];
    }

    void printChart() {
        System.out.println();
        System.out.println("Legend: O = available, X = reserved");
        System.out.print("     ");
        for (int c = 1; c <= cols; c++) {
            System.out.printf("%-3d", c);
        }
        System.out.println();
        for (int r = 0; r < rows; r++) {
            System.out.printf(" %c | ", (char)('A' + r));
            for (int c = 0; c < cols; c++) {
                System.out.printf("%-3s", seats[r][c] ? "X" : "O");
            }
            System.out.println();
        }
    }
    // reserve
    ActionResult reserve(String seatCode) {
        int[] rc = parseSeat(seatCode);
        if (rc == null) return ActionResult.INVALID;
        int r = rc[0], c = rc[1];
        if (seats[r][c]) return ActionResult.ALREADY_TAKEN;
        seats[r][c] = true;
        return ActionResult.SUCCESS;
    }

    // cancel
    ActionResult cancel(String seatCode) {
        int[] rc = parseSeat(seatCode);
        if (rc == null) return ActionResult.INVALID;
        int r = rc[0], c = rc[1];
        if (!seats[r][c]) return ActionResult.NOT_RESERVED;
        seats[r][c] = false;
        return ActionResult.SUCCESS;
    }

    // suggest a near by seat
    String suggestNearestAvailable(String seatCode) {
        int[] rc = parseSeat(seatCode);
        if (rc == null) return suggestFirstAvailable();
        int targetR = rc[0], targetC = rc[1];
        // trying something new here
        int radius = 1;
        while (true) {
            boolean anyChecked = false;
            int left = targetC - radius;
            if (left >= 0) {
                anyChecked = true;
                if (!seats[targetR][left]) return toSeatCode(targetR, left);
            }
            int right = targetC + radius;
            if (right < cols) {
                anyChecked = true;
                if (!seats[targetR][right]) return toSeatCode(targetR, right);
            }
            if (!anyChecked) break;
            radius++;
        }

        int bestR = -1, bestC = -1, bestDist = Integer.MAX_VALUE;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!seats[r][c]) {
                    int dist = Math.abs(r - targetR) + Math.abs(c - targetC);
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestR = r;
                        bestC = c;
                    }
                }
            }
        }
        return (bestR == -1) ? null : toSeatCode(bestR, bestC);
    }

    private String suggestFirstAvailable() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!seats[r][c]) return toSeatCode(r, c);
            }
        }
        return null;
    }

    private int[] parseSeat(String seatCode) {
        if (seatCode == null || seatCode.isEmpty()) return null;
        seatCode = seatCode.trim().toUpperCase();

        if (seatCode.length() < 2) return null;
        char rowChar = seatCode.charAt(0);
        if (rowChar < 'A' || rowChar >= 'A' + rows) return null;

        String numPart = seatCode.substring(1);
        if (!numPart.matches("\\d+")) return null;

        int colNum = Integer.parseInt(numPart); // human 1-based
        if (colNum < 1 || colNum > cols) return null;

        int r = rowChar - 'A';
        int c = colNum - 1;
        return new int[]{r, c};
    }

    private String toSeatCode(int r, int c) {
        return "" + (char)('A' + r) + (c + 1);
    }
}
