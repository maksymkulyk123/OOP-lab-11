package exceptions;

public class TransactionException extends AccountException {
    public TransactionException(String message) {
        super(message);
    }
}
