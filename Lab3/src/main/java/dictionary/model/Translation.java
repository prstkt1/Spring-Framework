package dictionary.model;


public class Translation implements Identifiable {

    private Long id;
    private Long dictionaryId;
    private Long sourceWordId;
    private Long targetWordId;

    public Translation() {
    }

    public Translation(Long dictionaryId, Long sourceWordId, Long targetWordId) {
        this.dictionaryId = dictionaryId;
        this.sourceWordId = sourceWordId;
        this.targetWordId = targetWordId;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getDictionaryId() {
        return dictionaryId;
    }

    public void setDictionaryId(Long dictionaryId) {
        this.dictionaryId = dictionaryId;
    }

    public Long getSourceWordId() {
        return sourceWordId;
    }

    public void setSourceWordId(Long sourceWordId) {
        this.sourceWordId = sourceWordId;
    }

    public Long getTargetWordId() {
        return targetWordId;
    }

    public void setTargetWordId(Long targetWordId) {
        this.targetWordId = targetWordId;
    }
}
