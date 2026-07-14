import java.util.Arrays;

/**
 * BBM204 - Classic Dynamic Programming Problems
 * (Kleinberg-Tardos, Chapter 6)
 *
 *   1) Fibonacci Numbers
 *   2) Weighted Interval Scheduling
 *   3) Knapsack Problem (0/1)
 *   4) Sequence Alignment (Edit Distance with gap penalty)
 *
 * Each problem includes:
 *   - Problem description
 *   - Recurrence relation
 *   - Top-down (memoization) solution where applicable
 *   - Bottom-up (tabulation) solution
 *   - Time / Space complexity
 */
public class DPClassics {

    // =====================================================================
    // 1) FIBONACCI NUMBERS
    // ---------------------------------------------------------------------
    //   F(0) = 0,  F(1) = 1,  F(n) = F(n-1) + F(n-2)
    //
    // Naive recursion: O(2^n)   --> exponential blowup
    // With DP        : O(n) time, O(n) space
    // Space optimized: O(n) time, O(1) space
    // =====================================================================

    /** Top-Down (Memoization). Time O(n), Space O(n). */
    public static long fibTopDown(int n) {
        long[] memo = new long[n + 1];
        Arrays.fill(memo, -1);
        return fibMemo(n, memo);
    }

    private static long fibMemo(int n, long[] memo) {
        if (n <= 1) return n;
        if (memo[n] != -1) return memo[n];
        memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
        return memo[n];
    }

    /** Bottom-Up (Tabulation). Time O(n), Space O(n). */
    public static long fibBottomUp(int n) {
        if (n <= 1) return n;
        long[] dp = new long[n + 1];
        dp[0] = 0;
        dp[1] = 1;
        for (int i = 2; i <= n; i++) {
            dp[i] = dp[i - 1] + dp[i - 2];
        }
        return dp[n];
    }

