package ru.yandex.practicum.filmorate.storage.user;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.mappers.UserRowMapper;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase
@Import({DbUserStorage.class, UserRowMapper.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UserDbStorageTest {

    private final DbUserStorage userStorage;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("user@mail.ru");
        testUser.setLogin("userlogin");
        testUser.setName("User Name");
        testUser.setBirthday(LocalDate.of(1995, 5, 15));
    }

    @Test
    void add() {
        User saved = userStorage.add(testUser);

        assertThat(saved.getId()).isPositive();
        assertThat(userStorage.findById(saved.getId())).isNotNull();
    }

    @Test
    void findById() {
        User saved = userStorage.add(testUser);

        User found = userStorage.findById(saved.getId());

        assertThat(found)
                .isNotNull()
                .hasFieldOrPropertyWithValue("email", "user@mail.ru")
                .hasFieldOrPropertyWithValue("login", "userlogin")
                .hasFieldOrPropertyWithValue("name", "User Name")
                .hasFieldOrPropertyWithValue("birthday", LocalDate.of(1995, 5, 15));
    }

    @Test
    void findById_notFound() {
        assertThat(userStorage.findById(999)).isNull();
    }

    @Test
    void findAll() {
        userStorage.add(testUser);

        User anotherUser = new User();
        anotherUser.setEmail("another@mail.ru");
        anotherUser.setLogin("anotherlogin");
        anotherUser.setName("Another User");
        anotherUser.setBirthday(LocalDate.of(2000, 1, 1));
        userStorage.add(anotherUser);

        List<User> users = userStorage.findAll();

        assertThat(users).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void update() {
        User saved = userStorage.add(testUser);
        saved.setEmail("updated@mail.ru");
        saved.setLogin("updatedlogin");
        saved.setName("Updated Name");
        saved.setBirthday(LocalDate.of(1999, 12, 31));

        userStorage.update(saved);

        User updated = userStorage.findById(saved.getId());
        assertThat(updated)
                .hasFieldOrPropertyWithValue("email", "updated@mail.ru")
                .hasFieldOrPropertyWithValue("login", "updatedlogin")
                .hasFieldOrPropertyWithValue("name", "Updated Name")
                .hasFieldOrPropertyWithValue("birthday", LocalDate.of(1999, 12, 31));
    }

    @Test
    void delete() {
        User saved = userStorage.add(testUser);

        userStorage.delete(saved.getId());

        assertThat(userStorage.findById(saved.getId())).isNull();
    }

}
