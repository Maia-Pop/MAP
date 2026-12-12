package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public interface IStmt {
    // runs the statement: changes the program state (used while the program is running)
    Optional<PrgState> execute(PrgState state) throws MyException;

    // the type checker: checks the statement BEFORE the program runs and returns the type environment
    // that holds after it (only a declaration adds something to it)
    // temporary: a statement that cannot be checked yet is rejected (removed when all of them can)
    default IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        throw new TypeCheckException(this + " cannot be type checked yet");
    }
}
