# Он-лайн словник: лабораторна робота №5

Тема: **JdbcTemplate, JdbcClient**. Стек: Java 17+, Spring Boot 3.5, Maven, PostgreSQL, springdoc-openapi.

## Хід виконання

### 1. СУБД та середовище
1. Встановіть PostgreSQL.
2. Як IDE для БД використайте pgAdmin.
3. Створіть користувача й базу: `psql -U postgres -f db/create-database.sql`

### 2. Таблиці та тестові дані
`src/main/resources/schema.sql` і `data.sql` виконуються під час запуску застосунку.
**Кожен запуск створює таблиці заново.** Щоб дані зберігалися, замініть `spring.sql.init.mode=always` на `never`.

| Таблиця | Поля | Обмеження |
|---|---|---|
| languages | id, code, name | code унікальний |
| dictionaries | id, name, source_language_id, target_language_id | FK, пара мов унікальна й різна |
| words | id, text, language_id | FK, (language_id, text) унікальні |
| translations | id, dictionary_id, source_word_id, target_word_id | FK, трійка унікальна |

Усі `id` генерує СУБД (`GENERATED ALWAYS AS IDENTITY`).
Тестові дані: 3 мови, 3 словники, 14 слів, 17 перекладів.

### 3. Запуск
```bash
mvn test            
mvn spring-boot:run 
```
Інші параметри підключення: змінні `DB_URL`, `DB_USER`, `DB_PASSWORD`.
Swagger UI: http://localhost:8080/swagger-ui.html

### 4. DAO (пакет `repository`)
Інтерфейси `CrudDao<T>`, `LanguageDao`, `DictionaryDao`, `WordDao`, `TranslationDao`.
Кожен має дві реалізації: `JdbcTemplate*Dao` та `JdbcClient*Dao`. Вибір в `application.properties`:
```
dictionary.dao=jdbc-client     # або jdbc-template
```

| | JdbcTemplate | JdbcClient |
|---|---|---|
| Стиль | методи `query`, `update` з аргументами | ланцюжок `sql().param().query()` |
| Параметри | позиційні `?` | іменовані `:name` або позиційні |
| Згенерований ключ | `PreparedStatementCreator` + `KeyHolder` | `update(keyHolder, "id")` |
| Зʼявився | Spring 1.0 | Spring 6.1 |

Методи пошуку: за кодом мови, за парою мов, слова за мовою та частиною тексту (з сортуванням і пагінацією в SQL),
переклади за словником і словом.

### 5. Сервіси та транзакції
Сервіси мають інтерфейс і клас `*Impl`. Методи запису позначені `@Transactional`.
Головний приклад: `DictionaryImportServiceImpl.importEntries`. За один виклик створюються кілька слів і перекладів;
будь-який `RuntimeException` відкочує все. `WordService.delete` і `DictionaryService.delete`
видаляють переклади та сам запис в одній транзакції.

### 6. REST API
Операції з лаб. №4 збережені. Додано:

`POST /api/v1/dictionaries/{id}/entries`
```json
{"entries": [{"source": "кіт", "targets": ["cat"]}, {"source": "пес", "targets": ["dog"]}]}
```
Коди: 201, 400, 404, 409, 415, 422.

### 7. OpenAPI
http://localhost:8080/v3/api-docs.yaml (збережіть файл для звіту). Кожна операція має короткий і повний опис,
параметри, моделі та коди стану.

### 8. Тестування
Postman: Import → `postman/online-dictionary.postman_collection.json` → Run collection.
Папка «8. Транзакції» перевіряє commit і rollback.

Перевірка транзакцій вручну (Swagger UI):
1. Виконайте приклад із розділу 6: отримаєте 201, `GET /api/v1/words?text=кіт` знаходить слово.
2. Перезапустіть застосунок, щоб скинути дані.
3. У другій статті залиште `"targets": [" "]`: отримаєте 422, а слова «кіт» з першої статті в БД **немає**.
4. Для порівняння тимчасово приберіть `@Transactional` з `importEntries`: тоді кожен внутрішній `create`
   виконається у власній транзакції і після помилки частина даних залишиться. Потім поверніть анотацію.

У консолі видно SQL і рядки `Creating new transaction`, `Initiating transaction commit` / `rollback`.
У pgAdmin результат перевіряється так: `SELECT * FROM words ORDER BY id DESC;`
