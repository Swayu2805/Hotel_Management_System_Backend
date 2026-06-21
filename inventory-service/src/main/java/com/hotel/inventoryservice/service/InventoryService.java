package com.hotel.inventoryservice.service;

import com.hotel.inventoryservice.dto.InventoryDTO;
import com.hotel.inventoryservice.dto.InventoryUpdateRequest;
import com.hotel.inventoryservice.entity.Inventory;
import com.hotel.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public Inventory createInventory(InventoryDTO dto) {
        Inventory inventory = new Inventory();
        inventory.setHotelId(dto.getHotelId());
        inventory.setRoomId(dto.getRoomId());
        inventory.setTotalUnits(dto.getTotalUnits());
        inventory.setAvailableUnits(dto.getTotalUnits());
        return inventoryRepository.save(inventory);
    }

    public Inventory getByRoomId(Long roomId) {
        return inventoryRepository.findByRoomId(roomId)
                .orElseThrow(() ->
                        new RuntimeException("Inventory not found for room: " + roomId));
    }

    public List<Inventory> getByHotelId(Long hotelId) {
        return inventoryRepository.findByHotelId(hotelId);
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // Booking hone par rooms kam karna
    public Inventory reserveRooms(InventoryUpdateRequest request) {
        Inventory inventory = getByRoomId(request.getRoomId());

        if (inventory.getAvailableUnits() < request.getQuantity()) {
            throw new RuntimeException("Not enough rooms available! Available: "
                    + inventory.getAvailableUnits());
        }

        inventory.setAvailableUnits(
                inventory.getAvailableUnits() - request.getQuantity());
        return inventoryRepository.save(inventory);
    }

    // Booking cancel hone par rooms wapas badhana
    public Inventory releaseRooms(InventoryUpdateRequest request) {
        Inventory inventory = getByRoomId(request.getRoomId());

        int newAvailable = inventory.getAvailableUnits() + request.getQuantity();
        if (newAvailable > inventory.getTotalUnits()) {
            newAvailable = inventory.getTotalUnits();
        }

        inventory.setAvailableUnits(newAvailable);
        return inventoryRepository.save(inventory);
    }

    public boolean checkAvailability(Long roomId, Integer quantity) {
        Inventory inventory = getByRoomId(roomId);
        return inventory.getAvailableUnits() >= quantity;
    }
}