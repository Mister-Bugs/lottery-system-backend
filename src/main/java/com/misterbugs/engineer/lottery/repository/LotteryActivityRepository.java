package com.misterbugs.engineer.lottery.repository;

import com.misterbugs.engineer.lottery.entity.LotteryActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LotteryActivityRepository extends JpaRepository<LotteryActivity, Long> {
    Optional<LotteryActivity> findByActivityCode(String activityCode);
}
