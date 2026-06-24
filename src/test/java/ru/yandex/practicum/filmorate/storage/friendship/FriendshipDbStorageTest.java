package ru.yandex.practicum.filmorate.storage.friendship;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.mappers.UserRowMapper;
import ru.yandex.practicum.filmorate.storage.user.DbUserStorage;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase
@Import({DbFriendshipStorage.class, DbUserStorage.class, UserRowMapper.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class FriendshipDbStorageTest {

    private final DbFriendshipStorage friendshipStorage;
    private final DbUserStorage userStorage;

    private User user;
    private User friend;

    @BeforeEach
    void setUp() {
        user = createUser("user@mail.ru", "userlogin");
        friend = createUser("friend@mail.ru", "friendlogin");
        userStorage.add(user);
        userStorage.add(friend);
    }

    @Test
    void addFriendship() {
        friendshipStorage.addFriendship(user.getId(), friend.getId());

        Set<Integer> friendIds = friendshipStorage.getFriendIds(user.getId());
        assertThat(friendIds).containsExactly(friend.getId());
    }

    @Test
    void addFriendship_duplicateIgnored() {
        friendshipStorage.addFriendship(user.getId(), friend.getId());
        friendshipStorage.addFriendship(user.getId(), friend.getId());

        Set<Integer> friendIds = friendshipStorage.getFriendIds(user.getId());
        assertThat(friendIds).hasSize(1);
    }

    @Test
    void getFriendIds_empty() {
        Set<Integer> friendIds = friendshipStorage.getFriendIds(user.getId());

        assertThat(friendIds).isEmpty();
    }

    @Test
    void removeFriendship() {
        friendshipStorage.addFriendship(user.getId(), friend.getId());

        friendshipStorage.removeFriendship(user.getId(), friend.getId());

        assertThat(friendshipStorage.getFriendIds(user.getId())).isEmpty();
    }

    private User createUser(String email, String login) {
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setLogin(login);
        newUser.setName("Name");
        newUser.setBirthday(LocalDate.of(1990, 1, 1));
        return newUser;
    }

}
