package com.atguigu.zhinenglajifenleizhushousheji.repository;

import com.atguigu.zhinenglajifenleizhushousheji.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByCommunityId(Long communityId);
    Optional<Room> findByCommunityIdAndBuildingAndUnitAndRoomNumber(Long communityId, String building, String unit, String roomNumber);
}
