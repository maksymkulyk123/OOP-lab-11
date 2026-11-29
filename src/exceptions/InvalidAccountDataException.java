package exceptions;

public class InvalidAccountDataException extends AccountException {
    public InvalidAccountDataException(String message) {
        super(message);
    }
}
