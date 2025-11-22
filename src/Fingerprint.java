public class Fingerprint {
    private static final int FUZ_FACTOR = 2;

    public static long hash(int p1, int p2, int p3, int p4) {
        return (p4 - (p4 % FUZ_FACTOR)) * 100000000L
                + (p3 - (p3 % FUZ_FACTOR)) * 100000L
                + (p2 - (p2 % FUZ_FACTOR)) * 100L
                + (p1 - (p1 % FUZ_FACTOR));
    }

    public static long[] generateHashes(int[][] peaks) {
        int numChunks = peaks.length;
        long[] hashes = new long[numChunks];
        for (int t = 0; t < numChunks; t++) {
            hashes[t] = hash(peaks[t][0], peaks[t][1], peaks[t][2], peaks[t][3]);
        }
        return hashes;
    }
}
