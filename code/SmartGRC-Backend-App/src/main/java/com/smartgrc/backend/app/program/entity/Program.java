package com.smartgrc.backend.app.program.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.standard.entity.Standard;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "programs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Program extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner; // Program Owner as per UC-P1

    @Column(length = 100)
    private String status; // e.g., DRAFT, ACTIVE, INACTIVE

    private LocalDate startDate;

    @Column(length = 100)
    private String targetMaturity; // Optional free-text

    // Many-to-many with standards (ProgramStandard table in UC-P1)
    @ManyToMany
    @JoinTable(
            name = "program_standards",
            joinColumns = @JoinColumn(name = "program_id"),
            inverseJoinColumns = @JoinColumn(name = "standard_id")
    )
    private Set<Standard> standards = new HashSet<>();
}
