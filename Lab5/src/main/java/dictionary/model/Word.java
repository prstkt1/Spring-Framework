package dictionary.model;


public class Word implements Identifiable {

    private Long id;
    private String text;
    private Long languageId;

    public Word() {
    }

    public Word(String text, Long languageId) {
        this.text = text;
        this.languageId = languageId;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getLanguageId() {
        return languageId;
    }

    public void setLanguageId(Long languageId) {
        this.languageId = languageId;
    }
}
