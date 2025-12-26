package guru.qa.niffler.tests;

import com.codeborne.selenide.Selenide;
import guru.qa.niffler.config.Config;
import guru.qa.niffler.jupiter.extension.BrowserExtenstion;
import guru.qa.niffler.jupiter.extension.UserQueueExtension;
import guru.qa.niffler.jupiter.extension.UserQueueExtension.StaticUser;
import guru.qa.niffler.jupiter.extension.UserQueueExtension.UserType;
import guru.qa.niffler.page.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static guru.qa.niffler.jupiter.extension.UserQueueExtension.UserType.Type.*;

@ExtendWith(BrowserExtenstion.class)
public class FriendsWebTest {
    private static final Config CFG = Config.getInstance();

    @Test
    @ExtendWith(UserQueueExtension.class)
    @DisplayName("Друг должен быть в таблице друзей")
    public void friendShouldBePresentInFriendsTable(@UserType(WITH_FRIEND) StaticUser user) {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login(user.username(), user.password())
                .openMenu()
                .openFriendsPage()
                .checkFriend(user.friend());
    }

    @Test
    @ExtendWith(UserQueueExtension.class)
    @DisplayName("Список друзей должен быть пустым для нового пользователя")
    public void friendsTableShouldBeEmptyForNewUser(@UserType(EMPTY) StaticUser user) {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login(user.username(), user.password())
                .openMenu()
                .openFriendsPage()
                .checkFriendsListEmpty();
    }

    @Test
    @ExtendWith(UserQueueExtension.class)
    @DisplayName("Приглашение должно быть в таблице друзей")
    public void incomeInvintationBePresentInFriendsTable(@UserType(WITH_INCOME_REQUESTS) StaticUser user) {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login(user.username(), user.password())
                .openMenu()
                .openFriendsPage()
                .checkIncomeFriendsRequestsExist(user.income());
    }


    @Test
    @ExtendWith(UserQueueExtension.class)
    @DisplayName("Исходящее приглашение должно быть в таблице всех людей")
    public void outcomeInvintationBePresentInAllPeopleTable(@UserType(WITH_OUTCOME_REQUESTS) StaticUser user) {
        Selenide.open(CFG.frontUrl(), LoginPage.class)
                .login(user.username(), user.password())
                .openMenu()
                .openAllPeoplePage()
                .checkOutcomeRequestsExist(user.outcome());
    }

}
