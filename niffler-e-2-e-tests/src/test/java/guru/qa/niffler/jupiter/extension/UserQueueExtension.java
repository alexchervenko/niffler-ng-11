package guru.qa.niffler.jupiter.extension;

import io.qameta.allure.Allure;
import org.apache.commons.lang3.time.StopWatch;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Date;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

public class UserQueueExtension implements
        BeforeEachCallback,
        AfterEachCallback,
        ParameterResolver {
    public static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(UserQueueExtension.class);

    public record StaticUser(String username, String password, boolean empty) {
    }

    private static final Queue<StaticUser> EMPTY_USERS = new ConcurrentLinkedQueue<>();
    private static final Queue<StaticUser> NOT_EMPTY_USERS = new ConcurrentLinkedQueue<>();

    static {
        EMPTY_USERS.add(new StaticUser("whuman", "123456", true));
        NOT_EMPTY_USERS.add(new StaticUser("topuser", "123456", false));
        NOT_EMPTY_USERS.add(new StaticUser("whuman2", "123456", false));
    }

    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface UserType {
        boolean empty() default true;
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        int paramIndex = 0;
        for (java.lang.reflect.Parameter parameter : context.getRequiredTestMethod().getParameters()) {
            if (AnnotationSupport.isAnnotated(parameter, UserType.class)) {
                UserType userType = parameter.getAnnotation(UserType.class);
                Optional<StaticUser> user = Optional.empty();
                StopWatch stopWatch = StopWatch.createStarted();

                while (user.isEmpty() && stopWatch.getTime(TimeUnit.SECONDS) < 30) {
                    user = userType.empty()
                            ? Optional.ofNullable(EMPTY_USERS.poll())
                            : Optional.ofNullable(NOT_EMPTY_USERS.poll());
                }
                Allure.getLifecycle().updateTestCase(testCase -> testCase.setStart(new Date().getTime()));

                final int currentIndex = paramIndex;
                user.ifPresentOrElse(
                        u -> context.getStore(NAMESPACE)
                                .put("user_" + currentIndex, u),
                        () -> {
                            throw new IllegalStateException("User not found after 30 sec at index: " + currentIndex);
                        }
                );
                paramIndex++;
            }
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        int userCount = 0;
        while (true) {
            StaticUser user = context.getStore(NAMESPACE).get("user_" + userCount++, StaticUser.class);
            if (user == null) break;

            if (user.empty()) {
                EMPTY_USERS.add(user);
            } else {
                NOT_EMPTY_USERS.add(user);
            }
        }
    }


    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType().isAssignableFrom(StaticUser.class)
                && parameterContext.getParameter().isAnnotationPresent(UserType.class);
    }

    @Override
    public StaticUser resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        int index = 0;
        for (java.lang.reflect.Parameter p : extensionContext.getRequiredTestMethod().getParameters()) {
            if (p.equals(parameterContext.getParameter())) {
                return extensionContext.getStore(NAMESPACE).get("user_" + index, StaticUser.class);
            }
            if (p.isAnnotationPresent(UserType.class)) {
                index++;
            }
        }
        throw new IllegalStateException("Parameter not found");
    }
}
