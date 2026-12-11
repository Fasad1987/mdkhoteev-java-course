package ru.mdkhoteev.service;

import org.springframework.stereotype.Service;
import ru.mdkhoteev.entity.HotelEntity;
import ru.mdkhoteev.exception.HotelNotFoundException;
import ru.mdkhoteev.repository.HotelRepository;

import java.util.List;

@Service
public class ImplHotelService implements HotelService {

    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;

    private final HotelRepository hotelRepository;

    public ImplHotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Override
    public int save(HotelEntity entity) {
        validate(entity);
        return hotelRepository.save(entity);
    }

    @Override
    public HotelEntity findById(int id) {
        HotelEntity hotel = hotelRepository.findById(id);
        if (hotel == null) {
            throw new HotelNotFoundException("Отель с id " + id + " не найден");
        }
        return hotel;
    }

    @Override
    public HotelEntity findByName(String name) {
        HotelEntity hotel = hotelRepository.findByName(name);
        if (hotel == null) {
            throw new HotelNotFoundException("Отель с именем " + name + " не найден");
        }
        return hotel;
    }

    @Override
    public List<HotelEntity> findAll() {
        return hotelRepository.findAll();
    }

    @Override
    public void update(HotelEntity entity) {
        validate(entity);
        if (!hotelRepository.update(entity)) {
            throw new HotelNotFoundException("Отель с id " + entity.getId() + " не найден");
        }
    }

    @Override
    public void deleteById(int id) {
        if (hotelRepository.findById(id) == null) {
            throw new HotelNotFoundException("Отель с id " + id + " не найден");
        }
        hotelRepository.deleteById(id);
    }

    private void validate(HotelEntity entity) {
        if (entity.getName() == null || entity.getName().isBlank()) {
            throw new IllegalArgumentException("Имя отеля не может быть пустым");
        }
        if (entity.getStars() < MIN_STARS || entity.getStars() > MAX_STARS) {
            throw new IllegalArgumentException(
                    "Количество звёзд должно быть от " + MIN_STARS + " до " + MAX_STARS
            );
        }
    }
}
