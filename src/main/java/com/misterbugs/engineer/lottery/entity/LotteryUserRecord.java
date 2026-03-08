package com.misterbugs.engineer.lottery.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "lottery_user_record", indexes = {
        @Index(name = "idx_lur_activity_user", columnList = "activity_id,user_id"),
        @Index(name = "idx_lur_activity_created", columnList = "activity_id,created_at")
})
public class LotteryUserRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_id", nullable = false)
    private Long activityId;

    @Column(name = "ticket_id", nullable = false, unique = true, length = 128)
    private String ticketId;

    @Column(name = "user_id", nullable = false, length = 128)
    private String userId;

    @Column(name = "user_name", length = 128)
    private String userName;

    @Column(name = "event_type", nullable = false, length = 32)
    private String eventType;

    @Column(name = "source_type", length = 32)
    private String sourceType;

    @Column(name = "source_id", length = 128)
    private String sourceId;

    @Column(name = "source_time")
    private LocalDateTime sourceTime;

    @Column(name = "extra_json", columnDefinition = "json")
    private String extraJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public LocalDateTime getSourceTime() { return sourceTime; }
    public void setSourceTime(LocalDateTime sourceTime) { this.sourceTime = sourceTime; }
    public String getExtraJson() { return extraJson; }
    public void setExtraJson(String extraJson) { this.extraJson = extraJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
