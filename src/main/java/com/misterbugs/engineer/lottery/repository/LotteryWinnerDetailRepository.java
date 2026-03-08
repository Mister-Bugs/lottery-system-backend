package com.misterbugs.engineer.lottery.repository;

import com.misterbugs.engineer.lottery.entity.LotteryWinnerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LotteryWinnerDetailRepository extends JpaRepository<LotteryWinnerDetail, Long> {
    List<LotteryWinnerDetail> findByActivityId(Long activityId);

    @Query("select coalesce(max(w.drawBatchNo),0) from LotteryWinnerDetail w where w.activityId = :activityId")
    Integer findMaxBatchNoByActivityId(Long activityId);

    List<LotteryWinnerDetail> findByActivityIdAndUserId(Long activityId, String userId);
}
