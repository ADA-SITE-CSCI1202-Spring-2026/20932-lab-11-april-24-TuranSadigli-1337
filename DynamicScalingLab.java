public class DynamicScalingLab {

    static class ParallelSumTask implements Runnable {
        private final int taskId;
        private final int start;
        private final int end;
        private final int j;
        private long partialSum = 0;

        public ParallelSumTask(int taskId, int start, int end, int j) {
            this.taskId = taskId;
            this.start = start;
            this.end = end;
            this.j = j;
        }

        @Override
        public void run() {
            for (int i = start; i <= end; i++) {
                partialSum += Math.pow(i, 3) + (i * j);
            }
        }

        public long getPartialSum() {
            return partialSum;
        }
    }


    public static void main(String[] args) throws InterruptedException {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        System.out.println("\nAvailable processors: " + availableProcessors);

        final long TOTAL_ITERATIONS = 100_000_000L;
        double singleThreadTime = 0;
        double multiThreadTime = 0;

        System.out.println("\n" + "=".repeat(50));
        System.out.println("RUN 1: Single Thread Performance");
        System.out.println("=".repeat(50));
        singleThreadTime = measurePerformance(1, TOTAL_ITERATIONS);

        System.out.println("\n" + "=".repeat(50));
        System.out.println("RUN 2: Multi-Thread Performance (" + availableProcessors + " threads)");
        System.out.println("=".repeat(50));
        multiThreadTime = measurePerformance(availableProcessors, TOTAL_ITERATIONS);

        System.out.println("\n" + "=".repeat(50));
        System.out.println("PERFORMANCE ANALYSIS");
        System.out.println("=".repeat(50));
        System.out.printf("Single Thread Time:    %8.2f ms%n", singleThreadTime);
        System.out.printf("Multi Thread Time:     %8.2f ms%n", multiThreadTime);
        System.out.printf("Absolute Improvement:  %8.2f ms%n", singleThreadTime - multiThreadTime);

        double speedup = singleThreadTime / multiThreadTime;
        System.out.printf("Speedup:                %8.2fx%n", speedup);

        double efficiency = (speedup / availableProcessors) * 100;
        System.out.printf("Parallel Efficiency:    %8.1f%%%n", efficiency);

        if (speedup < availableProcessors) {
            double sequentialRatio = 1 - (speedup / availableProcessors);
            System.out.printf("\nNote: %.1f%% of the work appears to be sequential overhead%n",
                    sequentialRatio * 100);
        }
    }

    private static double measurePerformance(int threadCount, long totalIterations)
            throws InterruptedException {

        long iterationsPerThread = totalIterations / threadCount;
        long remainder = totalIterations % threadCount;

        Thread[] threads = new Thread[threadCount];
        ParallelSumTask[] tasks = new ParallelSumTask[threadCount];

        if (threadCount == 1) {
            System.out.print("Warming up JVM... ");
            runWarmup();
            System.out.println("done");
        }

        System.gc();
        try { Thread.sleep(100); } catch (InterruptedException e) {}

        long startTime = System.nanoTime();

        long currentStart = 1;
        for (int i = 0; i < threadCount; i++) {
            long chunkSize = iterationsPerThread + (i < remainder ? 1 : 0);
            long chunkEnd = currentStart + chunkSize - 1;

            tasks[i] = new ParallelSumTask(i, (int)currentStart, (int)chunkEnd, i + 1);
            threads[i] = new Thread(tasks[i]);
            threads[i].start();

            currentStart = chunkEnd + 1;
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long endTime = System.nanoTime();
        double durationMs = (endTime - startTime) / 1_000_000.0;

        long totalSum = 0;
        for (ParallelSumTask task : tasks) {
            totalSum += task.getPartialSum();
        }

        System.out.printf("Threads: %2d | Time: %8.2f ms | Total Sum: %15d%n",
                threadCount, durationMs, totalSum);

        return durationMs;
    }

    private static void runWarmup() {
        long warmupSum = 0;
        for (int i = 1; i <= 1_000_000; i++) {
            warmupSum += Math.pow(i, 2);
        }
    }
}