INSERT INTO languages (code, name) VALUES
    ('uk', 'Українська'),
    ('en', 'Англійська'),
    ('de', 'Німецька');

INSERT INTO dictionaries (name, source_language_id, target_language_id) VALUES
    ('Українсько-англійський', 1, 2),
    ('Англо-український', 2, 1),
    ('Англо-німецький', 2, 3);

INSERT INTO words (text, language_id) VALUES
    ('привіт', 1),
    ('книга', 1),
    ('дім', 1),
    ('дякую', 1),
    ('hello', 2),
    ('hi', 2),
    ('book', 2),
    ('house', 2),
    ('home', 2),
    ('thank you', 2),
    ('hallo', 3),
    ('buch', 3),
    ('haus', 3),
    ('danke', 3);

INSERT INTO translations (dictionary_id, source_word_id, target_word_id) VALUES
    (1, 1, 5),
    (1, 1, 6),
    (1, 2, 7),
    (1, 3, 8),
    (1, 3, 9),
    (1, 4, 10),
    (2, 5, 1),
    (2, 6, 1),
    (2, 7, 2),
    (2, 8, 3),
    (2, 9, 3),
    (2, 10, 4),
    (3, 5, 11),
    (3, 7, 12),
    (3, 8, 13),
    (3, 9, 13),
    (3, 10, 14);
