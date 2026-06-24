package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * UC-I3: Lessons learned from incidents.
 */
@Entity
@Table(name = "lessons_learned")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonLearned {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String lesson; // Lesson learned description

    @Column(columnDefinition = "TEXT")
    private String improvementAction; // Proposed improvement action

    @Column(name = "action_owner_id")
    private Long actionOwnerId; // Owner of the improvement action

    @Column(name = "action_due_date")
    private LocalDateTime actionDueDate; // Due date for improvement action

    @Column(name = "action_status", length = 50)
    @Builder.Default
    private String actionStatus = "PENDING"; // PENDING, IN_PROGRESS, COMPLETED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

