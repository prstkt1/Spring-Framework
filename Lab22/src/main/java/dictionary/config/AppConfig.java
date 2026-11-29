package dictionary.config;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import dictionary.service.TranslationHistory;
import dictionary.service.TranslationSession;


@Configuration
public class AppConfig {


    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }


    @Bean
    public TranslationHistory translationHistory(@Value("${dictionary.history.size:10}") int capacity) {
        return new TranslationHistory(capacity);
    }


    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public TranslationSession translationSession(Clock clock) {
        return new TranslationSession(LocalDateTime.now(clock));
    }
}
