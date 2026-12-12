package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record NopStmt() implements IStmt {   // S6
    @Override
    public Optional<PrgState> execute(PrgState state) {
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) {
        return typeEnv;   // nop does nothing, so there is nothing to check and nothing changes
    }

    @Override
    public String toString() {
        return "nop";
    }
}
