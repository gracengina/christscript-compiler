import java.util.*;

public class SymbolTable {
    public static final class Symbol {
        public final String name;
        public final String type;
        public final int scopeId;
        public final int bindingId;
        public final String irName;

        private Symbol(String name, String type, int scopeId, int bindingId) {
            this.name = name;
            this.type = type;
            this.scopeId = scopeId;
            this.bindingId = bindingId;
            this.irName = name + "$" + scopeId + "$" + bindingId;
        }
    }

    public final Map<String, String> globals = new LinkedHashMap<>();
    public final Map<String, Symbol> localBindings = new LinkedHashMap<>();
    private final Deque<Map<String, Symbol>> scopes = new ArrayDeque<>();
    private int scopeCounter = 0;
    private int bindingCounter = 0;

    public boolean defineGlobal(String name, String kind) {
        if (globals.containsKey(name)) return false;
        globals.put(name, kind);
        return true;
    }

    public String lookupGlobal(String name) {
        return globals.get(name);
    }

    public List<String> globalsOfKind(String kind) {
        List<String> names = new ArrayList<>();
        globals.forEach((name, k) -> { if (k.equals(kind)) names.add(name); });
        return names;
    }

    public List<String> visibleVariables() {
        List<String> names = new ArrayList<>();
        scopes.forEach(scope -> names.addAll(scope.keySet()));
        return names;
    }

    public void enterScope() {
        scopes.push(new LinkedHashMap<>());
        scopeCounter++;
    }

    public void exitScope() {
        scopes.pop();
    }

    public Symbol defineLocalBinding(String name, String type) {
        Map<String, Symbol> current = scopes.peek();
        if (globals.containsKey(name)) {
            Symbol invalid = new Symbol(name, type, scopeCounter, ++bindingCounter);
            current.put(name, invalid);
            localBindings.put(invalid.irName, invalid);
            return null;
        }
        if (current.containsKey(name)) return null;
        Symbol symbol = new Symbol(name, type, scopeCounter, ++bindingCounter);
        current.put(name, symbol);
        localBindings.put(symbol.irName, symbol);
        return symbol;
    }

    public boolean defineLocal(String name, String type) {
        return defineLocalBinding(name, type) != null;
    }

    public String lookupLocal(String name) {
        Symbol symbol = lookupLocalSymbol(name);
        return symbol == null ? null : symbol.type;
    }

    public Symbol lookupLocalSymbol(String name) {
        for (Map<String, Symbol> scope : scopes) {
            if (scope.containsKey(name)) return scope.get(name);
        }
        return null;
    }
}