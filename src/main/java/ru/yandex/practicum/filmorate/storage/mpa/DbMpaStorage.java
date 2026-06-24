package ru.yandex.practicum.filmorate.storage.mpa;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.storage.base.BaseStorage;
import ru.yandex.practicum.filmorate.storage.mappers.MpaRowMapper;

import java.util.List;

@Slf4j
@Repository
@Qualifier("jdbc")
public class DbMpaStorage extends BaseStorage<Mpa> implements MpaStorage {

    private static final String FIND_ALL = "SELECT * FROM mpa_rating ORDER BY rating_id";
    private static final String FIND_BY_ID = "SELECT * FROM mpa_rating WHERE rating_id = ?";

    public DbMpaStorage(JdbcTemplate jdbc, MpaRowMapper mapper) {
        super(jdbc, mapper);
    }

    @Override
    public List<Mpa> findAll() {
        return findMany(FIND_ALL);
    }

    @Override
    public Mpa findById(Integer id) {
        return findOne(FIND_BY_ID, id).orElse(null);
    }
}
