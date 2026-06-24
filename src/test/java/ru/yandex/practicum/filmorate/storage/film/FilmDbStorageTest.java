package ru.yandex.practicum.filmorate.storage.film;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.mappers.FilmRowMapper;
import ru.yandex.practicum.filmorate.storage.mappers.UserRowMapper;
import ru.yandex.practicum.filmorate.storage.user.DbUserStorage;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase
@Import({DbFilmStorage.class, FilmRowMapper.class, DbUserStorage.class, UserRowMapper.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class FilmDbStorageTest {

    private final DbFilmStorage filmStorage;
    private final DbUserStorage userStorage;

    private Film testFilm;
    private User testUser;

    @BeforeEach
    void setUp() {
        Mpa mpa = new Mpa();
        mpa.setId(1);

        Genre comedy = new Genre();
        comedy.setId(1);
        Genre drama = new Genre();
        drama.setId(2);
        Set<Genre> genres = new LinkedHashSet<>();
        genres.add(comedy);
        genres.add(drama);

        testFilm = new Film();
        testFilm.setName("Test Film");
        testFilm.setDescription("Test description");
        testFilm.setReleaseDate(LocalDate.of(2000, 1, 1));
        testFilm.setDuration(120);
        testFilm.setMpa(mpa);
        testFilm.setGenres(genres);

        testUser = new User();
        testUser.setEmail("filmuser@mail.ru");
        testUser.setLogin("filmuser");
        testUser.setName("Film User");
        testUser.setBirthday(LocalDate.of(1990, 1, 1));
    }

    @Test
    void add() {
        Film saved = filmStorage.add(testFilm);

        assertThat(saved.getId()).isPositive();
        assertThat(saved.getGenres()).hasSize(2);
        assertThat(saved.getLikes()).isEmpty();
    }

    @Test
    void findById() {
        Film saved = filmStorage.add(testFilm);

        Film found = filmStorage.findById(saved.getId());

        assertThat(found)
                .isNotNull()
                .hasFieldOrPropertyWithValue("name", "Test Film")
                .hasFieldOrPropertyWithValue("description", "Test description")
                .hasFieldOrPropertyWithValue("duration", 120);
        assertThat(found.getMpa().getId()).isEqualTo(1);
        assertThat(found.getGenres()).extracting(Genre::getId).containsExactlyInAnyOrder(1, 2);
    }

    @Test
    void findById_notFound() {
        assertThat(filmStorage.findById(999)).isNull();
    }

    @Test
    void findAll() {
        filmStorage.add(testFilm);

        List<Film> films = filmStorage.findAll();

        assertThat(films).hasSize(1);
        assertThat(films.get(0).getGenres()).hasSize(2);
    }

    @Test
    void update() {
        Film saved = filmStorage.add(testFilm);
        saved.setName("Updated Film");
        saved.setDescription("Updated description");
        saved.setDuration(150);

        Genre thriller = new Genre();
        thriller.setId(4);
        saved.setGenres(new LinkedHashSet<>(Set.of(thriller)));

        filmStorage.update(saved);

        Film updated = filmStorage.findById(saved.getId());
        assertThat(updated)
                .hasFieldOrPropertyWithValue("name", "Updated Film")
                .hasFieldOrPropertyWithValue("description", "Updated description")
                .hasFieldOrPropertyWithValue("duration", 150);
        assertThat(updated.getGenres()).extracting(Genre::getId).containsExactly(4);
    }

    @Test
    void delete() {
        Film saved = filmStorage.add(testFilm);

        filmStorage.delete(saved.getId());

        assertThat(filmStorage.findById(saved.getId())).isNull();
    }

    @Test
    void addLike() {
        Film saved = filmStorage.add(testFilm);
        User user = userStorage.add(testUser);

        filmStorage.addLike(saved.getId(), user.getId());

        Film found = filmStorage.findById(saved.getId());
        assertThat(found.getLikes()).contains(user.getId());
        assertThat(found.getLikesCount()).isEqualTo(1);
    }

    @Test
    void removeLike() {
        Film saved = filmStorage.add(testFilm);
        User user = userStorage.add(testUser);
        filmStorage.addLike(saved.getId(), user.getId());

        filmStorage.removeLike(saved.getId(), user.getId());

        Film found = filmStorage.findById(saved.getId());
        assertThat(found.getLikes()).isEmpty();
    }

}
