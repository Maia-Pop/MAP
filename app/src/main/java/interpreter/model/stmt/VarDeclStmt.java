package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt {   // S3
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (symTable.isDefined(name)) {
            throw new StatementException("variable " + name + " is already declared");
        }
        symTable.put(name, type.defaultValue());
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (typeEnv.isDefined(name)) {                                                        // a variable can be declared only once
            throw new TypeCheckException("variable " + name + " is already declared");
        }
        typeEnv.put(name, type);   // from now on the program knows this variable and its type
        return typeEnv;            // the only statement that changes the environment: it returns it with the new variable
    }

    @Override
    public String toString() {
        return type + " " + name;
    }
}
