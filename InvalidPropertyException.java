public class InvalidPropertyException extends Exception {
    private String errorCode;

    public InvalidPropertyException(String message) {
        super(message);
        this.errorCode = "PROP_ERR";
    }

    public InvalidPropertyException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() {
        return "[" + errorCode + "] " + getMessage();
    }
}
