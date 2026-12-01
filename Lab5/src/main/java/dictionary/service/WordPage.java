package dictionary.service;

import java.util.List;

import dictionary.model.Word;

public record WordPage(List<Word> content, long totalElements) {
}
