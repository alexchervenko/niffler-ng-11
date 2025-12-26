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

    public record StaticUser(
            String username,
            String password,
            String friend,
            String income,
            String outcome
    ) {
    }

    private static final Queue<StaticUser> EMPTY_USERS = new ConcurrentLinkedQueue<>();
    private static final Queue<StaticUser> WITH_FRIEND_USERS = new ConcurrentLinkedQueue<>();
    private static final Queue<StaticUser> WITH_INCOME_REQUESTS_USERS = new ConcurrentLinkedQueue<>();
    private static final Queue<StaticUser> WITH_OUTCOME_REQUESTS_USERS = new ConcurrentLinkedQueue<>();

    static {
        EMPTY_USERS.add(new StaticUser("1user1", "123456", "", "", ""));
        WITH_FRIEND_USERS.add(new StaticUser("2user2", "123456", "3user3", "", ""));
        WITH_INCOME_REQUESTS_USERS.add(new StaticUser("4user4", "123456", "", "3user3", ""));
        WITH_OUTCOME_REQUESTS_USERS.add(new StaticUser("3user3", "123456", "2user2", "", "4user4"));
    }

    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface UserType {
        Type value();

        enum Type {
            EMPTY,
            WITH_FRIEND,
            WITH_INCOME_REQUESTS,
            WITH_OUTCOME_REQUESTS
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        int paramIndex = 0;
        for (java.lang.reflect.Parameter parameter : context.getRequiredTestMethod().getParameters()) {
            if (AnnotationSupport.isAnnotated(parameter, UserType.class)) {
                UserType userType = parameter.getAnnotation(UserType.class);
                UserType.Type type = userType.value();
                Optional<StaticUser> user = Optional.empty();
                StopWatch stopWatch = StopWatch.createStarted();

                while (user.isEmpty() && stopWatch.getTime(TimeUnit.SECONDS) < 30) {
                    switch (type) {
                        case EMPTY -> user = Optional.ofNullable(EMPTY_USERS.poll());
                        case WITH_FRIEND -> user = Optional.ofNullable(WITH_FRIEND_USERS.poll());
                        case WITH_INCOME_REQUESTS -> user = Optional.ofNullable(WITH_INCOME_REQUESTS_USERS.poll());
                        case WITH_OUTCOME_REQUESTS -> user = Optional.ofNullable(WITH_OUTCOME_REQUESTS_USERS.poll());
                    }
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

            if (!user.friend().isEmpty()) {
                WITH_FRIEND_USERS.add(user);
            } else if (!user.income().isEmpty()) {
                WITH_INCOME_REQUESTS_USERS.add(user);
            } else if (!user.outcome().isEmpty()) {
                WITH_OUTCOME_REQUESTS_USERS.add(user);
            } else {
                EMPTY_USERS.add(user);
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
