package api;

/**
 * The shop could not be reached, or its server was temporarily down: a connection error, a timeout,
 * or status 502, 503 or 504. It is a problem of the environment, not a wrong answer of the application,
 * so it is the only failure that RetryOnConnectionError repeats.
 */
public class ApiUnavailableException extends RuntimeException {

    public ApiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
