package com.example.taskman.activity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long workspaceId;

    private Long boardId;
    private Long taskId;

    @Column(nullable = false)
    private Long actorId;

    @Column(nullable = false, length = 80)
    private String action;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String metadata;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getWorkspaceId() { return workspaceId; }
    public Long getBoardId() { return boardId; }
    public Long getTaskId() { return taskId; }
    public Long getActorId() { return actorId; }
    public String getAction() { return action; }
    public String getMetadata() { return metadata; }
    public Instant getCreatedAt() { return createdAt; }

    public void setWorkspaceId(Long workspaceId) { this.workspaceId = workspaceId; }
    public void setBoardId(Long boardId) { this.boardId = boardId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public void setActorId(Long actorId) { this.actorId = actorId; }
    public void setAction(String action) { this.action = action; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
}
