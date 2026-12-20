import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;

/**
 * CLRS 4th Edition — Chapter 1: The Role of Algorithms in Computing.
 *
 * Verifies the quantitative examples and exercises in Chapter 1:
 *   1. Section 1.2: Faster hardware (insertion sort) vs. better algorithm (merge sort)
 *   2. Exercise 1.2-2: Crossover where insertion sort (8n^2) beats merge sort (64n lg n)
 *   3. Exercise 1.2-3: Smallest n where 100n^2 < 2^n
 *   4. Problem 1-1: Maximum problem size n solvable in time t (1 us per step)
 */
public class Chapter01Analysis {

    private static final double MICROSECONDS_PER_SECOND = 1_000_000.0;

    public static void main(String[] args) {
        System.out.println("=== CLRS Chapter 1 Quantitative Lab ===\n");

        printSection12Comparison();
        System.out.println();

        int ex122MaxN = solveExercise122();
        System.out.printf("Exercise 1.2-2 (8n^2 < 64n lg n): holds for 2 <= n <= %d%n", ex122MaxN);
        System.out.printf("  Check n = %d: 8n^2 = %.2f, 64n lg n = %.2f (insertion faster)%n",
                ex122MaxN, 8.0 * ex122MaxN * ex122MaxN, 64.0 * ex122MaxN * lg(ex122MaxN));
        System.out.printf("  Check n = %d: 8n^2 = %.2f, 64n lg n = %.2f (merge faster)%n%n",
                ex122MaxN + 1, 8.0 * (ex122MaxN + 1) * (ex122MaxN + 1),
                64.0 * (ex122MaxN + 1) * lg(ex122MaxN + 1));

        int ex123MinN = solveExercise123();
        System.out.printf("Exercise 1.2-3 (100n^2 < 2^n): smallest positive integer n = %d%n", ex123MinN);
        System.out.printf("  Check n = %d: 100n^2 = %s, 2^n = %s%n",
                ex123MinN - 1,
                BigInteger.valueOf(100L * (ex123MinN - 1) * (ex123MinN - 1)),
                BigInteger.TWO.pow(ex123MinN - 1));
        System.out.printf("  Check n = %d: 100n^2 = %s, 2^n = %s%n%n",
                ex123MinN,
                BigInteger.valueOf(100L * ex123MinN * ex123MinN),
                BigInteger.TWO.pow(ex123MinN));

        printProblem11Table();
        runSelfChecks(ex122MaxN, ex123MinN);
        System.out.println("\nAll Chapter 1 assertions passed.");
    }

    private static void printSection12Comparison() {
        // Computer A: 10^10 instructions/sec running insertion sort in 2n^2 instructions
        // Computer B: 10^7 instructions/sec running merge sort in 50n lg n instructions
        double rateA = 1e10;
        double rateB = 1e7;
        double[] sizes = {1e7, 1e8};

        System.out.println("Section 1.2: Computer A (10^10 ops/s, 2n^2) vs Computer B (10^7 ops/s, 50n lg n)");
        for (double n : sizes) {
            double timeA = (2.0 * n * n) / rateA;
            double timeB = (50.0 * n * lg(n)) / rateB;
            System.out.printf(Locale.US,
                    "  n = %.0e -> Computer A: %,.2f s (%.2f h) | Computer B: %,.2f s (%.2f min) | Speedup B/A: %.1fx%n",
                    n, timeA, timeA / 3600.0, timeB, timeB / 60.0, timeA / timeB);
        }
    }

    private static int solveExercise122() {
        // Inequality for n >= 1: 8n^2 < 64n lg n  <=>  n < 8 lg n
        // Note: at n = 1, 8n^2 = 8 > 0 = 64n lg 1, so n = 1 does NOT satisfy strict inequality.
        int maxN = -1;
        for (int n = 2; n <= 1000; n++) {
            if (8.0 * n * n < 64.0 * n * lg(n)) {
                maxN = n;
            }
        }
        return maxN;
    }

    private static int solveExercise123() {
        for (int n = 1; n <= 1000; n++) {
            BigInteger lhs = BigInteger.valueOf(100L).multiply(BigInteger.valueOf(n).pow(2));
            BigInteger rhs = BigInteger.TWO.pow(n);
            if (lhs.compareTo(rhs) < 0) {
                return n;
            }
        }
        throw new IllegalStateException("No crossover found within range");
    }

    private static void printProblem11Table() {
        String[] labels = {"1 sec", "1 min", "1 hour", "1 day", "1 month (30d)", "1 year (365d)", "1 century (100y)"};
        double[] seconds = {1, 60, 3_600, 86_400, 30.0 * 86_400, 365.0 * 86_400, 100.0 * 365.0 * 86_400};

        System.out.println("Problem 1-1: Largest problem size n solvable in time t (1 us/op)");
        System.out.printf("%-12s", "f(n)");
        for (String label : labels) {
            System.out.printf(" | %-16s", label);
        }
        System.out.println();
        System.out.println("-".repeat(12 + labels.length * 19));

        // lg n
        System.out.printf("%-12s", "lg n");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            System.out.printf(" | %-16s", "2^" + formatSci(ops));
        }
        System.out.println();

