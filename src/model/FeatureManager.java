package model;

import features.Feature;
import features.Pending;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FeatureManager {
    private final Map<String, Feature> registry = new LinkedHashMap<>();
    private Set<String> active = new HashSet<>();
    private String subject;

    public FeatureManager() {
        try (var files = Files.list(Path.of(Feature.class.getResource("/features").toURI()))) {
            for (Path file : files.sorted().toList()) {
                String filename = file.getFileName().toString();
                if (!filename.endsWith(".class") || filename.contains("$")) continue;
                Class<?> type = Class.forName("features." + filename.substring(0, filename.length() - 6));
                if (!Feature.class.isAssignableFrom(type) || type.isInterface() || type.isEnum()) continue;
                Feature feature = (Feature) type.getConstructor().newInstance();
                String key = feature.name().trim().toUpperCase(Locale.ROOT);
                if (key.isEmpty() || !key.equalsIgnoreCase(feature.name())
                    || registry.putIfAbsent(key, feature) != null) {
                    throw new IllegalArgumentException("invalid or duplicate feature: " + key);
                }
                if (feature.initialSubject()) {
                    if (subject != null || feature.type() != Feature.Type.SUBJECT)
                        throw new IllegalStateException("default subject is invalid");
                    subject = key;
                }
            }
        } catch (IOException | URISyntaxException | ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot load features", e);
        }
        for (Pending entry : Pending.values()) registry.putIfAbsent(entry.toString(), entry);
        if (subject == null) throw new IllegalStateException("Missing default subject");
        active.add(subject);
        registry.get(subject).onActivate();
    }

    public String getSubject() { return subject; }
    public boolean isOn(String name) { return active.contains(name.toUpperCase(Locale.ROOT)); }
    public Collection<Feature> all() { return Collections.unmodifiableCollection(registry.values()); }
    public List<Feature> enabled() {
        return registry.entrySet().stream().filter(e -> active.contains(e.getKey()))
            .map(Map.Entry::getValue).toList();
    }

    public Feature activeFeature(String name) {
        return isOn(name) ? registry.get(name.toUpperCase(Locale.ROOT)) : null;
    }

    private int read(String[] names, Set<String> result, Set<String> opposite) {
        for (String value : names) {
            if (value == null || value.isBlank()) return 3;
            String name = value.trim().toUpperCase(Locale.ROOT);
            Feature feature = registry.get(name);
            if (feature == null) return 1;
            if (feature.type() == Feature.Type.UNIMPLEMENTED) return 2;
            if (!result.add(name) || opposite.contains(name)) return 3;
        }
        return 0;
    }

    // 0 success, 1 unknown, 2 not implemented, 3 conflict, 4 locked
    public int change(String[] off, String[] on, boolean statsBought) {
        if (off == null || on == null) return 3;
        Set<String> disable = new HashSet<>(), enable = new HashSet<>();
        int code = read(off, disable, Set.of());
        if (code != 0) return code;
        code = read(on, enable, disable);
        if (code != 0) return code;

        String nextSubject = null;
        for (String name : enable) {
            if (registry.get(name).type() == Feature.Type.SUBJECT) {
                if (nextSubject != null) return 3;
                nextSubject = name;
            }
        }
        if (nextSubject == null) nextSubject = subject;
        if (disable.contains(nextSubject)) return 3;

        Set<String> next = new HashSet<>(active);
        next.remove(subject);
        next.add(nextSubject);
        next.removeAll(disable);
        next.addAll(enable);

        for (String name : enable) {
            if (!registry.get(name).unlocked(Collections.unmodifiableSet(next), statsBought)) return 4;
        }

        // disable children of a disabled parent
        for (String name : new HashSet<>(next)) {
            String parent = registry.get(name).parent();
            Set<String> seen = new HashSet<>();
            while (parent != null) {
                if (!seen.add(parent) || !optional(parent)) return 3;
                if (disable.contains(parent)) {
                    if (enable.contains(name)) return 3;
                    next.remove(name);
                    break;
                }
                parent = registry.get(parent).parent();
            }
        }

        // automatic activations from parents
        Queue<String> pending = new ArrayDeque<>(next);
        while (!pending.isEmpty()) {
            Feature feature = registry.get(pending.remove());
            Set<String> required = new HashSet<>(feature.includes());
            if (feature.parent() != null) required.add(feature.parent());
            for (String name : required) {
                if (disable.contains(name) || !optional(name)) return 3;
                if (next.add(name)) pending.add(name);
            }
        }

        // lost access (premium -> free)
        boolean changed;
        do {
            changed = false;
            for (String name : new HashSet<>(next)) {
                Feature feature = registry.get(name);
                if (!feature.unlocked(Collections.unmodifiableSet(next), statsBought)
                    || (feature.parent() != null && !next.contains(feature.parent()))) {
                    if (enable.contains(name) || name.equals(nextSubject)) return 4;
                    next.remove(name);
                    changed = true;
                }
            }
        } while (changed);
        for (String name : next) {
            if (!next.containsAll(registry.get(name).includes())) return 4;
        }

        Set<String> previous = active;
        active = next;
        subject = nextSubject;
        for (String name : previous) if (!active.contains(name)) registry.get(name).onDeactivate();
        for (String name : active) if (!previous.contains(name)) registry.get(name).onActivate();
        return 0;
    }

    private boolean optional(String name) {
        Feature feature = registry.get(name);
        return feature != null && feature.type() == Feature.Type.OPTIONAL;
    }
}
