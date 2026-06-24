package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.genre.GenreStorage;
import ru.yandex.practicum.filmorate.storage.mpa.MpaStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;
import ru.yandex.practicum.filmorate.validator.FilmValidator;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FilmService {

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;
    private final GenreStorage genreStorage;
    private final MpaStorage mpaStorage;
    private final FilmValidator filmValidator;

    @Autowired
    public FilmService(@Qualifier("jdbc") FilmStorage filmStorage,
                       @Qualifier("jdbc") UserStorage userStorage,
                       @Qualifier("jdbc") GenreStorage genreStorage,
                       @Qualifier("jdbc") MpaStorage mpaStorage,
                       FilmValidator filmValidator) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
        this.genreStorage = genreStorage;
        this.mpaStorage = mpaStorage;
        this.filmValidator = filmValidator;
    }

    public Film create(Film film) {
        filmValidator.validate(film);
        fillFilm(film);
        Film created = filmStorage.add(film);
        log.info("Добавлен фильм с id={}", created.getId());
        return created;
    }

    public Film update(Film film) {
        filmValidator.validate(film);
        Film existingFilm = getById(film.getId());
        film.setLikes(existingFilm.getLikes());
        fillFilm(film);
        Film updated = filmStorage.update(film);
        log.info("Обновлён фильм с id={}", updated.getId());
        return updated;
    }

    public List<Film> findAll() {
        return filmStorage.findAll().stream()
                .peek(this::fillFilm)
                .collect(Collectors.toList());
    }

    public Film getById(Integer id) {
        Film film = filmStorage.findById(id);
        if (film == null) {
            log.warn("Фильм с id={} не найден", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильм с указанным идентификатором не найден.");
        }
        fillFilm(film);
        return film;
    }

    public void addLike(Integer filmId, Integer userId) {
        Film film = getById(filmId);
        if (userStorage.findById(userId) == null) {
            log.warn("Пользователь с id={} не найден", userId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с указанным идентификатором не найден.");
        }
        if (film.getLikes().contains(userId)) {
            log.warn("Пользователь id={} уже поставил лайк фильму id={}", userId, filmId);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пользователь уже поставил лайк этому фильму.");
        }
        filmStorage.addLike(filmId, userId);
        log.info("Пользователь с id={} поставил лайк фильму с id={}", userId, filmId);
    }

    public void removeLike(Integer filmId, Integer userId) {
        Film film = getById(filmId);
        if (userStorage.findById(userId) == null) {
            log.warn("Пользователь с id={} не найден", userId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь с указанным идентификатором не найден.");
        }
        if (!film.getLikes().contains(userId)) {
            log.debug("Пользователь id={} не ставил лайк фильму id={}, удаление пропущено", userId, filmId);
            return;
        }
        filmStorage.removeLike(filmId, userId);
        log.info("Пользователь с id={} удалил лайк у фильма с id={}", userId, filmId);
    }

    public List<Film> getPopularFilms(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Передан отрицательный параметр count.");
        }
        List<Film> popularFilms = filmStorage.findAll().stream()
                .peek(this::fillFilm)
                .sorted(Comparator.comparing(Film::getLikesCount).reversed()
                        .thenComparing(Film::getId))
                .limit(count)
                .collect(Collectors.toList());
        log.debug("Запрошен список популярных фильмов (count={}), возвращено {} фильмов", count, popularFilms.size());
        return popularFilms;
    }

    private void fillFilm(Film film) {
        fillGenres(film);
        fillMpa(film);
    }

    private void fillGenres(Film film) {
        if (film.getGenres() == null || film.getGenres().isEmpty()) {
            film.setGenres(new LinkedHashSet<>());
            return;
        }
        Set<Genre> genres = film.getGenres().stream()
                .map(genre -> genreStorage.findById(genre.getId()))
                .sorted(Comparator.comparing(Genre::getId))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        film.setGenres(genres);
    }

    private void fillMpa(Film film) {
        film.setMpa(mpaStorage.findById(film.getMpa().getId()));
    }
}