        // sqrt(n)
        System.out.printf("%-12s", "sqrt(n)");
        for (double s : seconds) {
            BigInteger ops = BigInteger.valueOf(Math.round(s * MICROSECONDS_PER_SECOND));
            BigInteger maxN = ops.multiply(ops);
            System.out.printf(" | %-16s", formatBigSci(maxN));
        }
        System.out.println();

        // n
        System.out.printf("%-12s", "n");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            System.out.printf(" | %-16s", formatSci(ops));
        }
        System.out.println();

        // n lg n
        System.out.printf("%-12s", "n lg n");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            long maxN = solveNLogN(ops);
            System.out.printf(" | %-16s", formatInt(maxN));
        }
        System.out.println();

        // n^2
        System.out.printf("%-12s", "n^2");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            long maxN = BigInteger.valueOf(ops).sqrt().longValueExact();
            System.out.printf(" | %-16s", formatInt(maxN));
        }
        System.out.println();

        // n^3
        System.out.printf("%-12s", "n^3");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            long maxN = floorCubeRoot(ops);
            System.out.printf(" | %-16s", formatInt(maxN));
        }
        System.out.println();

        // 2^n
        System.out.printf("%-12s", "2^n");
        for (double s : seconds) {
            long ops = Math.round(s * MICROSECONDS_PER_SECOND);
            int maxN = (int) Math.floor(lg(ops));
            System.out.printf(" | %-16s", String.valueOf(maxN));
        }
        System.out.println();

        // n!
        System.out.printf("%-12s", "n!");
        for (double s : seconds) {
            BigInteger ops = BigInteger.valueOf(Math.round(s * MICROSECONDS_PER_SECOND));
            int maxN = solveFactorial(ops);
            System.out.printf(" | %-16s", String.valueOf(maxN));
        }
        System.out.println();
    }

    private static long solveNLogN(long limit) {
        long lo = 1;
        long hi = limit; // Since lg(n) >= 1 for n >= 2, n <= limit
        while (lo < hi) {
            long mid = lo + (hi - lo + 1) / 2;
            if (mid * lg(mid) <= limit) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        return lo;
    }

    private static long floorCubeRoot(long x) {
        long est = (long) Math.floor(Math.cbrt(x));
        while (cubeBig(est + 1).compareTo(BigInteger.valueOf(x)) <= 0) {
            est++;
        }
        while (cubeBig(est).compareTo(BigInteger.valueOf(x)) > 0) {
            est--;
        }
        return est;
    }

    private static BigInteger cubeBig(long n) {
        BigInteger b = BigInteger.valueOf(n);
        return b.multiply(b).multiply(b);
    }

    private static int solveFactorial(BigInteger limit) {
        BigInteger fact = BigInteger.ONE;
        int n = 0;
        while (fact.multiply(BigInteger.valueOf(n + 1)).compareTo(limit) <= 0) {
            n++;
            fact = fact.multiply(BigInteger.valueOf(n));
        }
        return n;
    }

    private static double lg(double x) {
        return Math.log(x) / Math.log(2.0);
    }

    private static String formatInt(long n) {
        return String.format(Locale.US, "%,d", n);
    }

    private static String formatSci(long n) {
        if (n < 10_000_000L) {
            return formatInt(n);
        }
        return String.format(Locale.US, "%.3e", (double) n);
    }

    private static String formatBigSci(BigInteger n) {
        BigDecimal d = new BigDecimal(n);
        return String.format(Locale.US, "%.3e", d);
    }

    private static void runSelfChecks(int ex122MaxN, int ex123MinN) {
        assertEquals(43, ex122MaxN, "Exercise 1.2-2 max n");
        assertEquals(15, ex123MinN, "Exercise 1.2-3 min n");

        // Verify Problem 1-1 values for 1 second (10^6 us)
        assertEquals(62_746L, solveNLogN(1_000_000L), "n lg n in 1 sec");
        assertEquals(1_000L, BigInteger.valueOf(1_000_000L).sqrt().longValueExact(), "n^2 in 1 sec");
        assertEquals(100L, floorCubeRoot(1_000_000L), "n^3 in 1 sec");
        assertEquals(19, (int) Math.floor(lg(1_000_000L)), "2^n in 1 sec");
        assertEquals(9, solveFactorial(BigInteger.valueOf(1_000_000L)), "n! in 1 sec");

        // Verify strict bounds for n lg n at 1 sec
        if (62_746L * lg(62_746L) > 1_000_000.0 || 62_747L * lg(62_747L) <= 1_000_000.0) {
            throw new AssertionError("Boundary check failed for n lg n at 1 sec");
        }
    }

    private static void assertEquals(long expected, long actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
