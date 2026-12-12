package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public interface IExp {
    // runs the expression and computes its VALUE (used while the program is running)
    IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException;

    // the type checker: computes only the TYPE of the expression, before the program runs;
    // typeEnv maps every variable declared so far to its declared type
    IType typecheck(IDictionary<String, IType> typeEnv) throws MyException;
}
