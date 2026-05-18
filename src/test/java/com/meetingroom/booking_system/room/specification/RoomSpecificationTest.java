package com.meetingroom.booking_system.room.specification;

import com.meetingroom.booking_system.equipment.entity.Equipment;
import com.meetingroom.booking_system.equipment.repository.EquipmentRepository;
import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RoomSpecificationTest {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @BeforeEach
    void setUp() {
        roomRepository.deleteAll();
        equipmentRepository.deleteAll();
    }

    // ─── hasName ─────────────────────────────────────────────────────────────

    @Test
    void hasName_findsRoomByPartialNameCaseInsensitive() {
        Room conferenceRoom = createRoom("Conference Hall A", 10);
        Room meetingRoom = createRoom("Meeting Room B", 5);
        roomRepository.saveAll(List.of(conferenceRoom, meetingRoom));

        List<Room> result = roomRepository.findAll(RoomSpecification.hasName("conference"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Conference Hall A");
    }

    @Test
    void hasName_withNull_returnsAllRooms() {
        roomRepository.saveAll(List.of(
                createRoom("Conference Hall A", 10),
                createRoom("Meeting Room B", 5)
        ));

        List<Room> result = roomRepository.findAll(RoomSpecification.hasName(null));

        assertThat(result).hasSize(2);
    }

    @Test
    void hasName_withEmptyString_returnsAllRooms() {
        roomRepository.saveAll(List.of(
                createRoom("Conference Hall A", 10),
                createRoom("Meeting Room B", 5)
        ));

        List<Room> result = roomRepository.findAll(RoomSpecification.hasName(""));

        assertThat(result).hasSize(2);
    }

    // ─── hasMinCapacity ───────────────────────────────────────────────────────

    @Test
    void hasMinCapacity_returnsRoomsWithCapacityGreaterOrEqual() {
        roomRepository.saveAll(List.of(
                createRoom("Room 5", 5),
                createRoom("Room 10", 10),
                createRoom("Room 20", 20)
        ));

        List<Room> result = roomRepository.findAll(RoomSpecification.hasMinCapacity(10));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Room::getCapacity)
                .allSatisfy(capacity -> assertThat(capacity).isGreaterThanOrEqualTo(10));
    }

    // ─── hasMaxCapacity ───────────────────────────────────────────────────────

    @Test
    void hasMaxCapacity_returnsRoomsWithCapacityLessOrEqual() {
        roomRepository.saveAll(List.of(
                createRoom("Room 5", 5),
                createRoom("Room 10", 10),
                createRoom("Room 20", 20)
        ));

        List<Room> result = roomRepository.findAll(RoomSpecification.hasMaxCapacity(10));

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Room::getCapacity)
                .allSatisfy(capacity -> assertThat(capacity).isLessThanOrEqualTo(10));
    }

    // ─── hasEquipmentType ────────────────────────────────────────────────────

    @Test
    void hasEquipmentType_returnsOnlyRoomsWithMatchingEquipmentType() {
        Equipment projector = createEquipment("Projector", "PROJECTOR");
        Equipment whiteboard = createEquipment("Whiteboard", "WHITEBOARD");
        equipmentRepository.saveAll(List.of(projector, whiteboard));

        Room roomA = createRoom("Room A", 10);
        roomA.getEquipmentList().add(projector);
        roomRepository.save(roomA);

        Room roomB = createRoom("Room B", 10);
        roomB.getEquipmentList().add(whiteboard);
        roomRepository.save(roomB);

        List<Room> result = roomRepository.findAll(RoomSpecification.hasEquipmentType("PROJECTOR"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Room A");
    }

    @Test
    void hasEquipmentType_withNull_returnsAllRooms() {
        Equipment projector = createEquipment("Projector", "PROJECTOR");
        equipmentRepository.save(projector);

        Room roomA = createRoom("Room A", 10);
        roomA.getEquipmentList().add(projector);
        roomRepository.save(roomA);

        Room roomB = createRoom("Room B", 5);
        roomRepository.save(roomB);

        List<Room> result = roomRepository.findAll(RoomSpecification.hasEquipmentType(null));

        assertThat(result).hasSize(2);
    }

    // ─── build(filter) ───────────────────────────────────────────────────────

    @Test
    void build_combinedFilter_returnsOnlyMatchingRooms() {
        roomRepository.saveAll(List.of(
                createRoom("Conference Room A", 15),
                createRoom("Conference Room B", 5),
                createRoom("Meeting Hall", 20)
        ));

        RoomFilter filter = new RoomFilter("Conference", 10, null, null);
        List<Room> result = roomRepository.findAll(RoomSpecification.build(filter));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Conference Room A");
    }

    @Test
    void build_withNullFilter_returnsAllRooms() {
        roomRepository.saveAll(List.of(
                createRoom("Room Alpha", 10),
                createRoom("Room Beta", 20),
                createRoom("Room Gamma", 30)
        ));

        List<Room> result = roomRepository.findAll(RoomSpecification.build(null));

        assertThat(result).hasSize(3);
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private Room createRoom(String name, int capacity) {
        Room room = new Room();
        room.setName(name);
        room.setCapacity(capacity);
        return room;
    }

    private Equipment createEquipment(String name, String type) {
        Equipment equipment = new Equipment();
        equipment.setName(name);
        equipment.setType(type);
        return equipment;
    }
}
