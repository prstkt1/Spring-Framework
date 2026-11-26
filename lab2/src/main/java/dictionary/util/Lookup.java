package dictionary.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import dictionary.model.Identifiable;

/** Перетворює список сутностей на мапу «id → сутність» для зручного відображення в шаблонах. */
public final class Lookup {

    private Lookup() {
    }

    public static <T extends Identifiable> Map<Long, T> byId(List<T> items) {
        return items.stream().collect(Collectors.toMap(
                Identifiable::getId, Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }
}
