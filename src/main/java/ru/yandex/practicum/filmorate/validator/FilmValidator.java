package ru.yandex.practicum.filmorate.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.genre.GenreStorage;
import ru.yandex.practicum.filmorate.storage.mpa.MpaStorage;

import java.time.LocalDate;

@Slf4j
@Component
public class FilmValidator {

    private static final LocalDate CINEMA_BIRTHDAY = LocalDate.of(1895, 12, 28);

    private final GenreStorage genreStorage;
    private final MpaStorage mpaStorage;

    @Autowired
    public FilmValidator(@Qualifier("jdbc") GenreStorage genreStorage,
                         @Qualifier("jdbc") MpaStorage mpaStorage) {
        this.genreStorage = genreStorage;
        this.mpaStorage = mpaStorage;
    }

    public void validate(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.warn("Ошибка валидации фильма: {}", "Название фильма не может быть пустым.");
            throw new ValidationException("Название фильма не может быть пустым.");
        }
        if (film.getDescription() != null && film.getDescription().length() > 200) {
            log.warn("Ошибка валидации фильма: {}", "Максимальная длина описания — 200 символов.");
            throw new ValidationException("Максимальная длина описания — 200 символов.");
        }
        if (film.getReleaseDate() != null && film.getReleaseDate().isBefore(CINEMA_BIRTHDAY)) {
            log.warn("Ошибка валидации фильма: {}", "Дата релиза не может быть раньше 28 декабря 1895 года.");
            throw new ValidationException("Дата релиза не может быть раньше 28 декабря 1895 года.");
        }
        if (film.getDuration() == null || film.getDuration() <= 0) {
            log.warn("Ошибка валидации фильма: {}", "Продолжительность фильма должна быть положительным числом.");
            throw new ValidationException("Продолжительность фильма должна быть положительным числом.");
        }
        if (film.getGenres() != null) {
            for (Genre genre : film.getGenres()) {
                if (genre == null || genre.getId() == null) {
                    log.warn("Ошибка валидации фильма: {}", "Указан несуществующий жанр.");
                    throw new ValidationException("Указан несуществующий жанр.");
                }
                if (genreStorage.findById(genre.getId()) == null) {
                    log.warn("Жанр с id={} не найден", genre.getId());
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Жанр с указанным идентификатором не найден.");
                }
            }
        }
        if (film.getMpa() == null || film.getMpa().getId() == null) {
            log.warn("Ошибка валидации фильма: {}", "Указан несуществующий рейтинг MPA.");
            throw new ValidationException("Указан несуществующий рейтинг MPA.");
        }
        if (mpaStorage.findById(film.getMpa().getId()) == null) {
            log.warn("Рейтинг MPA с id={} не найден", film.getMpa().getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Рейтинг MPA с указанным идентификатором не найден.");
        }
    }
}
