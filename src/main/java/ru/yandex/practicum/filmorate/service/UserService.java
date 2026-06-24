package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;
import ru.yandex.practicum.filmorate.validator.UserValidator;
import ru.yandex.practicum.filmorate.storage.friendship.FriendshipStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService {

    private final UserStorage userStorage;
    private final UserValidator userValidator;
    private final FriendshipStorage friendshipStorage;

    @Autowired
    public UserService(@Qualifier("jdbc") UserStorage userStorage,
                       UserValidator userValidator,
                       @Qualifier("jdbc") FriendshipStorage friendshipStorage) {
        this.userStorage = userStorage;
        this.userValidator = userValidator;
        this.friendshipStorage = friendshipStorage;
    }

    public User create(User user) {
        userValidator.validate(user);
        userValidator.applyDisplayNameFallback(user);
        User created = userStorage.add(user);
        log.info("Создан пользователь с id={}", created.getId());
        return created;
    }

    public User update(User user) {
        userValidator.validate(user);
        userValidator.applyDisplayNameFallback(user);
        getById(user.getId());
        User updated = userStorage.update(user);
        log.info("Обновлён пользователь с id={}", updated.getId());
        return updated;
    }

    public List<User> findAll() {
        return userStorage.findAll();
    }

    public User getById(Integer id) {
        User user = userStorage.findById(id);
        if (user == null) {
            log.warn("Пользователь с id={} не найден", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с указанным идентификатором не найден.");
        }
        return user;
    }

    public void addFriend(Integer userId, Integer friendId) {
        if (userId.equals(friendId)) {
            log.warn("Попытка добавить пользователя id={} в друзья самому себе", userId);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя добавить самого себя в друзья.");
        }
        getById(userId);
        getById(friendId);
        friendshipStorage.addFriendship(userId, friendId);
        log.info("Пользователь с id={} добавил в друзья пользователя с id={}", userId, friendId);
    }

    public void removeFriend(Integer userId, Integer friendId) {
        getById(userId);
        getById(friendId);
        Set<Integer> userFriends = friendshipStorage.getFriendIds(userId);
        if (!userFriends.contains(friendId)) {
            log.debug("Пользователь id={} не является другом пользователя id={}, удаление пропущено", friendId, userId);
            return;
        }
        friendshipStorage.removeFriendship(userId, friendId);
        log.info("Пользователь с id={} удалил из друзей пользователя с id={}", userId, friendId);
    }

    public List<User> getFriends(Integer userId) {
        getById(userId);
        Set<Integer> friendIds = friendshipStorage.getFriendIds(userId);
        log.debug("Запрошен список друзей пользователя id={}, найдено {} друзей", userId, friendIds.size());
        return friendIds.stream()
                .map(userStorage::findById)
                .sorted(Comparator.comparing(User::getId))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<User> getCommonFriends(Integer userId, Integer otherId) {
        getById(userId);
        getById(otherId);
        Set<Integer> userFriends = friendshipStorage.getFriendIds(userId);
        Set<Integer> otherFriends = friendshipStorage.getFriendIds(otherId);
        List<User> commonFriends = userFriends.stream()
                .filter(otherFriends::contains)
                .map(userStorage::findById)
                .sorted(Comparator.comparing(User::getId))
                .collect(Collectors.toCollection(ArrayList::new));
        log.debug("Запрошены общие друзья пользователей id={} и id={}, найдено {} общих друзей",
                userId, otherId, commonFriends.size());
        return commonFriends;
    }
}
