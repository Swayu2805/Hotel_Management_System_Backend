package com.hotel.inventoryservice.controller;

import com.hotel.inventoryservice.dto.InventoryDTO;
import com.hotel.inventoryservice.dto.InventoryUpdateRequest;
import com.hotel.inventoryservice.entity.Inventory;
import com.hotel.inventoryservice.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<Inventory> createInventory(
            @RequestBody InventoryDTO dto) {
        return ResponseEntity.ok(inventoryService.createInventory(dto));
    }

    @GetMapping("/room/{roomId}")
    public ResponseEntity<Inventory> getByRoomId(@PathVariable Long roomId) {
        return ResponseEntity.ok(inventoryService.getByRoomId(roomId));
    }

    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<List<Inventory>> getByHotelId(@PathVariable Long hotelId) {
        return ResponseEntity.ok(inventoryService.getByHotelId(hotelId));
    }

    @GetMapping
    public ResponseEntity<List<Inventory>> getAll() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @PutMapping("/reserve")
    public ResponseEntity<Inventory> reserveRooms(
            @RequestBody InventoryUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.reserveRooms(request));
    }

    @PutMapping("/release")
    public ResponseEntity<Inventory> releaseRooms(
            @RequestBody InventoryUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.releaseRooms(request));
    }

    @GetMapping("/check/{roomId}")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long roomId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(
                inventoryService.checkAvailability(roomId, quantity));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Inventory Service is running!");
    }
}