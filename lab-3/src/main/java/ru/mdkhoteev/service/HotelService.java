package ru.mdkhoteev.service;

import ru.mdkhoteev.entity.HotelEntity;

import java.util.List;

public interface HotelService {

    int save(HotelEntity entity);

    HotelEntity findById(int id);

    HotelEntity findByName(String name);

    List<HotelEntity> findAll();

    void update(HotelEntity entity);

    void deleteById(int id);
}
