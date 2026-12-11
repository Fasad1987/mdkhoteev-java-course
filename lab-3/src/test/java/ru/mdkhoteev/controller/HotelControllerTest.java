package ru.mdkhoteev.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.mdkhoteev.entity.HotelEntity;
import ru.mdkhoteev.exception.HotelNotFoundException;
import ru.mdkhoteev.repository.ConnectionFactory;
import ru.mdkhoteev.repository.DatabaseMigrator;
import ru.mdkhoteev.service.HotelService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class HotelControllerTest {

    private static final int HOTEL_ID = 1;
    private static final String HOTEL_NAME = "Astoria";
    private static final int HOTEL_STARS = 5;
    private static final HotelEntity HOTEL = new HotelEntity(HOTEL_ID, HOTEL_NAME, HOTEL_STARS);
    private static final String HOTEL_JSON = "{\"name\":\"" + HOTEL_NAME + "\",\"stars\":" + HOTEL_STARS + "}";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private HotelService hotelService;

    @MockitoBean
    private ConnectionFactory connectionFactory;

    @MockitoBean
    private DatabaseMigrator databaseMigrator;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void saveReturnsCreatedId() throws Exception {
        when(hotelService.save(any(HotelEntity.class))).thenReturn(HOTEL_ID);

        mockMvc.perform(post("/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HOTEL_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string(String.valueOf(HOTEL_ID)));
    }

    @Test
    void saveReturnsBadRequestOnInvalidData() throws Exception {
        when(hotelService.save(any(HotelEntity.class)))
                .thenThrow(new IllegalArgumentException("Имя отеля не может быть пустым"));

        mockMvc.perform(post("/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HOTEL_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Имя отеля не может быть пустым"));
    }

    @Test
    void findByIdReturnsHotel() throws Exception {
        when(hotelService.findById(HOTEL_ID)).thenReturn(HOTEL);

        mockMvc.perform(get("/hotels/{id}", HOTEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(HOTEL_NAME))
                .andExpect(jsonPath("$.stars").value(HOTEL_STARS));
    }

    @Test
    void findByIdReturnsNotFound() throws Exception {
        when(hotelService.findById(HOTEL_ID))
                .thenThrow(new HotelNotFoundException("Отель с id " + HOTEL_ID + " не найден"));

        mockMvc.perform(get("/hotels/{id}", HOTEL_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void findByNameReturnsHotel() throws Exception {
        when(hotelService.findByName(HOTEL_NAME)).thenReturn(HOTEL);

        mockMvc.perform(get("/hotels/search").param("name", HOTEL_NAME))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(HOTEL_ID));
    }

    @Test
    void findAllReturnsList() throws Exception {
        when(hotelService.findAll()).thenReturn(List.of(HOTEL));

        mockMvc.perform(get("/hotels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value(HOTEL_NAME));
    }

    @Test
    void updateReturnsNoContentAndPassesId() throws Exception {
        mockMvc.perform(put("/hotels/{id}", HOTEL_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(HOTEL_JSON))
                .andExpect(status().isNoContent());

        ArgumentCaptor<HotelEntity> captor = ArgumentCaptor.forClass(HotelEntity.class);
        verify(hotelService).update(captor.capture());
        assertEquals(HOTEL_ID, captor.getValue().getId());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/hotels/{id}", HOTEL_ID))
                .andExpect(status().isNoContent());

        verify(hotelService).deleteById(HOTEL_ID);
    }

    @Test
    void deleteReturnsNotFound() throws Exception {
        doThrow(new HotelNotFoundException("Отель с id " + HOTEL_ID + " не найден"))
                .when(hotelService).deleteById(HOTEL_ID);

        mockMvc.perform(delete("/hotels/{id}", HOTEL_ID))
                .andExpect(status().isNotFound());
    }
}
