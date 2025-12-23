package com.smartgrc.backend.app.exception.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "exceptions")
@Getter @Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExceptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String justification;

    private LocalDate startDate;
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    private ExceptionStatus status;

    private String objectType;   // POLICY / CONTROL / RISK
    private Long objectId;

    @ManyToOne
    private User owner;

    @ManyToOne
    private User approver;

    private LocalDate decisionDate;
}
