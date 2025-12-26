package guru.qa.niffler.component;

import com.codeborne.selenide.SelenideElement;
import guru.qa.niffler.page.FriendsPage;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;

public class HeaderComponent {
    private final SelenideElement menu = $x("//*[@role='menu']");
    private final SelenideElement profileButton = menu.$(byText("Profile"));
    private final SelenideElement friendsButton = menu.find(byText("Friends"));
    private final SelenideElement allFriendsButton = menu.$(byText("All People"));
    private final SelenideElement inviteFriendsButton = menu.$(byText("Invite to Niffler"));
    private final SelenideElement signOutButton = menu.$x(".//button[@data-testid='logout-button']");

    public FriendsPage openFriendsPage() {
        friendsButton.click();
        return page(FriendsPage.class);
    }

    public FriendsPage openAllPeoplePage() {
        allFriendsButton.click();
        return page(FriendsPage.class);
    }
}
