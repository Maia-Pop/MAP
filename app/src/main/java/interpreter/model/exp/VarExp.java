package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record VarExp(String id) implements IExp {   // E2
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if (!symTable.isDefined(id)) {
            throw new ExpressionException("variable " + id + " is not defined");
        }
        return symTable.lookup(id);
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id)) {                                                // was the variable declared before this point?
            throw new TypeCheckException("variable " + id + " is not declared");     // no: the program is rejected
        }
        return typeEnv.lookup(id);                                                   // yes: its type is the declared type
    }

    @Override
    public String toString() {
        return id;
    }
}
