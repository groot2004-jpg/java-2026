package com.meetingroom.booking_system.equipment.repository;

import com.meetingroom.booking_system.equipment.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    @Query("SELECT e FROM Equipment e WHERE e.type = :type")
    List<Equipment> findByType(@Param("type") String type);

    @Query("SELECT e FROM Equipment e JOIN e.rooms r WHERE r.id = :roomId")
    List<Equipment> findByRoomId(@Param("roomId") Long roomId);
}
