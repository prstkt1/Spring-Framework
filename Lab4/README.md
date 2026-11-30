# Он-лайн словник — лабораторна робота №4

Розроблення застосунків з використанням Spring Framework. Тема: **RESTful вебсервіси**.

Стек: Java 17+, Spring Boot 3.5, Maven, springdoc-openapi, json-patch. Сторінки Thymeleaf з лаб. №3 збережені.

## Запуск

```bash
mvn test
mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI (JSON): http://localhost:8080/v3/api-docs
- OpenAPI (YAML): http://localhost:8080/v3/api-docs.yaml

## Порядок виконання роботи

1. Зареєструватися на https://swagger.io/ та https://www.postman.com/, встановити Postman.
2. Запустити `mvn test`, потім `mvn spring-boot:run`.
3. Відкрити Swagger UI і перевірити, що кожна операція має короткий і повний опис, параметри, моделі та коди стану.
4. У Postman: Import → `postman/online-dictionary.postman_collection.json`.
5. Run collection (запити виконуються по порядку, значення id передаються між ними). Зберегти скриншот результату для звіту.
6. Перевірка відповідності документації: Import → `http://localhost:8080/v3/api-docs` і порівняти шляхи, методи, моделі та коди з результатами запитів.
7. За потреби завантажити `/v3/api-docs.yaml` у SwaggerHub (обліковий запис swagger.io).

## REST API

Базовий шлях `/api/v1`.

| Ресурс | GET (список) | GET /{id} | POST | PUT /{id} | PATCH /{id} | DELETE /{id} |
|---|---|---|---|---|---|---|
| `/languages` | так | так | так | так | — | так |
| `/dictionaries` | так | так | так | так | — | так |
| `/words` | фільтри, пагінація | так | так | так | RFC 6902, RFC 7386 | так |
| `/translations` | так | так | так | так | — | так |

Фільтрація та пагінація: `GET /api/v1/words?languageId=2&text=ho&page=0&size=5&sort=text,desc`

### Коди стану

| Код | Коли |
|---|---|
| 200 | успішне читання або оновлення |
| 201 | створено (із заголовком `Location`) |
| 204 | видалено |
| 400 | некоректний JSON, параметр або формат патча |
| 404 | ресурс не знайдено |
| 409 | дублікат, ресурс використовується, операцію JSON Patch не можна застосувати |
| 415 | непідтримуваний `Content-Type` |
| 422 | дані синтаксично правильні, але порушують правила |

Помилки повертаються у форматі `application/problem+json` (RFC 9457).

## Вимоги лабораторної №4

| Пункт | Де |
|---|---|
| 2.1 CRUD | `api/*RestController` |
| 2.2 фільтрація, пагінація | `WordRestController.list`, `PageResponse` |
| 2.3 часткове оновлення | `WordRestController.patch`, `PatchSupport` |
| 2.4 коди стану | `ApiExceptionHandler`, `NotFoundException`, `ConflictException` |
| 3 OpenAPI | анотації `@Operation`, `@ApiResponse`, `@Schema`; `OpenApiConfig` |
| 4 тестування | колекція в `postman/`; автотести `RestApiTest` |

## Сторінки

| Актор | URL | Призначення |
|---|---|---|
| Користувач | `/translate` | Вибір словника або пари мов, переклад слова, історія перекладів |
| Адміністратор | `/admin/languages` | Створення / редагування / видалення мов |
| Адміністратор | `/admin/dictionaries` | Словники (пара мов «джерело → переклад») |
| Адміністратор | `/admin/words` | Слова |
| Адміністратор | `/admin/translations` | Переклади |
| — | `/admin/beans` | Наочна демонстрація анотацій, scope та способів ін'єкції |

Автентифікації немає: поділ на користувача й адміністратора поки що лише за URL.

## Сутності

`Language` (код, назва) · `Dictionary` (назва, мова джерела, мова перекладу) ·
`Word` (текст, мова) · `Translation` (словник, вихідне слово, слово-переклад).

Зв'язки між сутностями зберігаються через id, як у реляційній БД.

## Структура пакетів

```
dictionary
├── config        AppConfig                       — @Configuration, методи @Bean
├── component     WordNormalizer, SampleDataLoader — @Component
├── model         Language, Dictionary, Word, Translation
├── repository    інтерфейси + InMemory*Repository — @Repository (заглушки)
├── service       Language/Dictionary/Word/Translation/Translator/BeanScopeDemo — @Service
├── controller    Home, Translate, Admin*, BeanDemo — @Controller
├── exception     BusinessException
└── util          Validation, Lookup
```

## Компоненти Spring

| Елемент | Де |
|---|---|
| `@Component` | `WordNormalizer`, `SampleDataLoader` |
| `@Repository` | `InMemoryLanguageRepository`, `InMemoryDictionaryRepository`, `InMemoryWordRepository`, `InMemoryTranslationRepository` |
| `@Service` | `LanguageService`, `DictionaryService`, `WordService`, `TranslationService`, `TranslatorService`, `BeanScopeDemoService` |
| `@Controller` | `HomeController`, `TranslateController`, `Admin*Controller`, `BeanDemoController` |
| `@Bean` | `AppConfig`: `clock()`, `translationHistory(...)`, `translationSession(...)` |
| singleton | `Clock`, `TranslationHistory` (`@Bean`), усі сервіси, репозиторії та контролери (scope за замовчуванням) |
| prototype | `TranslationSession` — `@Bean @Scope("prototype")` |
| Ін'єкція через конструктор | сервіси та контролери (напр. `DictionaryService`) |
| Ін'єкція через сетер | `WordService.setNormalizer`, `TranslatorService.setHistory` |
| Ін'єкція в поле (`@Autowired`) | `TranslatorService.sessionProvider`, поля `BeanScopeDemoService` |

### Про prototype всередині singleton

Якщо prototype-бін ін'єктувати напряму в singleton, він створюється лише один раз. Тому `TranslatorService` отримує нову
`TranslationSession` для кожного перекладу через `ObjectProvider.getObject()`.

## Бізнес-правила

- код мови унікальний; мову не можна видалити, якщо її використовують слова або словники;
- мови джерела й перекладу словника мають бути різними; пара мов унікальна;
- слова нормалізуються (`WordNormalizer`) і унікальні в межах мови;
- переклад можливий лише між словами, мови яких збігаються з мовами словника;
- видалення слова або словника каскадно видаляє пов'язані переклади.

## Документація OpenAPI

Збережена копія специфікації: [docs/openapi.yaml](docs/openapi.yaml).
