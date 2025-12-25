package guru.qa.niffler.jupiter.extension;

import guru.qa.niffler.api.GhApiClient;
import guru.qa.niffler.jupiter.annotation.DisabledByIssue;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

public class IssueExtension implements ExecutionCondition {
    private final GhApiClient ghApiClient = new GhApiClient();

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        return AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), DisabledByIssue.class)
                .or(() -> AnnotationSupport.findAnnotation(context.getRequiredTestClass(), DisabledByIssue.class))
                .map(
                        byIssue -> "open".equals(
                                ghApiClient.issueState(byIssue.value()))
                                ? ConditionEvaluationResult.disabled("Disablied by issue %s".formatted(byIssue.value()))
                                : ConditionEvaluationResult.enabled("Enabled by issue")
                )
                .orElseGet(() -> ConditionEvaluationResult.enabled("Annotation DisabledByIssue not found")
                );
    }
}
