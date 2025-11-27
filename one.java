import java.util.*;

// Shift-Reduce Parser Implementation
class ShiftReduceParser {
    private String input;

    public ShiftReduceParser(String input) {
        this.input = input;
    }

    public void parse() {
        System.out.println("--- Shift Reduce Parsing ---");
        System.out.println("Input: " + input);
        System.out.println("Shift... Reduce... (demo only)");
    }
}

// Left Recursion Removal Implementation
class LeftRecursionRemoval {

    public void removeLeftRecursion(String nonTerminal, String[] productions) {
        System.out.println("--- Left Recursion Removal ---");
        System.out.println("Non-Terminal: " + nonTerminal);

        String alpha = "";
        String beta = "";

        for (String prod : productions) {
            if (prod.startsWith(nonTerminal)) {
                alpha += prod.substring(1) + " | ";
            } else {
                beta += prod + nonTerminal + "' | ";
            }
        }

        System.out.println(nonTerminal + " -> " + beta);
        System.out.println(nonTerminal + "' -> " + alpha + "ε");
    }
}

// Left Factoring Implementation
class LeftFactoring {

    public void leftFactor(String nonTerminal, String[] productions) {
        System.out.println("--- Left Factoring ---");
        System.out.println("Non-Terminal: " + nonTerminal);

        String prefix = longestCommonPrefix(productions);

        if (prefix.length() == 0) {
            System.out.println("No left factoring needed.");
            return;
        }

        System.out.println(nonTerminal + " -> " + prefix + nonTerminal + "'");
        System.out.print(nonTerminal + "' -> ");
        for (String p : productions) {
            System.out.print(p.substring(prefix.length()) + " | ");
        }
        System.out.println();
    }

    private String longestCommonPrefix(String[] arr) {
        String prefix = arr[0];
        for (int i = 1; i < arr.length; i++) {
            while (!arr[i].startsWith(prefix)) {
                prefix = prefix.substring(0, prefix.length() - 1);
                if (prefix.isEmpty()) return "";
            }
        }
        return prefix;
    }
}

// FIRST and FOLLOW Sets Implementation
class FirstFollow {
    private Map<String, List<String>> grammar = new HashMap<>();
    private Map<String, Set<String>> first = new HashMap<>();
    private Map<String, Set<String>> follow = new HashMap<>();

    public void addRule(String nonTerminal, String... productions) {
        grammar.put(nonTerminal, Arrays.asList(productions));
    }

    public Set<String> computeFirst(String symbol) {
        if (!first.containsKey(symbol)) first.put(symbol, new HashSet<>());

        Set<String> result = first.get(symbol);

        for (String production : grammar.getOrDefault(symbol, List.of())) {
            char ch = production.charAt(0);

            if (!Character.isUpperCase(ch)) {
                result.add(String.valueOf(ch));
            } else {
                result.addAll(computeFirst(String.valueOf(ch)));
            }
        }
        return result;
    }

    public Set<String> computeFollow(String symbol) {
        if (!follow.containsKey(symbol)) follow.put(symbol, new HashSet<>());

        if (symbol.equals("S")) follow.get(symbol).add("$");

        for (var entry : grammar.entrySet()) {
            for (String prod : entry.getValue()) {
                int idx = prod.indexOf(symbol);
                if (idx != -1 && idx + 1 < prod.length()) {
                    String next = String.valueOf(prod.charAt(idx + 1));
                    if (!Character.isUpperCase(next.charAt(0))) {
                        follow.get(symbol).add(next);
                    } else {
                        follow.get(symbol).addAll(computeFirst(next));
                    }
                }
            }
        }
        return follow.get(symbol);
    }
}

// Main Driver Class
public class Main {
    public static void main(String[] args) {

        // Shift Reduce
        ShiftReduceParser sr = new ShiftReduceParser("id + id");
        sr.parse();

        // Left Recursion
        LeftRecursionRemoval lr = new LeftRecursionRemoval();
        lr.removeLeftRecursion("A", new String[]{"Aa", "b"});

        // Left Factoring
        LeftFactoring lf = new LeftFactoring();
        lf.leftFactor("A", new String[]{"abc", "abd", "abe"});

        // FIRST & FOLLOW
        FirstFollow ff = new FirstFollow();
        ff.addRule("S", "AB");
        ff.addRule("A", "a", "ε");
        ff.addRule("B", "b");

        System.out.println("FIRST(S): " + ff.computeFirst("S"));
        System.out.println("FOLLOW(S): " + ff.computeFollow("S"));
    }
}
