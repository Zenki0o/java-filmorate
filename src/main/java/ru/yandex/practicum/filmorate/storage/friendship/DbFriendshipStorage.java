package ru.yandex.practicum.filmorate.storage.friendship;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
@Qualifier("jdbc")
@RequiredArgsConstructor
public class DbFriendshipStorage implements FriendshipStorage {

    private static final String INSERT = """
            INSERT INTO friendship (user_id, friend_id)
            SELECT ?, ?
            WHERE NOT EXISTS (
                SELECT 1 FROM friendship WHERE user_id = ? AND friend_id = ?
            )
            """;
    private static final String DELETE = "DELETE FROM friendship WHERE user_id = ? AND friend_id = ?";
    private static final String FIND_FRIENDS = "SELECT friend_id FROM friendship WHERE user_id = ?";

    private final JdbcTemplate jdbc;

    @Override
    public void addFriendship(Integer userId, Integer friendId) {
        jdbc.update(INSERT, userId, friendId, userId, friendId);
    }

    @Override
    public void removeFriendship(Integer userId, Integer friendId) {
        jdbc.update(DELETE, userId, friendId);
    }

    @Override
    public Set<Integer> getFriendIds(Integer userId) {
        List<Integer> friendIds = jdbc.query(FIND_FRIENDS, (rs, rowNum) -> rs.getInt("friend_id"), userId);
        return new HashSet<>(friendIds);
    }
}
