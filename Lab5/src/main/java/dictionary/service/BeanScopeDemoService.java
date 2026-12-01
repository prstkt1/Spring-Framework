package dictionary.service;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import dictionary.repository.LanguageDao;


@Service
public class BeanScopeDemoService {

    public record BeanInfo(String name, String kind, String scope, String firstId, String secondId, boolean same) {
    }

    public record ScopeReport(List<BeanInfo> beans, String fieldInjectedId, String providerFirstId,
                              String providerSecondId) {
    }


    @Autowired
    private ApplicationContext context;


    @Autowired
    private TranslationSession fieldInjectedSession;


    @Autowired
    private ObjectProvider<TranslationSession> sessionProvider;

    public ScopeReport buildReport() {
        List<BeanInfo> beans = List.of(
                inspect("wordNormalizer", "@Component"),
                inspect(context.getBeanNamesForType(LanguageDao.class)[0], "@Repository"),
                inspect("languageServiceImpl", "@Service"),
                inspect("adminLanguageController", "@Controller"),
                inspect("clock", "@Bean"),
                inspect("translationHistory", "@Bean"),
                inspect("translationSession", "@Bean + @Scope(\"prototype\")"));
        return new ScopeReport(beans,
                id(fieldInjectedSession),
                id(sessionProvider.getObject()),
                id(sessionProvider.getObject()));
    }

    private BeanInfo inspect(String beanName, String kind) {
        Object first = context.getBean(beanName);
        Object second = context.getBean(beanName);
        String scope = context.isSingleton(beanName) ? "singleton"
                : context.isPrototype(beanName) ? "prototype" : "інша";
        return new BeanInfo(beanName, kind, scope, id(first), id(second), first == second);
    }

    private String id(Object bean) {
        return String.format("%08x", System.identityHashCode(bean));
    }
}
