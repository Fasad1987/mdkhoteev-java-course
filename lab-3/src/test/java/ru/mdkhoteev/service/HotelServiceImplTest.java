package ru.mdkhoteev.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mdkhoteev.entity.HotelEntity;
import ru.mdkhoteev.exception.HotelNotFoundException;
import ru.mdkhoteev.repository.HotelRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HotelServiceImplTest {

    private static final int HOTEL_ID = 1;
    private static final String HOTEL_NAME = "Astoria";
    private static final int HOTEL_STARS = 5;
    private static final HotelEntity HOTEL = new HotelEntity(HOTEL_ID, HOTEL_NAME, HOTEL_STARS);

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelServiceImpl hotelService;

    @Test
    void saveReturnsIdFromRepository() {
        when(hotelRepository.save(HOTEL)).thenReturn(HOTEL_ID);

        int id = hotelService.save(HOTEL);

        assertEquals(HOTEL_ID, id);
        verify(hotelRepository).save(HOTEL);
    }

    @Test
    void saveRejectsBlankName() {
        HotelEntity invalid = new HotelEntity("  ", HOTEL_STARS);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> hotelService.save(invalid));

        assertTrue(e.getMessage().contains("Имя отеля"));
        verify(hotelRepository, never()).save(invalid);
    }

    @Test
    void saveRejectsStarsOutOfRange() {
        HotelEntity invalid = new HotelEntity(HOTEL_NAME, 0);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> hotelService.save(invalid));

        assertTrue(e.getMessage().contains("звёзд"));
        verify(hotelRepository, never()).save(invalid);
    }

    @Test
    void findByIdReturnsHotel() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(HOTEL);

        HotelEntity found = hotelService.findById(HOTEL_ID);

        assertEquals(HOTEL, found);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(null);

        HotelNotFoundException e = assertThrows(HotelNotFoundException.class,
                () -> hotelService.findById(HOTEL_ID));

        assertTrue(e.getMessage().contains(String.valueOf(HOTEL_ID)));
    }

    @Test
    void findByNameReturnsHotel() {
        when(hotelRepository.findByName(HOTEL_NAME)).thenReturn(HOTEL);

        HotelEntity found = hotelService.findByName(HOTEL_NAME);

        assertEquals(HOTEL, found);
    }

    @Test
    void findByNameThrowsWhenMissing() {
        when(hotelRepository.findByName(HOTEL_NAME)).thenReturn(null);

        HotelNotFoundException e = assertThrows(HotelNotFoundException.class,
                () -> hotelService.findByName(HOTEL_NAME));

        assertTrue(e.getMessage().contains(HOTEL_NAME));
    }

    @Test
    void findAllReturnsRepositoryList() {
        when(hotelRepository.findAll()).thenReturn(List.of(HOTEL));

        List<HotelEntity> hotels = hotelService.findAll();

        assertEquals(1, hotels.size());
        assertEquals(HOTEL, hotels.get(0));
    }

    @Test
    void updateCallsRepository() {
        when(hotelRepository.update(HOTEL)).thenReturn(true);

        hotelService.update(HOTEL);

        verify(hotelRepository).update(HOTEL);
    }

    @Test
    void updateThrowsWhenHotelMissing() {
        when(hotelRepository.update(HOTEL)).thenReturn(false);

        HotelNotFoundException e = assertThrows(HotelNotFoundException.class,
                () -> hotelService.update(HOTEL));

        assertTrue(e.getMessage().contains(String.valueOf(HOTEL_ID)));
    }

    @Test
    void updateRejectsInvalidStars() {
        HotelEntity invalid = new HotelEntity(HOTEL_ID, HOTEL_NAME, 10);

        assertThrows(IllegalArgumentException.class, () -> hotelService.update(invalid));
        verify(hotelRepository, never()).update(invalid);
    }

    @Test
    void deleteByIdCallsRepository() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(HOTEL);

        hotelService.deleteById(HOTEL_ID);

        verify(hotelRepository).deleteById(HOTEL_ID);
    }

    @Test
    void deleteByIdThrowsWhenHotelMissing() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(null);

        HotelNotFoundException e = assertThrows(HotelNotFoundException.class,
                () -> hotelService.deleteById(HOTEL_ID));

        assertTrue(e.getMessage().contains(String.valueOf(HOTEL_ID)));
        verify(hotelRepository, never()).deleteById(HOTEL_ID);
    }
}
