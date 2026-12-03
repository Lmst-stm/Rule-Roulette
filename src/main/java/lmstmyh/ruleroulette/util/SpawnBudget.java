package lmstmyh.ruleroulette.util;

/** Pure per-round entity spawn budget. */
public final class SpawnBudget {

    private final int cap;
    private int used;

    public SpawnBudget(int cap) {
        this.cap = Math.max(0, cap);
    }

    public boolean tryConsume(int amount) {
        if (amount <= 0) {
            return true;
        }
        if (used + amount > cap) {
            return false;
        }
        used += amount;
        return true;
    }

    public void reset() {
        used = 0;
    }

    public int used() {
        return used;
    }

    public int cap() {
        return cap;
    }
}
