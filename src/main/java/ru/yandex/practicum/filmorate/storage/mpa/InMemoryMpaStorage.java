package ru.yandex.practicum.filmorate.storage.mpa;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@Qualifier("inMemory")
public class InMemoryMpaStorage implements MpaStorage {

    private final Map<Integer, Mpa> mpas = new ConcurrentHashMap<>();

    public InMemoryMpaStorage() {
        saveMpa(1, "G");
        saveMpa(2, "PG");
        saveMpa(3, "PG-13");
        saveMpa(4, "R");
        saveMpa(5, "NC-17");
    }

    private void saveMpa(int id, String name) {
        Mpa mpa = new Mpa();
        mpa.setId(id);
        mpa.setName(name);
        mpas.put(id, mpa);
    }

    @Override
    public List<Mpa> findAll() {
        log.debug("Запрошены все рейтинги MPA из хранилища, найдено {} записей", mpas.size());
        return new ArrayList<>(mpas.values());
    }

    @Override
    public Mpa findById(Integer id) {
        Mpa mpa = mpas.get(id);
        if (mpa == null) {
            log.debug("Рейтинг MPA с id={} не найден в хранилище", id);
        }
        return mpa;
    }
}
