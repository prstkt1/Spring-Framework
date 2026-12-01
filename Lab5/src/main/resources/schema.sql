DROP TABLE IF EXISTS translations;
DROP TABLE IF EXISTS words;
DROP TABLE IF EXISTS dictionaries;
DROP TABLE IF EXISTS languages;

 
CREATE TABLE languages (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(10)  NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE dictionaries (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name               VARCHAR(100) NOT NULL,
    source_language_id BIGINT NOT NULL REFERENCES languages (id),
    target_language_id BIGINT NOT NULL REFERENCES languages (id),
    UNIQUE (source_language_id, target_language_id),
    CHECK (source_language_id <> target_language_id)
);

CREATE TABLE words (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    text        VARCHAR(100) NOT NULL,
    language_id BIGINT NOT NULL REFERENCES languages (id),
    UNIQUE (language_id, text)
);

 
CREATE TABLE translations (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dictionary_id  BIGINT NOT NULL REFERENCES dictionaries (id),
    source_word_id BIGINT NOT NULL REFERENCES words (id),
    target_word_id BIGINT NOT NULL REFERENCES words (id),
    UNIQUE (dictionary_id, source_word_id, target_word_id)
);
