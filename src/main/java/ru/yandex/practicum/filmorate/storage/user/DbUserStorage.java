package ru.yandex.practicum.filmorate.storage.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.base.BaseStorage;
import ru.yandex.practicum.filmorate.storage.mappers.UserRowMapper;

import java.sql.Date;
import java.util.List;

@Slf4j
@Repository
@Qualifier("jdbc")
public class DbUserStorage extends BaseStorage<User> implements UserStorage {

    private static final String FIND_ALL = "SELECT * FROM users";
    private static final String FIND_BY_ID = "SELECT * FROM users WHERE user_id = ?";
    private static final String INSERT = "INSERT INTO users (email, login, name, birthday) VALUES (?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE users SET email = ?, login = ?, name = ?, birthday = ? WHERE user_id = ?";
    private static final String DELETE = "DELETE FROM users WHERE user_id = ?";

    public DbUserStorage(JdbcTemplate jdbc, UserRowMapper mapper) {
        super(jdbc, mapper);
    }

    @Override
    public User add(User user) {
        int id = insert(
                INSERT,
                user.getEmail(),
                user.getLogin(),
                user.getName(),
                user.getBirthday() != null ? Date.valueOf(user.getBirthday()) : null
        );
        user.setId(id);
        log.debug("Пользователь сохранён в БД с id={}", id);
        return user;
    }

    @Override
    public User update(User user) {
        update(
                UPDATE,
                user.getEmail(),
                user.getLogin(),
                user.getName(),
                user.getBirthday() != null ? Date.valueOf(user.getBirthday()) : null,
                user.getId()
        );
        log.debug("Пользователь с id={} обновлён в БД", user.getId());
        return user;
    }

    @Override
    public void delete(Integer id) {
        delete(DELETE, id);
        log.debug("Пользователь с id={} удалён из БД", id);
    }

    @Override
    public List<User> findAll() {
        return findMany(FIND_ALL);
    }

    @Override
    public User findById(Integer id) {
        return findOne(FIND_BY_ID, id).orElse(null);
    }
}
