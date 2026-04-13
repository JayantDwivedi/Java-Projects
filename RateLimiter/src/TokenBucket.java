public class TokenBucket {
    private int numberOfTokenAvailable;
    private int numberOfRequets;
    private long lastRefillTime;
    private long nextRefillTime;
    private int maxBucketSize;
    private int windowSizeForRateLimiterMilliseconds;

    public TokenBucket(int maxBucketSize, int numberOfRequets, int windowSizeForRateLimiterMilliseconds){
        this.maxBucketSize = maxBucketSize;
        this.numberOfRequets = numberOfRequets;
        this.windowSizeForRateLimiterMilliseconds = windowSizeForRateLimiterMilliseconds;
        this.refill();
    }

     public boolean tryConsume(){
        refill();
        if(this.numberOfTokenAvailable > 0) {
            this.numberOfTokenAvailable--;
            return true;
        }
        return false;
    }

    private void refill() {
        if (System.currentTimeMillis() < this.nextRefillTime){
            return;
        }
        this.lastRefillTime = System.currentTimeMillis();
        this.nextRefillTime = this.lastRefillTime + this.windowSizeForRateLimiterMilliseconds;
        this.numberOfTokenAvailable = Math.min(this.maxBucketSize, this.numberOfTokenAvailable + this.numberOfRequets);
        
    }
}