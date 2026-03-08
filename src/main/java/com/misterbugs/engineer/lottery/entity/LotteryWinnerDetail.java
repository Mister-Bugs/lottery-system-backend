package com.misterbugs.engineer.lottery.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "lottery_winner_detail", indexes = {
        @Index(name = "idx_lwd_activity_prize", columnList = "activity_id,prize_code"),
        @Index(name = "idx_lwd_activity_user", columnList = "activity_id,user_id")
})
public class LotteryWinnerDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_id", nullable = false)
    private Long activityId;

    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    @Column(name = "user_name", length = 128)
    private String userName;

    @Column(name = "ticket_id", nullable = false, length = 128)
    private String ticketId;

    @Column(name = "prize_code", nullable = false, length = 64)
    private String prizeCode;

    @Column(name = "prize_name", nullable = false, length = 64)
    private String prizeName;

    @Column(name = "prize_level", nullable = false)
    private Integer prizeLevel;

    @Column(name = "draw_batch_no", nullable = false)
    private Integer drawBatchNo;

    @Column(name = "winner_status", nullable = false, length = 16)
    private String winnerStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getPrizeCode() { return prizeCode; }
    public void setPrizeCode(String prizeCode) { this.prizeCode = prizeCode; }
    public String getPrizeName() { return prizeName; }
    public void setPrizeName(String prizeName) { this.prizeName = prizeName; }
    public Integer getPrizeLevel() { return prizeLevel; }
    public void setPrizeLevel(Integer prizeLevel) { this.prizeLevel = prizeLevel; }
    public Integer getDrawBatchNo() { return drawBatchNo; }
    public void setDrawBatchNo(Integer drawBatchNo) { this.drawBatchNo = drawBatchNo; }
    public String getWinnerStatus() { return winnerStatus; }
    public void setWinnerStatus(String winnerStatus) { this.winnerStatus = winnerStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
