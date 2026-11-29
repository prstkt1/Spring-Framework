package dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import dictionary.component.WordNormalizer;
import dictionary.repository.LanguageRepository;
import dictionary.service.BeanScopeDemoService;
import dictionary.service.LanguageService;
import dictionary.service.TranslationHistory;
import dictionary.service.TranslationSession;

@SpringBootTest
class BeanScopesTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private BeanScopeDemoService demoService;

    @Test
    void stereotypeAndBeanComponentsAreRegistered() {
        assertNotNull(context.getBean(WordNormalizer.class));          // @Component
        assertNotNull(context.getBean(LanguageRepository.class));      // @Repository
        assertNotNull(context.getBean(LanguageService.class));         // @Service
        assertNotNull(context.getBean("adminLanguageController"));     // @Controller
        assertNotNull(context.getBean(TranslationHistory.class));      // @Bean
    }

    @Test
    void singletonBeansAreShared() {
        assertTrue(context.isSingleton("translationHistory"));
        assertSame(context.getBean(TranslationHistory.class), context.getBean(TranslationHistory.class));
        assertSame(context.getBean(LanguageService.class), context.getBean(LanguageService.class));
    }

    @Test
    void prototypeBeansAreCreatedOnEveryRequest() {
        assertTrue(context.isPrototype("translationSession"));
        assertNotSame(context.getBean(TranslationSession.class), context.getBean(TranslationSession.class));
    }

    @Test
    void prototypeInjectedDirectlyIntoSingletonIsCreatedOnlyOnce() {
        var first = demoService.buildReport();
        var second = demoService.buildReport();
        assertEquals(first.fieldInjectedId(), second.fieldInjectedId());
        assertNotEquals(first.providerFirstId(), first.providerSecondId());
    }

    @Test
    void historyCapacityIsReadFromProperties() {
        TranslationHistory history = context.getBean(TranslationHistory.class);
        for (int i = 0; i < 25; i++) {
            history.add(context.getBean(TranslationSession.class));
        }
        assertEquals(10, history.getEntries().size());
    }
}
