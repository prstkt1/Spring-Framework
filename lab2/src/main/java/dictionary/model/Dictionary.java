package dictionary.model;

public class Dictionary implements Identifiable {

    private Long id;
    private String name;
    private Long sourceLanguageId;
    private Long targetLanguageId;

    public Dictionary() {
    }

    public Dictionary(String name, Long sourceLanguageId, Long targetLanguageId) {
        this.name = name;
        this.sourceLanguageId = sourceLanguageId;
        this.targetLanguageId = targetLanguageId;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getSourceLanguageId() {
        return sourceLanguageId;
    }

    public void setSourceLanguageId(Long sourceLanguageId) {
        this.sourceLanguageId = sourceLanguageId;
    }

    public Long getTargetLanguageId() {
        return targetLanguageId;
    }

    public void setTargetLanguageId(Long targetLanguageId) {
        this.targetLanguageId = targetLanguageId;
    }
}
