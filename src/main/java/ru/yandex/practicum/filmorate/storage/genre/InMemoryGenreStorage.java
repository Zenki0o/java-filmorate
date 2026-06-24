package ru.yandex.practicum.filmorate.storage.genre;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Genre;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@Qualifier("inMemory")
public class InMemoryGenreStorage implements GenreStorage {

    private final Map<Integer, Genre> genres = new ConcurrentHashMap<>();

    public InMemoryGenreStorage() {
        saveGenre(1, "Комедия");
        saveGenre(2, "Драма");
        saveGenre(3, "Мультфильм");
        saveGenre(4, "Триллер");
        saveGenre(5, "Документальный");
        saveGenre(6, "Боевик");
    }

    private void saveGenre(int id, String name) {
        Genre genre = new Genre();
        genre.setId(id);
        genre.setName(name);
        genres.put(id, genre);
    }

    @Override
    public List<Genre> findAll() {
        log.debug("Запрошены все жанры из хранилища, найдено {} записей", genres.size());
        return new ArrayList<>(genres.values());
    }

    @Override
    public Genre findById(Integer id) {
        Genre genre = genres.get(id);
        if (genre == null) {
            log.debug("Жанр с id={} не найден в хранилище", id);
        }
        return genre;
    }
}
