package com.meetingroom.booking_system.equipment.repository;

import com.meetingroom.booking_system.equipment.entity.Equipment;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EquipmentRepositoryTest {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private RoomRepository roomRepository;

    private Room conferenceRoom;
    private Room boardRoom;
    private Equipment projector;
    private Equipment webcam;
    private Equipment whiteboard;

    @BeforeEach
    void setUp() {
        roomRepository.deleteAll();
        equipmentRepository.deleteAll();

        projector = new Equipment();
        projector.setName("Epson EB-X41");
        projector.setType("PROJECTOR");
        equipmentRepository.save(projector);

        webcam = new Equipment();
        webcam.setName("Logitech C920");
        webcam.setType("WEBCAM");
        equipmentRepository.save(webcam);

        whiteboard = new Equipment();
        whiteboard.setName("Smart Board 7000");
        whiteboard.setType("WHITEBOARD");
        equipmentRepository.save(whiteboard);

        Equipment secondProjector = new Equipment();
        secondProjector.setName("BenQ MH550");
        secondProjector.setType("PROJECTOR");
        equipmentRepository.save(secondProjector);

        conferenceRoom = new Room();
        conferenceRoom.setName("Conference Room A");
        conferenceRoom.setCapacity(12);
        conferenceRoom.getEquipmentList().add(projector);
        conferenceRoom.getEquipmentList().add(webcam);
        roomRepository.save(conferenceRoom);

        boardRoom = new Room();
        boardRoom.setName("Board Room");
        boardRoom.setCapacity(20);
        boardRoom.getEquipmentList().add(whiteboard);
        boardRoom.getEquipmentList().add(secondProjector);
        roomRepository.save(boardRoom);
    }

    @Test
    void findByType_returnsAllEquipmentOfGivenType() {
        List<Equipment> result = equipmentRepository.findByType("PROJECTOR");

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Equipment::getType)
                .containsOnly("PROJECTOR");
    }

    @Test
    void findByType_returnsSingleItemWhenOnlyOneMatches() {
        List<Equipment> result = equipmentRepository.findByType("WEBCAM");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Logitech C920");
    }

    @Test
    void findByType_returnsEmptyListForNonExistentType() {
        List<Equipment> result = equipmentRepository.findByType("DRONE");

        assertThat(result).isEmpty();
    }

    @Test
    void findByType_isCaseSensitive() {
        List<Equipment> result = equipmentRepository.findByType("projector");

        assertThat(result).isEmpty();
    }

    @Test
    void findByRoomId_returnsEquipmentBelongingToRoom() {
        List<Equipment> result = equipmentRepository.findByRoomId(conferenceRoom.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Equipment::getName)
                .containsExactlyInAnyOrder("Epson EB-X41", "Logitech C920");
    }

    @Test
    void findByRoomId_returnsDifferentEquipmentForDifferentRoom() {
        List<Equipment> result = equipmentRepository.findByRoomId(boardRoom.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Equipment::getName)
                .containsExactlyInAnyOrder("Smart Board 7000", "BenQ MH550");
    }

    @Test
    void findByRoomId_returnsEmptyForRoomWithNoEquipment() {
        Room emptyRoom = new Room();
        emptyRoom.setName("Empty Room");
        emptyRoom.setCapacity(5);
        roomRepository.save(emptyRoom);

        List<Equipment> result = equipmentRepository.findByRoomId(emptyRoom.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void findByRoomId_returnsEmptyForNonExistentRoomId() {
        List<Equipment> result = equipmentRepository.findByRoomId(999L);

        assertThat(result).isEmpty();
    }
}
