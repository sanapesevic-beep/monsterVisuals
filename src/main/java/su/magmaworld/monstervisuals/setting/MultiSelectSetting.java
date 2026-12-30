package su.magmaworld.monstervisuals.setting;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MultiSelectSetting extends Setting<Set<String>> {
    private final List<String> options;

    public MultiSelectSetting(String name, List<String> options, Set<String> defaults) {
        super(name, new LinkedHashSet<>(defaults));
        this.options = options;
    }

    public List<String> getOptions() { return options; }

    public void toggleOption(String option) {
        if (!options.contains(option)) return;
        if (value.contains(option)) value.remove(option);
        else value.add(option);
    }
}
