
package com.example.gomoku.performance;

import android.os.Debug;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;

import java.util.Arrays;
import java.util.Locale;

public class PerformanceMonitor
        implements Choreographer.FrameCallback {

    private static final String TAG = "TOMOKU_PERF";

    private static final int BUCKET_COUNT = 2501;
    private static final long BUCKET_SIZE_NS = 100_000L;

    private final int[] frameHistogram =
            new int[BUCKET_COUNT];

    private boolean running;

    private long startTime;
    private long startCpuTime;
    private long lastFrameTime;

    private long frameTimeSumNanos;
    private long maxFrameTimeNanos;

    private int frameCount;

    public static class Result {

        public double durationSeconds;
        public double averageFps;
        public double averageFrameTimeMs;
        public double p95FrameTimeMs;
        public double maxFrameTimeMs;
        public double memoryMb;
        public double cpuPercent;

        @Override
        public String toString() {

            return String.format(
                    Locale.US,
                    "\n===== TOMOKU PERFORMANCE =====\n" +
                            "Duration: %.2f sec\n" +
                            "Average FPS: %.2f\n" +
                            "Average frame: %.2f ms\n" +
                            "P95 frame: %.2f ms\n" +
                            "Max frame: %.2f ms\n" +
                            "RAM (PSS): %.2f MB\n" +
                            "CPU: %.2f%%\n" +
                            "==============================",

                    durationSeconds,
                    averageFps,
                    averageFrameTimeMs,
                    p95FrameTimeMs,
                    maxFrameTimeMs,
                    memoryMb,
                    cpuPercent
            );
        }
    }

    // START

    public void start() {

        if (running) return;

        Arrays.fill(frameHistogram, 0);

        frameCount = 0;
        frameTimeSumNanos = 0;
        maxFrameTimeNanos = 0;
        lastFrameTime = 0;

        startTime = SystemClock.elapsedRealtime();
        startCpuTime = Process.getElapsedCpuTime();

        running = true;

        Choreographer.getInstance()
                .postFrameCallback(this);

        Log.i(TAG, "Performance monitoring STARTED");
    }

    // FRAME CALLBACK

    @Override
    public void doFrame(long frameTimeNanos) {

        if (!running) return;

        if (lastFrameTime != 0) {

            long delta = frameTimeNanos - lastFrameTime;

            if (delta > 0 && delta <= 250_000_000L) {

                frameCount++;

                frameTimeSumNanos += delta;

                maxFrameTimeNanos = Math.max(
                        maxFrameTimeNanos,
                        delta
                );

                int bucket = (int) (
                        delta / BUCKET_SIZE_NS
                );

                bucket = Math.min(
                        bucket,
                        BUCKET_COUNT - 1
                );

                frameHistogram[bucket]++;
            }
        }

        lastFrameTime = frameTimeNanos;

        if (running) {

            Choreographer.getInstance()
                    .postFrameCallback(this);
        }
    }

    // STOP AND RESULTS

    public Result stop() {

        if (!running) return null;

        running = false;

        Choreographer.getInstance()
                .removeFrameCallback(this);

        long elapsedMs =
                SystemClock.elapsedRealtime() - startTime;

        long cpuMs =
                Process.getElapsedCpuTime() - startCpuTime;

        Result result = new Result();

        result.durationSeconds =
                elapsedMs / 1000.0;

        result.averageFps =
                elapsedMs > 0
                        ? frameCount * 1000.0 / elapsedMs
                        : 0;

        if (frameCount > 0) {

            result.averageFrameTimeMs =
                    frameTimeSumNanos
                            / (double) frameCount
                            / 1_000_000.0;

            result.maxFrameTimeMs =
                    maxFrameTimeNanos / 1_000_000.0;

            int target = (int) Math.ceil(
                    frameCount * 0.95
            );

            int accumulated = 0;

            for (int i = 0; i < BUCKET_COUNT; i++) {

                accumulated += frameHistogram[i];

                if (accumulated >= target) {

                    result.p95FrameTimeMs =
                            (i + 0.5) / 10.0;

                    break;
                }
            }
        }

        // MEMORY

        Debug.MemoryInfo memoryInfo =
                new Debug.MemoryInfo();

        Debug.getMemoryInfo(memoryInfo);

        result.memoryMb =
                memoryInfo.getTotalPss() / 1024.0;

        // CPU

        result.cpuPercent =
                elapsedMs > 0
                        ? cpuMs * 100.0 / elapsedMs
                        : 0;

        Log.i(TAG, result.toString());

        return result;
    }
}
