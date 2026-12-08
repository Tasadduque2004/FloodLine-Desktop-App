package floodline.exception;

public class NoSafeRouteException extends Exception {
    public NoSafeRouteException(String message) { super(message); }
    public NoSafeRouteException(String message, Throwable cause) { super(message, cause); }
}