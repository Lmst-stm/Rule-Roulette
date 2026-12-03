package lmstmyh.ruleroulette.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightedPickerTest {

    @Test
    void sameSeedSamePick() {
        List<String> items = List.of("a", "b", "c");
        for (int seed = 0; seed < 200; seed++) {
            Random first = new Random(seed);
            Random second = new Random(seed);
            Optional<String> a = WeightedPicker.pick(items, s -> 1, first::nextInt);
            Optional<String> b = WeightedPicker.pick(items, s -> 1, second::nextInt);
            assertEquals(a, b, "seed " + seed);
        }
    }

    @Test
    void zeroWeightsReturnEmpty() {
        List<String> items = List.of("a", "b");
        assertTrue(WeightedPicker.pick(items, s -> 0, new Random(1)::nextInt).isEmpty());
        assertTrue(WeightedPicker.pick(List.<String>of(), s -> 1, new Random(1)::nextInt).isEmpty());
    }

    @Test
    void distributionFollowsWeights() {
        List<String> items = List.of("a", "b", "c");
        int[] weights = {1, 2, 7};
        int[] hits = new int[3];
        Random random = new Random(42);
        int draws = 200_000;
        for (int i = 0; i < draws; i++) {
            String picked = WeightedPicker.pick(items,
                    s -> weights[items.indexOf(s)], random::nextInt).orElseThrow();
            hits[items.indexOf(picked)]++;
        }
        for (int i = 0; i < 3; i++) {
            double expected = (double) weights[i] / 10.0;
            double actual = (double) hits[i] / draws;
            assertEquals(expected, actual, 0.01, "item " + items.get(i));
        }
    }
}
