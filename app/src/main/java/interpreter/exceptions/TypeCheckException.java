package interpreter.exceptions;

// thrown by the type checker, before the program runs, when the program is not well typed
public class TypeCheckException extends MyException {
    public TypeCheckException(String message) {
        super(message);
    }
}
