package dictionary.repository;


public enum WordSort {
    ID_ASC("id ASC"),
    ID_DESC("id DESC"),
    TEXT_ASC("text ASC, id ASC"),
    TEXT_DESC("text DESC, id DESC");

    private final String orderBy;

    WordSort(String orderBy) {
        this.orderBy = orderBy;
    }

    String orderBy() {
        return orderBy;
    }
}
