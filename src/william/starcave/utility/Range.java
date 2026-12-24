package william.starcave.utility;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

public class Range implements Iterable<Integer> { // Why did I make this? It's cool, but useless
    private final Iterator<Integer> iterator;
    private Range(int lower, int upper, int step) {
        this.iterator = new RangeIterator(lower, upper, step);
    }

    @Contract(value = "_, _, _ -> new", pure = true)
    public static @NotNull Range range(int lower, int upper, int step) {
        return new Range(lower, upper, step);
    }

    @Contract(value = "_, _ -> new", pure = true)
    public static @NotNull Range range(int lower, int upper) {
        return range(lower, upper, 1);
    }

    @Contract(value = "_ -> new", pure = true)
    public static @NotNull Range range(int upper) {
        return range(0, upper, 1);
    }

    @Override
    public @NotNull Iterator<Integer> iterator() {
        return iterator;
    }

    private static class RangeIterator implements Iterator<Integer> {
        private final int upper;
        private final int step;
        private int position;
        public RangeIterator(int lower, int upper, int step) {
            this.upper = upper;
            this.step = step;
            this.position = lower;
        }

        @Override
        public boolean hasNext() {
            return position < upper;
        }

        @Override
        public Integer next() {
            int ret = position;
            position += step;
            return position;
        }
    }
}
