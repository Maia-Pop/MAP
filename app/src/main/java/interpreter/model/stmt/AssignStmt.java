package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {   // S2
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(id)) {
            throw new StatementException("variable " + id + " was not declared");
        }
        IValue val = exp.eval(symTable, state.getHeap());
        if (!val.getType().equals(symTable.lookup(id).getType())) {
            throw new StatementException("declared type of variable " + id
                    + " and type of the assigned expression do not match");
        }
        symTable.update(id, val);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id)) {                                                     // the variable must be declared before it is assigned
            throw new TypeCheckException("variable " + id + " is not declared");
        }
        IType typeVar = typeEnv.lookup(id);       // the declared type of the variable
        IType typeExp = exp.typecheck(typeEnv);   // the type of the expression on the right (this also checks the expression)
        if (!typeVar.equals(typeExp)) {           // both must be the same type: int v; v = true is rejected here
            throw new TypeCheckException("assignment " + this + ": the variable has type "
                    + typeVar + ", the expression has type " + typeExp);
        }
        return typeEnv;                           // an assignment declares nothing, so the environment does not change
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }
}
