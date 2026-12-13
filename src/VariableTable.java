import java.util.HashMap;
import java.util.Map;

public class VariableTable {
    private final Map<String, Double> values = new HashMap<>();
    public void set(String name, double value) {
        values.put(name, value);
    }

    public boolean contains(String name) {
        return values.containsKey(name);
    }
    public double get(String name) {
        if (!contains(name)) {
            throw new IllegalArgumentException("Undefined variable: " + name);
        }
        return values.get(name);
    }
}