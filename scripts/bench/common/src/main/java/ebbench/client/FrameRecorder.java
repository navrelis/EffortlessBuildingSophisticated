package ebbench.client;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** Frame times (ms) of the client render loop while it is recording. */
final class FrameRecorder {
    private double[] frames = new double[4096];
    private int n;
    private volatile boolean recording;

    void start() {
        n = 0;
        recording = true;
    }

    void stop() {
        recording = false;
    }

    /** Client thread, once per frame. */
    void frame(double ms) {
        if (!recording) return;
        if (n == frames.length) frames = Arrays.copyOf(frames, n * 2);
        frames[n++] = ms;
    }

    Map<String, Object> stats() {
        Map<String, Object> m = new LinkedHashMap<>();
        double[] f = Arrays.copyOf(frames, n);
        double total = Arrays.stream(f).sum();
        Arrays.sort(f);
        m.put("frames", n);
        m.put("seconds", total / 1000);
        m.put("fps", n == 0 ? 0 : n / (total / 1000));
        m.put("p50Ms", pct(f, 0.50));
        m.put("p95Ms", pct(f, 0.95));
        m.put("p99Ms", pct(f, 0.99));
        m.put("maxMs", n == 0 ? 0 : f[n - 1]);
        return m;
    }

    private static double pct(double[] sorted, double p) {
        if (sorted.length == 0) return 0;
        return sorted[Math.min(sorted.length - 1, (int) Math.ceil(p * sorted.length) - 1)];
    }
}
