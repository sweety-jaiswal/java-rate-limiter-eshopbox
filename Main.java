import java.util.Scanner;

public class Main {
    
     // Simulates multiple threads calling allowRequest() at the same time.
     // Each thread prints true (allowed) or false (rejected) based on whether
     // we are still under the limit N for the current second.
    
    public static boolean checkConcurrency(int limitN, int totalThreads) throws InterruptedException {
        RateLimiter rateLimiter = new RateLimiter(limitN);

        Thread[] threads = new Thread[totalThreads];
        int[] allowedCount = {0};
        int[] rejectedCount = {0};

        // Creating all threads
        for (int i = 0; i < totalThreads; i++) {
            final int requestId = i + 1;

            threads[i] = new Thread(() -> {
                // Returns true if under limit for current second, false if limit would be exceeded
                boolean isAllowed = rateLimiter.allowRequest();

                synchronized (Main.class) {
                    System.out.println("Thread-" + requestId + " -> allowRequest(): " + isAllowed);
                    if (isAllowed) {
                        allowedCount[0]++;
                    } else {
                        rejectedCount[0]++;
                    }
                }
            });
        }

        // Starting all threads almost simultaneously
        for (int i = 0; i < totalThreads; i++) {
            threads[i].start();
        }

        // Waiting for every thread to finish
        for (int i = 0; i < totalThreads; i++) {
            threads[i].join();
        }

        // Printing summary results
        System.out.println("Total Threads = " + totalThreads + ", Limit N = " + limitN);
        System.out.println("Allowed(true)  : " + allowedCount[0]);
        System.out.println("Rejected(false): " + rejectedCount[0]);

        // Verify strictly no more than N calls succeeded
        return allowedCount[0] <= limitN;
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter the rate limit N(max calls per second): ");
        int limitN = scanner.nextInt();

        System.out.println("Enter the number of concurrent threads to test: ");
        int totalThreads = scanner.nextInt();

        checkConcurrency(limitN, totalThreads);
         
        scanner.close();
    }
}
