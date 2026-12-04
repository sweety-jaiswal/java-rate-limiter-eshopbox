import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

// Thread-safe rate limiter using the Sliding Window Log algorithm.
// Stores request timestamps in a queue protected by a ReentrantLock
// to ensure no more than N calls succeed in any rolling 1-second window.

public class RateLimiter {

    private static final long ONE_SECOND_IN_NANOS = TimeUnit.SECONDS.toNanos(1);

    private final int maxRequestsPerSecond;
    private final Deque<Long> requestTimestamps;
    private final ReentrantLock lock;

    public RateLimiter(int maxRequestsPerSecond) {
        if (maxRequestsPerSecond <= 0) {
            throw new IllegalArgumentException("Rate limit N must be greater than 0");
        }
        this.maxRequestsPerSecond = maxRequestsPerSecond;
        this.requestTimestamps = new ArrayDeque<>(maxRequestsPerSecond);
        this.lock = new ReentrantLock();
    }

    public boolean allowRequest() {
        lock.lock();
        try {
            long currentTime = System.nanoTime();
            long windowStartTime = currentTime - ONE_SECOND_IN_NANOS;

            // Remove timestamps older than 1 second from the current time
            while (!requestTimestamps.isEmpty() && requestTimestamps.peekFirst() <= windowStartTime) {
                requestTimestamps.pollFirst();
            }

            // Allow the request if we are still under the limit N
            if (requestTimestamps.size() < maxRequestsPerSecond) {
                requestTimestamps.addLast(currentTime);
                return true;
            }
            return false;
        } 
        finally {
            lock.unlock();
        }
    }
}