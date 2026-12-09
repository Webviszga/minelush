package hu.minelush.backend.admin;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// egy admin művelet a naplóban (ki, mit, min, mikor)
@Entity
public class AdminLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actor;
    private String action;
    private String entity;
    private String entityId;
    private String detail;
    private String ip;
    private Instant createdAt;

    protected AdminLog() {
    }

    AdminLog(String actor, String action, String entity, String entityId, String detail, String ip) {
        this.actor = actor;
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.detail = detail;
        this.ip = ip;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }
    public String getActor() {
        return actor;
    }
    public String getAction() {
        return action;
    }
    public String getEntity() {
        return entity;
    }
    public String getEntityId() {
        return entityId;
    }
    public String getDetail() {
        return detail;
    }
    public String getIp() {
        return ip;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
