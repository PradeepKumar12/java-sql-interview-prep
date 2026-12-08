package java8.collections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/*
 * Problem: Iterate over a HashMap and safely remove entries during traversal.
 * Approach: Visit keys, values, and entries; use Iterator.remove for filtering.
 * Time: O(n log n) including sorted display; O(n) iteration alone. Space: O(n) for display.
 */
public final class P133_HashMapIteration {
    private P133_HashMapIteration() {
    }

    public static void main(String[] args) {
        Map<Integer, String> employees = new HashMap<Integer, String>();
        employees.put(101, "Ravi");
        employees.put(205, "Anita");
        employees.put(330, "Meera");
        employees.put(440, null);
        employees.put(550, " ");
        employees.put(660, "Ravi"); // Duplicate values under distinct keys are valid.

        List<Integer> keys = new ArrayList<Integer>();
        for (Integer key : employees.keySet()) {
            keys.add(key);
        }
        Collections.sort(keys);
        System.out.println("Keys (sorted for display; HashMap order is unspecified): " + keys);

        List<String> values = new ArrayList<String>();
        for (String value : employees.values()) {
            values.add(value);
        }
        Collections.sort(values, Comparator.nullsFirst(Comparator.<String>naturalOrder()));
        System.out.println("Values (sorted for display): " + values);

        List<String> entries = new ArrayList<String>();
        for (Map.Entry<Integer, String> entry : employees.entrySet()) {
            entries.add(entry.getKey() + " -> " + entry.getValue());
        }
        Collections.sort(entries);
        System.out.println("Entries (sorted for display): " + entries);

        Iterator<Map.Entry<Integer, String>> iterator = employees.entrySet().iterator();
        while (iterator.hasNext()) {
            String name = iterator.next().getValue();
            if (name == null || name.trim().isEmpty()) {
                iterator.remove();
            }
        }

        List<String> survivingEntries = new ArrayList<String>();
        for (Map.Entry<Integer, String> entry : employees.entrySet()) {
            survivingEntries.add(entry.getKey() + " -> " + entry.getValue());
        }
        Collections.sort(survivingEntries);
        System.out.println("Survivors after removing null/blank names: " + survivingEntries);

        Map<Integer, String> emptyMap = new HashMap<Integer, String>();
        int emptyMapEntryCount = 0;
        for (Map.Entry<Integer, String> ignored : emptyMap.entrySet()) {
            emptyMapEntryCount++;
        }
        System.out.println("Empty-map entries visited: " + emptyMapEntryCount);
    }
}
