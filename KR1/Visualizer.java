package ru.sorting;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.function.Consumer;

public final class Visualizer {
    private Visualizer() {}

    public static void bubble(int[] a, Consumer<int[]> frame) {
        frame.accept(a.clone());
        for (int end = a.length - 1; end > 0; end--) {
            for (int i = 0; i < end; i++) {
                if (a[i] > a[i + 1]) {
                    swap(a, i, i + 1);
                    frame.accept(a.clone());
                }
            }
        }
    }

    public static void quick(int[] a, Consumer<int[]> frame) {
        frame.accept(a.clone());
        partition(a, 0, a.length - 1, frame);
    }

    private static void partition(int[] a, int lo, int hi, Consumer<int[]> frame) {
        if (lo >= hi) {
            return;
        }
        int pivot = a[hi];
        int boundary = lo;
        for (int i = lo; i < hi; i++) {
            if (a[i] < pivot) {
                swap(a, boundary++, i);
                frame.accept(a.clone());
            }
        }
        swap(a, boundary, hi);
        frame.accept(a.clone());
        partition(a, lo, boundary - 1, frame);
        partition(a, boundary + 1, hi, frame);
    }

    public static void merge(int[] a, Consumer<int[]> frame) {
        frame.accept(a.clone());
        mergeRange(a, new int[a.length], 0, a.length, frame);
    }

    private static void mergeRange(int[] a, int[] buffer, int lo, int hi, Consumer<int[]> frame) {
        if (hi - lo < 2) {
            return;
        }
        int middle = lo + (hi - lo) / 2;
        mergeRange(a, buffer, lo, middle, frame);
        mergeRange(a, buffer, middle, hi, frame);
        int left = lo;
        int right = middle;
        for (int i = lo; i < hi; i++) {
            if (left < middle && (right == hi || a[left] <= a[right])) {
                buffer[i] = a[left++];
            } else {
                buffer[i] = a[right++];
            }
        }
        System.arraycopy(buffer, lo, a, lo, hi - lo);
        frame.accept(a.clone());
    }

    private static void swap(int[] a, int i, int j) {
        int value = a[i];
        a[i] = a[j];
        a[j] = value;
    }

    public static void main(String[] args) {
        run(args, System.out);
    }

    static void run(String[] args, PrintStream out) {
        if (args.length == 0) {
            out.println("Usage: java -jar app.jar <bubble|quick|merge> [--animate] <integers>");
            return;
        }
        boolean animate = args.length > 1 && args[1].equals("--animate");
        int start = animate ? 2 : 1;
        if (args.length <= start || args.length - start > 24) {
            throw new IllegalArgumentException("Expected 1 to 24 integers");
        }
        int[] values = Arrays.stream(args, start, args.length).mapToInt(Integer::parseInt).toArray();
        Consumer<int[]> frame = snapshot -> {
            if (animate) {
                out.print("\033[H\033[2J");
            }
            out.println("FRAME " + Arrays.toString(snapshot));
            if (animate) {
                long minimum = Arrays.stream(snapshot).min().orElseThrow();
                long maximum = Arrays.stream(snapshot).max().orElseThrow();
                long range = Math.max(1, maximum - minimum);
                for (int value : snapshot) {
                    int width = 1 + (int) (24 * (value - minimum) / range);
                    out.printf("%11d %s%n", value, "#".repeat(width));
                }
                out.flush();
                try {
                    Thread.sleep(200);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Animation interrupted", error);
                }
            }
        };
        switch (args[0]) {
            case "bubble" -> bubble(values, frame);
            case "quick" -> quick(values, frame);
            case "merge" -> merge(values, frame);
            default -> throw new IllegalArgumentException("Unknown algorithm: " + args[0]);
        }
        out.println("SORTED " + Arrays.toString(values));
    }
}
