package com.meetingroom.booking_system.room.service;

import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.room.specification.RoomSpecification;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public List<Room> findAll(RoomFilter filter) {
        log.debug("Finding all rooms with filter: {}", filter);
        return roomRepository.findAll(RoomSpecification.build(filter));
    }

    @Transactional(readOnly = true)
    public Page<Room> findAll(RoomFilter filter, Pageable pageable) {
        log.debug("Finding rooms with filter: {} and pageable: {}", filter, pageable);
        return roomRepository.findAll(RoomSpecification.build(filter), pageable);
    }

    @Transactional(readOnly = true)
    public Room findById(Long id) {
        log.debug("Finding room by id: {}", id);
        return roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Room not found with id: {}", id);
                    return new EntityNotFoundException("Room not found with id: " + id);
                });
    }

    public Room save(Room room) {
        log.info("Saving room: {}", room.getName());
        return roomRepository.save(room);
    }

    public void delete(Long id) {
        log.info("Deleting room with id: {}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cannot delete: room not found with id: {}", id);
                    return new EntityNotFoundException("Room not found with id: " + id);
                });
        roomRepository.delete(room);
        log.info("Room with id {} deleted successfully", id);
    }
}
