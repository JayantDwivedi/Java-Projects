//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {

        TokenBucket tokenBucket = new TokenBucket(TokenBucketConstants.maxBucketSize, TokenBucketConstants.numberOfRequest, TokenBucketConstants.windowSizeForRateLimiterMilliSeconds);

        LeakyBucket leakyBucket = new LeakyBucket(5);

        int numberOfConsumed = 0;
        long startTime = System.currentTimeMillis();

        while ((System.currentTimeMillis() - startTime) < 10 * 1000 && numberOfConsumed < 11){
            boolean consumeSuccess = tokenBucket.tryConsume();
            IO.println("try consume = " + consumeSuccess);

            if(consumeSuccess) {
                numberOfConsumed++;
            }

            long endTime = System.currentTimeMillis();
            long timeInMs = endTime - startTime;

            IO.println("number of consumed request "  + numberOfConsumed);
            IO.println("time taken "  + timeInMs);
            IO.println("number of request per window "  + (numberOfConsumed + TokenBucketConstants.windowSizeForRateLimiterMilliSeconds));
            IO.println("number of request expected "  + TokenBucketConstants.numberOfRequest);
            IO.println("==================================================");
            if(!consumeSuccess) break;
    }
}
