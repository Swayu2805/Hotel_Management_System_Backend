package com.hotel.hotelservice.service;

import com.hotel.hotelservice.dto.HotelDTO;
import com.hotel.hotelservice.entity.Hotel;
import com.hotel.hotelservice.entity.Room;
import com.hotel.hotelservice.repository.HotelRepository;
import com.hotel.hotelservice.repository.RoomRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public HotelService(HotelRepository hotelRepository,
                        RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findByActiveTrue();
    }

    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Hotel not found with id: " + id));
    }

    public Hotel createHotel(HotelDTO dto) {
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setAddress(dto.getAddress());
        hotel.setCity(dto.getCity());
        hotel.setCountry(dto.getCountry());
        hotel.setStarRating(dto.getStarRating());
        hotel.setDescription(dto.getDescription());
        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(Long id, HotelDTO dto) {
        Hotel hotel = getHotelById(id);
        hotel.setName(dto.getName());
        hotel.setAddress(dto.getAddress());
        hotel.setCity(dto.getCity());
        hotel.setCountry(dto.getCountry());
        hotel.setStarRating(dto.getStarRating());
        hotel.setDescription(dto.getDescription());
        return hotelRepository.save(hotel);
    }

    public void deleteHotel(Long id) {
        Hotel hotel = getHotelById(id);
        hotel.setActive(false);
        hotelRepository.save(hotel);
    }

    public List<Hotel> searchByCity(String city) {
        return hotelRepository.findByCityAndActiveTrue(city);
    }

    public List<Room> getRoomsByHotel(Long hotelId) {
        return roomRepository.findByHotelId(hotelId);
    }
}