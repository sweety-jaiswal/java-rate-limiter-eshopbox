# Thread-Safe Rate Limiter (Java)

## Overview:
This project implements a thread-safe 'RateLimiter' in Java that allows at most N API calls per second. It uses the Sliding Window Log approach to track the timestamps of recent requests and decide whether a new request should be allowed or blocked.



## How I Made It Safe for Many Threads Calling at Once:

1. Preventing Race Conditions with 'ReentrantLock':
   When many threads call `allowRequest()` at the exact same time, two threads could check the request count simultaneously, both see that a spot is free, and both proceed—causing more than `N` calls to pass. To prevent this, I wrapped the check-and-update logic inside a `ReentrantLock`. This ensures only **one thread at a time** can read or update the timestamp queue.

2. Safe Time Measurement with System.nanoTime():
   I used System.nanoTime() instead of System.currentTimeMillis() because nanoTime() always moves forward steadily and is not affected by system clock changes. By recording the timestamp inside the lock, the timestamps stay in exact chronological order.

3. Sliding Window Instead of Fixed Window:
   Instead of resetting a counter at every clock second (which could allow N calls at 0.99s and N more at 1.01s, causing 2N calls in a 1-second span), the limiter removes timestamps older than 1 second from the current moment (currentTime - 1 second). This guarantees that no 1-second period ever exceeds N calls.



## Things I Was Unsure About/Trade-offs:

1. Dropping vs Waiting for Requests: Currently, allowRequest() immediately returns 'false' when the limit is reached. In a real system, I wasn't sure whether failed requests should be dropped, retried later by the caller, or put into a waiting queue.

2. Performance at Very High Scale: Using a single ReentrantLock is clean, safe, and fast for normal rate limits. However, if N were extremely large (thousands of requests per millisecond), threads waiting on one lock could slow down the execution.