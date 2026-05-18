package com.meetingroom.booking_system.room.specification;

import com.meetingroom.booking_system.equipment.entity.Equipment;
import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public class RoomSpecification {

    private RoomSpecification() {
    }

    public static Specification<Room> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Room> hasMinCapacity(Integer min) {
        return (root, query, cb) -> {
            if (min == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("capacity"), min);
        };
    }

    public static Specification<Room> hasMaxCapacity(Integer max) {
        return (root, query, cb) -> {
            if (max == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("capacity"), max);
        };
    }

    public static Specification<Room> hasEquipmentType(String type) {
        return (root, query, cb) -> {
            if (type == null || type.isBlank()) {
                return null;
            }
            // distinct только для основного SELECT, не для COUNT (иначе ломается пагинация)
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.distinct(true);
            }
            Join<Room, Equipment> equipmentJoin = root.join("equipmentList", JoinType.INNER);
            return cb.equal(equipmentJoin.get("type"), type);
        };
    }

    public static Specification<Room> hasProjector(Boolean hasProjector) {
        return (root, query, cb) -> {
            if (hasProjector == null || !hasProjector) {
                return null;
            }
            return cb.isTrue(root.get("hasProjector"));
        };
    }

    public static Specification<Room> build(RoomFilter filter) {
        if (filter == null) {
            return Specification.where(null);
        }
        return Specification
                .where(hasName(filter.getName()))
                .and(hasMinCapacity(filter.getMinCapacity()))
                .and(hasMaxCapacity(filter.getMaxCapacity()))
                .and(hasEquipmentType(filter.getEquipmentType()))
                .and(hasProjector(filter.getHasProjector()));
    }
}
