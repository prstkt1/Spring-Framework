# Он-лайн словник — лабораторна робота №3

Розроблення застосунків з використанням Spring Framework.
Тема: **використання шаблонізаторів у веб-застосунках** (Thymeleaf).

Стек: Java 17+, Spring Boot 3.5 (Spring Web, Thymeleaf), Maven.

## Запуск

```bash
mvn spring-boot:run     
 # http://localhost:8080
mvn test           
```

Дані зберігаються в пам'яті (репозиторії-заглушки) і заповнюються при старті
компонентом `SampleDataLoader`; після перезапуску вони скидаються.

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

## Вимоги лабораторної №3

HTML генерується на сервері: методи `@Controller` повертають назву шаблону з `src/main/resources/templates`.

| Вимога | Де |
|---|---|
| `th:if` / `th:unless` | `translate.html` (історія), усі сторінки `admin/*` (порожній список) |
| Elvis-оператор `?:` | `translate.html` (колонка «Переклад»), поля форм у `admin/languages`, `dictionaries`, `words` |
| `th:switch` / `th:case` | `translate.html` (кількість перекладів), `admin/words.html` (позначка мови) |
| Цикл `th:each` | списки та таблиці; `translate.html` використовує також статус ітерації `row` |
| Захист від XSS | дані виводяться лише через `th:text` / `th:value` (екранування), `th:utext` не використовується; заголовок CSP (`SecurityHeadersFilter`); тести `ViewLayerTest` |

Автентифікація та авторизація за умовою не реалізуються.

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
