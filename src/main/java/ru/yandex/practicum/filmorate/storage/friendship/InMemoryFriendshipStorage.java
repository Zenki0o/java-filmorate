package ru.yandex.practicum.filmorate.storage.friendship;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@Qualifier("inMemory")
public class InMemoryFriendshipStorage implements FriendshipStorage {

    private final Map<Integer, Set<Integer>> friendships = new HashMap<>();

    @Override
    public void addFriendship(Integer userId, Integer friendId) {
        friendships.computeIfAbsent(userId, id -> new HashSet<>()).add(friendId);
    }

    @Override
    public void removeFriendship(Integer userId, Integer friendId) {
        Set<Integer> userFriends = friendships.get(userId);
        if (userFriends != null) {
            userFriends.remove(friendId);
        }
    }

    @Override
    public Set<Integer> getFriendIds(Integer userId) {
        return friendships.getOrDefault(userId, Set.of());
    }
}
