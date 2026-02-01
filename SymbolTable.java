import java.util.LinkedHashMap;
import java.util.Map;

public class SymbolTable {
    private Map<String, Symbol> table = new LinkedHashMap<>();

    public void add(String name, int line) {
        if (!table.containsKey(name)) {
            table.put(name, new Symbol(name, line));
        }
    }

    public void print() {
        System.out.println("\n=== SYMBOL TABLE ===");
        for (Symbol s : table.values()) {
            System.out.println(s);
        }
    }
}
