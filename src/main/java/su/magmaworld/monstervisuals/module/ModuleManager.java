package su.magmaworld.monstervisuals.module;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getAll() { return modules; }

    public List<Module> byCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .sorted(Comparator.comparing(Module::getId))
                .collect(Collectors.toList());
    }

    public Module getById(String id) {
        for (Module m : modules) {
            if (m.getId().equalsIgnoreCase(id)) return m;
        }
        return null;
    }

    public void onKeyPress(int key, int action) {
        if (action != GLFW.GLFW_PRESS) return;
        for (Module m : modules) {
            if (m.getKeyBind() != GLFW.GLFW_KEY_UNKNOWN && m.getKeyBind() == key) {
                m.toggle();
            }
        }
    }
}
