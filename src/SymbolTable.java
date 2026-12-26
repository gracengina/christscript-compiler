import java.util.*;

public class SymbolTable {
    public final Map<String, String> globals = new LinkedHashMap<>();
    private final Deque<Map< String, String >> scopes = new ArrayDeque<>();
    public boolean defineGlobal(String name, String kind) {
        if (globals.containsKey(name)) return false;
        globals.put(name, kind);
        return true;
    }

    public String lookupGlobal(String name) {
        return globals.get(name);
    }

    public void enterScope() {
        scopes.push(new LinkedHashMap<>());
    }

    public void exitScope() {
        if (!scopes.isEmpty()) scopes.pop();
    }

    public boolean defineLocal(String name, String type) {
        if (globals.containsKey(name)) return false; // cannot shadow globals
        Map<String, String> current = scopes.peek();
        if (current.containsKey(name)) return false; // duplicate in same scope
        current.put(name, type);
        return true;
    }

    public String lookupLocal(String name) {
        for (Map<String, String> scope : scopes) {
            if (scope.containsKey(name)) return scope.get(name);
        }
        return null;
    }
}