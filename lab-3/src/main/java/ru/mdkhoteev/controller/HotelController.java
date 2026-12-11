package ru.mdkhoteev.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mdkhoteev.entity.HotelEntity;
import ru.mdkhoteev.service.HotelService;

import java.util.List;

@RestController
@RequestMapping("/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @PostMapping
    public ResponseEntity<Integer> save(@RequestBody HotelEntity hotelEntity) {
        int id = hotelService.save(hotelEntity);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @GetMapping("/{id}")
    public HotelEntity findById(@PathVariable int id) {
        return hotelService.findById(id);
    }

    @GetMapping("/search")
    public HotelEntity findByName(@RequestParam String name) {
        return hotelService.findByName(name);
    }

    @GetMapping
    public List<HotelEntity> findAll() {
        return hotelService.findAll();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable int id,
                                       @RequestBody HotelEntity hotelEntity) {
        hotelEntity.setId(id);
        hotelService.update(hotelEntity);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable int id) {
        hotelService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
