package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;

import java.util.Optional;

public record PrintStmt(IExp exp) implements IStmt {   // S4
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        state.getOut().add(exp.eval(state.getSymTable(), state.getHeap()));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        exp.typecheck(typeEnv);   // only checks that the expression is well typed; a value of any type can be printed
        return typeEnv;           // print declares nothing, so the environment does not change
    }

    @Override
    public String toString() {
        return "print(" + exp + ")";
    }
}
