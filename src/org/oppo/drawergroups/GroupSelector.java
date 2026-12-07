package org.oppo.drawergroups;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GroupSelector {
    public static <T> List<T> select(List<T> apps, List<String> names, String selected, int columns) {
        return select(apps, names, selected, columns, Prefs.DEFAULT_GROUP_COUNT);
    }

    public static <T> List<T> select(List<T> apps, List<String> names, String selected, int columns, int groupCount) {
        if (apps == null || names == null || apps.size() != names.size() || selected == null || columns <= 0) return null;
        List<String> keys = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (String name : names) {
            if (name == null || name.isEmpty()) continue;
            int i = keys.indexOf(name);
            if (i < 0) { keys.add(name); counts.add(1); }
            else counts.set(i, counts.get(i) + 1);
        }
        int center = keys.indexOf(selected);
        if (center < 0) return null;
        int radius = (Prefs.sanitizeGroupCount(groupCount) - 1) / 2;
        int left = Math.max(0, center - radius), right = Math.min(keys.size() - 1, center + radius);
        // Show the current group and up to `radius` nearest nonempty neighbors on each side.
        List<T> result = new ArrayList<>();
        for (int i = 0; i < apps.size(); i++) {
            int index = keys.indexOf(names.get(i));
            if (index >= left && index <= right && Objects.equals(names.get(i), keys.get(index))) result.add(apps.get(i));
        }
        return result;
    }

    private GroupSelector() {}
}
