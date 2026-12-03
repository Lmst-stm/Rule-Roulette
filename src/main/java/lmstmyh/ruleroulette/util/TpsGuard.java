package lmstmyh.ruleroulette.util;

/** Pure TPS guard: trips after the server stays above the threshold for N samples. */
public final class TpsGuard {

    private final double threshold;
    private final int tripSamples;
    private int overSamples;

    public TpsGuard(double threshold, int tripSamples) {
        this.threshold = threshold;
        this.tripSamples = Math.max(1, tripSamples);
    }

    /** Feed one sample (MSPT). Returns true when the guard should trip. */
    public boolean sample(double mspt) {
        if (mspt > threshold) {
            overSamples++;
        } else if (overSamples > 0) {
            overSamples--;
        }
        return overSamples >= tripSamples;
    }

    public void reset() {
        overSamples = 0;
    }

    public int overSamples() {
        return overSamples;
    }
}
