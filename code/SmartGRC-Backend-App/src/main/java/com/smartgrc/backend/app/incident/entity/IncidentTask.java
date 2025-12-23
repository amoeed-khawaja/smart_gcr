package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "incident_tasks")
@Data
@NoArgsConstructor
public class IncidentTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent Incident
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    // What needs to be done
    @Column(nullable = false, length = 1000)
    private String description;

    // Task owner (assignee)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    // Simple status: OPEN / IN_PROGRESS / COMPLETED (or whatever you use in DTO/service)
    @Column(length = 50)
    private String status;

    private LocalDate dueDate;

    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String title;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "OPEN";
        }
    }

    public void setTitle(String s) {
        this.title = s;
    }
    public String getTitle() {
        return this.title;
    }

    public void setAssignee(User riskManager) {
        this.owner = riskManager;
    }

    public User getAssignee() {
        return owner;
    }
}
