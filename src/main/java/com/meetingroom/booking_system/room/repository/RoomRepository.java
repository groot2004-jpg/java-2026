package com.meetingroom.booking_system.room.repository;

import com.meetingroom.booking_system.room.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long>, JpaSpecificationExecutor<Room> {

    @Query("SELECT r FROM Room r WHERE r.capacity >= :capacity")
    List<Room> findByCapacityGreaterThanEqual(@Param("capacity") Integer capacity);

    List<Room> findByCapacityBetween(Integer min, Integer max);

    @Query("SELECT DISTINCT r FROM Room r JOIN r.equipmentList e WHERE e.type = :type")
    List<Room> findByEquipmentType(@Param("type") String type);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    @Query(value = """
            SELECT r.* FROM rooms r
            WHERE (
                SELECT COUNT(b.id) FROM bookings b
                WHERE b.room_id = r.id AND b.status = 'CONFIRMED'
            ) = (
                SELECT MAX(active_count) FROM (
                    SELECT COUNT(b2.id) AS active_count FROM bookings b2
                    WHERE b2.status = 'CONFIRMED'
                    GROUP BY b2.room_id
                ) AS counts
            )
            """, nativeQuery = true)
    List<Room> findRoomsWithMaxActiveBookings();
}
