import java.util.concurrent.atomic.AtomicLong;

public class LeakyBucket implements RateLimiter{
    // The maximum capacity of the bucket. Once water reaches this level, further requests are rejected
    private final long threshold;  // final: if value once assigned to variable then it will not update.

    // Time unit for measuring the leak rate, set to once second (1000 ms)
    private final long windowUnit = 1000;

    // Current level of water in the bucket, managed atomically to ensure thread safety
    private final AtomicLong water = new AtomicLong(0); // Atomic long is a utility which makes the variable thread safe because, using CAS (Compare and Swap) to maintain atomicity

    // Timestamp of the last leak calculation, use to determine how much water is left.
    private volatile long lastLeakTimestamp; // volatile ensure that changes made to a variable by one thread are immediately visible to all other thread

    public LeakyBucket(long threshold) {
        this.threshold = threshold;
        this.lastLeakTimestamp = System.currentTimeMillis();
    }


    @Override
    public boolean tryConsume() {
        long currentTime = System.currentTimeMillis();

        // THIS FORMULA TO CALCULATE THE LEAKED AMOUNT IS THE MAIN CRUX OF THE PROBLEM
        // Calculate amount of water that has leaked since the last check
        long leakedAmount = ((currentTime - lastLeakTimestamp) / windowUnit) * threshold;

        // if any water has leaked, reduce the water level accordingly
        if (leakedAmount > 0) {
            water.addAndGet(-leakedAmount);
            lastLeakTimestamp = currentTime;
        }

        // Ensure the water level does not go below zero
        if (water.get() < 0){
            water.set(0);
        }

        // If the bucket is not full, increment the water level and allow the request
        if(water.get() < threshold) {
            water.getAndIncrement();
            return true;
        }

        // If the bucket is full, reject the request;
        return false;
    }
}
