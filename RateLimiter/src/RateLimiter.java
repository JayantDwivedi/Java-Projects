public interface RateLimiter {
    boolean tryConsume();
}