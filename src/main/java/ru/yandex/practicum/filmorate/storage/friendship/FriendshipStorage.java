package ru.yandex.practicum.filmorate.storage.friendship;

import java.util.Set;

public interface FriendshipStorage {

    void addFriendship(Integer userId, Integer friendId);

    void removeFriendship(Integer userId, Integer friendId);

    Set<Integer> getFriendIds(Integer userId);
}
