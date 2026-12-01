package dictionary.repository;


import java.util.ArrayList;
import java.util.List;

record WordFilter(String where, List<Object> args) {

    static WordFilter of(Long languageId, String textPart) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (languageId != null) {
            where.append(" AND language_id = ?");
            args.add(languageId);
        }
        if (textPart != null && !textPart.isEmpty()) {
            where.append(" AND text LIKE ? ESCAPE '!'");
            String escaped = textPart.replace("!", "!!").replace("%", "!%").replace("_", "!_");
            args.add("%" + escaped + "%");
        }
        return new WordFilter(where.toString(), args);
    }
}
