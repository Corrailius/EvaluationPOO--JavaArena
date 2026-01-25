package game;

import monster.Monster;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.StringJoiner;

/** Tracks monsters seen and captured by name. */
public class Bestiary {
    private final Set<String> seen = new LinkedHashSet<>();
    private final Set<String> captured = new LinkedHashSet<>();

    public void see(Monster m) {
        if (m != null) seen.add(m.getName());
    }

    public void capture(Monster m) {
        if (m != null) {
            seen.add(m.getName());
            captured.add(m.getName());
        }
    }

    public Set<String> getSeen() {
        return Collections.unmodifiableSet(seen);
    }

    public Set<String> getCaptured() {
        return Collections.unmodifiableSet(captured);
    }

    public String serializeSet(Set<String> set) {
        StringJoiner joiner = new StringJoiner("|");
        for (String s : set) joiner.add(s);
        return joiner.toString();
    }

    public static Set<String> deserializeSet(String data) {
        Set<String> out = new LinkedHashSet<>();
        if (data == null || data.isEmpty()) return out;
        for (String s : data.split("\\|")) {
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    public String toDisplayString() {
        return "Seen: " + (seen.isEmpty() ? "-" : String.join(", ", seen)) +
               " | Captured: " + (captured.isEmpty() ? "-" : String.join(", ", captured));
    }

    // Factory from serialized strings
    public static Bestiary from(String seenStr, String capturedStr) {
        Bestiary b = new Bestiary();
        b.seen.addAll(deserializeSet(seenStr));
        b.captured.addAll(deserializeSet(capturedStr));
        return b;
    }
}