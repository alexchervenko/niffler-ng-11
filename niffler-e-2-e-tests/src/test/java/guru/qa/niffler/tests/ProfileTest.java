package guru.qa.niffler.tests;

import guru.qa.niffler.jupiter.extension.UserQueueExtension;
import guru.qa.niffler.jupiter.extension.UserQueueExtension.StaticUser;
import guru.qa.niffler.jupiter.extension.UserQueueExtension.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(UserQueueExtension.class)
public class ProfileTest {
    @Test
    void testWithEmptyUser0(@UserType StaticUser user, @UserType(empty = false) StaticUser user2) throws InterruptedException {
        Thread.sleep(1000L);
        System.out.println(user);
        System.out.println(user2);

    }

    @Test
    void testWithEmptyUser1(@UserType(empty = false) StaticUser user) throws InterruptedException {
        Thread.sleep(1000L);
        System.out.println(user);

    }

    @Test
    void testWithEmptyUser2(@UserType(empty = false) StaticUser user) throws InterruptedException {
        Thread.sleep(1000L);
        System.out.println(user);

    }
}
