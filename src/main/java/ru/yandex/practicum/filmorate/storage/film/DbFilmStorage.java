package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.base.BaseStorage;
import ru.yandex.practicum.filmorate.storage.mappers.FilmRowMapper;

import java.sql.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Repository
@Qualifier("jdbc")
public class DbFilmStorage extends BaseStorage<Film> implements FilmStorage {

    private static final String FIND_ALL = "SELECT * FROM films";
    private static final String FIND_BY_ID = "SELECT * FROM films WHERE film_id = ?";
    private static final String INSERT = """
            INSERT INTO films (name, description, release_date, duration, rating_id)
            VALUES (?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
            UPDATE films
            SET name = ?, description = ?, release_date = ?, duration = ?, rating_id = ?
            WHERE film_id = ?
            """;
    private static final String DELETE_FILM = "DELETE FROM films WHERE film_id = ?";
    private static final String DELETE_LIKES = "DELETE FROM likes WHERE film_id = ?";
    private static final String DELETE_GENRES = "DELETE FROM film_genres WHERE film_id = ?";
    private static final String INSERT_GENRE = "INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)";
    private static final String FIND_GENRE_IDS = "SELECT genre_id FROM film_genres WHERE film_id = ? ORDER BY genre_id";
    private static final String FIND_LIKE_IDS = "SELECT user_id FROM likes WHERE film_id = ?";
    private static final String INSERT_LIKE = "INSERT INTO likes (film_id, user_id) VALUES (?, ?)";
    private static final String DELETE_LIKE = "DELETE FROM likes WHERE film_id = ? AND user_id = ?";

    public DbFilmStorage(JdbcTemplate jdbc, FilmRowMapper mapper) {
        super(jdbc, mapper);
    }

    @Override
    public Film add(Film film) {
        int id = insert(
                INSERT,
                film.getName(),
                film.getDescription(),
                Date.valueOf(film.getReleaseDate()),
                film.getDuration(),
                film.getMpa().getId()
        );
        film.setId(id);
        saveGenres(id, film.getGenres());
        film.setLikes(new HashSet<>());
        log.debug("Фильм сохранён в БД с id={}", id);
        return film;
    }

    @Override
    public Film update(Film film) {
        update(
                UPDATE,
                film.getName(),
                film.getDescription(),
                Date.valueOf(film.getReleaseDate()),
                film.getDuration(),
                film.getMpa().getId(),
                film.getId()
        );
        delete(DELETE_GENRES, film.getId());
        saveGenres(film.getId(), film.getGenres());
        log.debug("Фильм с id={} обновлён в БД", film.getId());
        return film;
    }

    @Override
    public void delete(Integer id) {
        delete(DELETE_LIKES, id);
        delete(DELETE_GENRES, id);
        delete(DELETE_FILM, id);
        log.debug("Фильм с id={} удалён из БД", id);
    }

    @Override
    public List<Film> findAll() {
        return findMany(FIND_ALL).stream().map(this::enrichFilm).toList();
    }

    @Override
    public Film findById(Integer id) {
        return findOne(FIND_BY_ID, id).map(this::enrichFilm).orElse(null);
    }

    @Override
    public void addLike(Integer filmId, Integer userId) {
        update(INSERT_LIKE, filmId, userId);
        log.debug("Лайк пользователя id={} фильму id={} сохранён в БД", userId, filmId);
    }

    @Override
    public void removeLike(Integer filmId, Integer userId) {
        delete(DELETE_LIKE, filmId, userId);
        log.debug("Лайк пользователя id={} у фильма id={} удалён из БД", userId, filmId);
    }

    private Film enrichFilm(Film film) {
        film.setGenres(loadGenres(film.getId()));
        film.setLikes(loadLikes(film.getId()));
        return film;
    }

    private Set<Genre> loadGenres(int filmId) {
        List<Integer> genreIds = jdbc.query(FIND_GENRE_IDS, (rs, rowNum) -> rs.getInt("genre_id"), filmId);
        Set<Genre> genres = new LinkedHashSet<>();
        for (Integer genreId : genreIds) {
            Genre genre = new Genre();
            genre.setId(genreId);
            genres.add(genre);
        }
        return genres;
    }

    private Set<Integer> loadLikes(int filmId) {
        List<Integer> userIds = jdbc.query(FIND_LIKE_IDS, (rs, rowNum) -> rs.getInt("user_id"), filmId);
        return new HashSet<>(userIds);
    }

    private void saveGenres(int filmId, Set<Genre> genres) {
        if (genres == null || genres.isEmpty()) {
            return;
        }
        jdbc.batchUpdate(
                INSERT_GENRE,
                genres,
                genres.size(),
                (ps, genre) -> {
                    ps.setInt(1, filmId);
                    ps.setInt(2, genre.getId());
                }
        );
    }
}
