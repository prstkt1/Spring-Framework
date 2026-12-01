package dictionary.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;


public class TranslationHistory {

    private final int capacity;
    private final Deque<TranslationSession> entries = new ArrayDeque<>();

    public TranslationHistory(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void add(TranslationSession session) {
        entries.addFirst(session);
        while (entries.size() > capacity) {
            entries.removeLast();
        }
    }


    public synchronized List<TranslationSession> getEntries() {
        return List.copyOf(entries);
    }
}
