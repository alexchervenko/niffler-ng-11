package guru.qa.niffler.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class FriendsPage {
    private final SelenideElement friendsTable = $x("//tbody[@id='friends']");
    private final SelenideElement requestsTable = $x("//tbody[@id='requests']");
    private final SelenideElement allPeopleTable = $x("//tbody[@id='all']");
    private final SelenideElement acceptButton = $x("//button[text()='Accept']");
    private final SelenideElement declineButton = $x("//button[text()='Decline']");

    public FriendsPage checkFriend(String friend) {
        friendsTable.find(byText(friend)).shouldBe(visible);
        return this;
    }

    public FriendsPage checkFriendsListEmpty() {
        $(byText("There are no users yet")).shouldBe(visible);
        return this;
    }

    public FriendsPage checkIncomeFriendsRequestsExist(String username) {
        requestsTable.shouldHave(text(username));
        acceptButton.shouldBe(visible);
        declineButton.shouldBe(visible);
        return this;
    }

    public FriendsPage checkOutcomeRequestsExist(String username) {
        allPeopleTable.shouldHave(text(username));
        allPeopleTable.shouldHave(text("Waiting..."));
        return null;
    }
}
