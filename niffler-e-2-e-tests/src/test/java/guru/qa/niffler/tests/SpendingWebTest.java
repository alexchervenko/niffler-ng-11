package guru.qa.niffler.tests;

import com.codeborne.selenide.Selenide;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.annotation.DisabledByIssue;
import guru.qa.niffler.jupiter.extension.BrowserExtenstion;
import guru.qa.niffler.jupiter.annotation.Spending;
import guru.qa.niffler.model.CurrencyValues;
import guru.qa.niffler.model.SpendJson;
import guru.qa.niffler.page.LoginPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(BrowserExtenstion.class)
public class SpendingWebTest {

    private static final Config CFG = Config.getInstance();

    @Test
    @Spending(
            username = "topuser",
            description = "Отпуск в Россиии",
            amount = 1500,
            currency = CurrencyValues.EUR,
            category = "Кафе"
    )
    @DisabledByIssue("1")
    void spendingDescriptionShouldBeChangedAfterTableAction(SpendJson spendJson) {
        final String newDescription = "Отпуск в России";

        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login("topuser", "123456")
                .editSpending(spendJson.description())
                .editDescription(newDescription)
                .save()
                .checkSpendingDescription(newDescription);
    }
}
