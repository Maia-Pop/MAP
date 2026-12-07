package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }


    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        display(prg);
        while (prg.isNotCompleted()) {
            prg.oneStep();
            repo.logPrgStateExec(prg);   // the state before the garbage collection
            collectGarbage(prg);
            repo.logPrgStateExec(prg);   // the state after the garbage collection
            display(prg);
        }
    }

    private void collectGarbage(PrgState prg) {
        var roots = GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values());
        prg.getHeap().setContent(
                GarbageCollector.safeGarbageCollector(roots, prg.getHeap().getContent()));
    }

    private void display(PrgState prg) {
        if (displayFlag) {
            System.out.println(prg);
        }
    }
}
