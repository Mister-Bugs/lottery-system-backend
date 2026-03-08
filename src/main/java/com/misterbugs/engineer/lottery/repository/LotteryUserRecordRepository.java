package com.misterbugs.engineer.lottery.repository;

import com.misterbugs.engineer.lottery.entity.LotteryUserRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface LotteryUserRecordRepository extends JpaRepository<LotteryUserRecord, Long> {
    boolean existsByTicketId(String ticketId);
    List<LotteryUserRecord> findByActivityIdAndEventType(Long activityId, String eventType);
    List<LotteryUserRecord> findByActivityIdAndUserId(Long activityId, String userId);
    List<LotteryUserRecord> findByActivityIdAndEventTypeAndUserIdIn(Long activityId, String eventType, Set<String> userIds);
}
