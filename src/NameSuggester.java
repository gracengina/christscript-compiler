import java.util.List;

/** "Did you mean ...?" hints for names that fail to resolve. */
public final class NameSuggester {
    private NameSuggester() {}

    public static String hint(String wrong, List<String> candidates) {
        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String candidate : candidates) {
            int d = wrong.equalsIgnoreCase(candidate) ? 0 : distance(wrong, candidate);
            if (d < bestDistance) {
                best = candidate;
                bestDistance = d;
            }
        }
        // Allow one edit for short names and two for longer ones.
        int limit = wrong.length() <= 4 ? 1 : 2;
        if (best == null || bestDistance > limit || bestDistance >= wrong.length()) return "";
        return " (did you mean '" + best + "'?)";
    }

    /** Edit distance counting insert, delete, replace and swap of neighbours. */
    static int distance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2)
                        && a.charAt(i - 2) == b.charAt(j - 1)) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
            }
        }
        return d[a.length()][b.length()];
    }
}