    /** Bottom-Up Space Optimized. Time O(n), Space O(1). */
    public static long fibOptimized(int n) {
        if (n <= 1) return n;
        long prev2 = 0, prev1 = 1;
        for (int i = 2; i <= n; i++) {
            long curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }


    // =====================================================================
    // 2) WEIGHTED INTERVAL SCHEDULING
    // ---------------------------------------------------------------------
    // Given n jobs each with start s_j, finish f_j and weight (value) v_j.
    // Two jobs are COMPATIBLE if they do not overlap.
    // Find the subset of MUTUALLY COMPATIBLE jobs with MAX total weight.
    //
    // Algorithm (Kleinberg-Tardos):
    //   1. Sort jobs by FINISH time:  f_1 <= f_2 <= ... <= f_n
    //   2. Define p(j) = largest index i < j such that job i is compatible
    //                    with j (i.e., f_i <= s_j); p(j) = 0 if none.
    //   3. Recurrence:
    //          OPT(j) = max( v_j + OPT(p(j)) ,    // include job j
    //                        OPT(j - 1)        )  // skip job j
    //          OPT(0) = 0
    //
    // Time O(n log n)  (sort + binary search for p(j))
    // Space O(n)
    // =====================================================================

    public record Job(int start, int finish, int weight) {}

    public static int weightedIntervalScheduling(Job[] jobsInput) {
        int n = jobsInput.length;
        if (n == 0) return 0;

        // 1) Sort by finish time
        Job[] jobs = jobsInput.clone();
        Arrays.sort(jobs, (a, b) -> Integer.compare(a.finish, b.finish));

        // 2) Compute p(j) for each j using binary search
        // p[j] = index (1-based) of latest job that finishes <= jobs[j-1].start
        //        0 if no such job.
        int[] p = new int[n + 1];
        for (int j = 1; j <= n; j++) {
            p[j] = computeP(jobs, j);
        }

        // 3) Bottom-up DP
        // M[j] = OPT value considering first j jobs (1-indexed)
        int[] M = new int[n + 1];
        M[0] = 0;
        for (int j = 1; j <= n; j++) {
            int include = jobs[j - 1].weight + M[p[j]];
            int exclude = M[j - 1];
            M[j] = Math.max(include, exclude);
        }
        return M[n];
    }

    /**
     * Returns largest i < j such that jobs[i-1].finish <= jobs[j-1].start.
     * Returns 0 if none. Uses binary search since jobs sorted by finish.
     */
    private static int computeP(Job[] jobs, int j) {
        int target = jobs[j - 1].start;
        int lo = 1, hi = j - 1, ans = 0;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (jobs[mid - 1].finish <= target) {
                ans = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return ans;
    }


    // =====================================================================
    // 3) KNAPSACK PROBLEM (0/1)
    // ---------------------------------------------------------------------
    // n items with weight w_i and value v_i, knapsack of capacity W.
    // Choose subset of items maximizing total value, subject to total
    // weight <= W. Each item used at most once (0 or 1).
    //
    // Recurrence:
    //   OPT(i, w) = OPT(i-1, w)                                if w_i > w
    //             = max( OPT(i-1, w),
    //                    v_i + OPT(i-1, w - w_i) )             otherwise
    //   OPT(0, w) = 0  for all w
    //
    // Time  O(n * W)
    // Space O(n * W)  -- can be reduced to O(W) (see knapsack01_1D)
    // =====================================================================

    /** Bottom-Up 2D table. */
    public static int knapsack01(int[] weight, int[] value, int W) {
        int n = weight.length;
        int[][] dp = new int[n + 1][W + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= W; w++) {
                dp[i][w] = dp[i - 1][w];                         // skip item i
                if (weight[i - 1] <= w) {                        // take item i
                    int taken = dp[i - 1][w - weight[i - 1]] + value[i - 1];
                    if (taken > dp[i][w]) dp[i][w] = taken;
                }
            }
        }
        return dp[n][W];
    }

    /** Bottom-Up Space Optimized 1D table. Time O(n*W), Space O(W). */
    public static int knapsack01_1D(int[] weight, int[] value, int W) {
        int n = weight.length;
        int[] dp = new int[W + 1];

        for (int i = 0; i < n; i++) {
            // IMPORTANT: iterate w from W down to weight[i]
            // so that dp[w - weight[i]] still refers to the previous row.
            for (int w = W; w >= weight[i]; w--) {
                dp[w] = Math.max(dp[w], dp[w - weight[i]] + value[i]);
            }
        }
        return dp[W];
    }

    /** Top-Down (Memoization) version. */
    public static int knapsack01TopDown(int[] weight, int[] value, int W) {
        int n = weight.length;
        int[][] memo = new int[n + 1][W + 1];
        for (int[] row : memo) Arrays.fill(row, -1);
        return knapHelper(n, W, weight, value, memo);
    }

    private static int knapHelper(int i, int w, int[] wt, int[] v, int[][] memo) {
        if (i == 0 || w == 0) return 0;
        if (memo[i][w] != -1) return memo[i][w];

        int skip = knapHelper(i - 1, w, wt, v, memo);
        int take = 0;
        if (wt[i - 1] <= w) {
            take = v[i - 1] + knapHelper(i - 1, w - wt[i - 1], wt, v, memo);
        }
        return memo[i][w] = Math.max(skip, take);
    }


    // =====================================================================
    // 4) SEQUENCE ALIGNMENT (Edit Distance with Gap Penalty)
    // ---------------------------------------------------------------------
    // Given two strings X = x_1..x_m and Y = y_1..y_n, find the alignment
    // (matching of characters, possibly with gaps) of MINIMUM cost where:
    //   - Gap penalty:        delta  (skipping a char in either string)
    //   - Mismatch penalty:   alpha[x_i][y_j]  (matching different chars)
    //   - Match (x_i == y_j): 0  (or alpha[x][x] = 0)
    //
    // Recurrence (Needleman-Wunsch style):
    //   OPT(i, j) = min( alpha(x_i, y_j) + OPT(i-1, j-1),    // match/mismatch
    //                    delta            + OPT(i-1, j),     // gap in Y
    //                    delta            + OPT(i, j-1) )    // gap in X
    //
    // Base cases:
    //   OPT(i, 0) = i * delta    (align first i chars of X with all gaps)
    //   OPT(0, j) = j * delta
    //
    // Time  O(m * n)
    // Space O(m * n)  -- can be reduced to O(min(m, n)) by Hirschberg's algorithm.
    // =====================================================================

    /**
     * Sequence alignment with uniform mismatch cost.
     * @param x, y strings to align
     * @param delta gap penalty (>= 0)
     * @param mismatchCost cost when x[i] != y[j] (>= 0); match cost is 0
     * @return minimum total alignment cost
     */
    public static int sequenceAlignment(String x, String y, int delta, int mismatchCost) {
        int m = x.length(), n = y.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases: aligning prefix with empty string -> all gaps
        for (int i = 0; i <= m; i++) dp[i][0] = i * delta;
        for (int j = 0; j <= n; j++) dp[0][j] = j * delta;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int cost = (x.charAt(i - 1) == y.charAt(j - 1)) ? 0 : mismatchCost;
                int matchOrMis = dp[i - 1][j - 1] + cost;
                int gapInY     = dp[i - 1][j]     + delta;
                int gapInX     = dp[i]    [j - 1] + delta;
                dp[i][j] = Math.min(matchOrMis, Math.min(gapInY, gapInX));
            }
        }
        return dp[m][n];
    }

    /** Classic edit distance: insert/delete/replace each cost 1. */
    public static int editDistance(String x, String y) {
        return sequenceAlignment(x, y, 1, 1);
    }


    // =====================================================================
    //                              TEST DRIVER
    // =====================================================================
    public static void main(String[] args) {
        System.out.println("===== 1) FIBONACCI =====");
        for (int n : new int[]{0, 1, 10, 20, 30}) {
            System.out.printf("F(%d) = %d  (top=%d, bot=%d, opt=%d)%n",
                    n, fibBottomUp(n),
                    fibTopDown(n), fibBottomUp(n), fibOptimized(n));
        }

        System.out.println("\n===== 2) WEIGHTED INTERVAL SCHEDULING =====");
        // Example from K-T: jobs with (start, finish, weight)
        Job[] jobs = {
                new Job(1, 4, 3),
                new Job(3, 5, 1),
                new Job(0, 6, 2),
                new Job(4, 7, 4),
                new Job(3, 8, 5),
                new Job(5, 9, 2),
                new Job(6, 10, 4),
                new Job(8, 11, 1)
        };
        System.out.println("Max weight = " + weightedIntervalScheduling(jobs));
        // Expected: pick jobs (1,4,3), (4,7,4), (8,11,1) OR (3,8,5)+(8,11,1) etc.
        // Optimal = 3 + 4 + 1 = 8  (or similar) - verify with trace

        System.out.println("\n===== 3) KNAPSACK 0/1 =====");
        int[] w = {2, 3, 4, 5};
        int[] v = {3, 4, 5, 6};
        int W = 5;
        System.out.printf("W=%d  -> 2D=%d, 1D=%d, TopDown=%d  (expected 7)%n",
                W, knapsack01(w, v, W), knapsack01_1D(w, v, W),
                knapsack01TopDown(w, v, W));
        W = 8;
        System.out.printf("W=%d  -> 2D=%d, 1D=%d, TopDown=%d  (expected 10)%n",
                W, knapsack01(w, v, W), knapsack01_1D(w, v, W),
                knapsack01TopDown(w, v, W));

        System.out.println("\n===== 4) SEQUENCE ALIGNMENT =====");
        // Edit distance examples
        System.out.printf("editDistance(\"kitten\", \"sitting\") = %d  (expected 3)%n",
                editDistance("kitten", "sitting"));
        System.out.printf("editDistance(\"horse\", \"ros\")     = %d  (expected 3)%n",
                editDistance("horse", "ros"));
        // Custom delta / mismatch
        System.out.printf("seqAlign(\"AGGCT\", \"AGCT\", delta=2, mis=1) = %d%n",
                sequenceAlignment("AGGCT", "AGCT", 2, 1));
    }
}
