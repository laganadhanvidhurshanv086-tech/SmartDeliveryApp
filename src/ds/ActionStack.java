package ds;

import model.DispatchAction;
import java.util.ArrayList;
import java.util.List;

public class ActionStack {
    private List<DispatchAction> stack;

    public ActionStack() {
        this.stack = new ArrayList<>();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public int size() {
        return stack.size();
    }

    public void push(DispatchAction action) {
        stack.add(action);
    }

    public DispatchAction pop() {
        if (isEmpty()) return null;
        return stack.remove(stack.size() - 1);
    }

    public DispatchAction peek() {
        if (isEmpty()) return null;
        return stack.get(stack.size() - 1);
    }
}