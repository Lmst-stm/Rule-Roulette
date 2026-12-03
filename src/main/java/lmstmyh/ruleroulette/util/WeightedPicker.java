package lmstmyh.ruleroulette.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * Pure weighted picker. No Minecraft types, so it is unit-testable on the JVM.
 */
public final class WeightedPicker {

    /** Minimal RNG surface so tests can pass java.util.Random without MC types. */
    @FunctionalInterface
    public interface IntRandom {
        int nextInt(int bound);
    }

    private WeightedPicker() {
    }

    public static <T> Optional<T> pick(Collection<T> items, ToIntFunction<T> weigher, IntRandom random) {
        List<T> list = new ArrayList<>(items);
        int total = 0;
        for (T item : list) {
            total += Math.max(0, weigher.applyAsInt(item));
        }
        if (total <= 0) {
            return Optional.empty();
        }
        int roll = random.nextInt(total);
        for (T item : list) {
            roll -= Math.max(0, weigher.applyAsInt(item));
            if (roll < 0) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
