package com.smartgrc.backend.app.control.entity;

import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "control_standard_mappings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_control_standard_program",
                        columnNames = {"control_id", "standard_requirement_id", "program_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlStandardMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Control
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "control_id")
    private Control control;

    // Standard Requirement
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "standard_requirement_id")
    private StandardRequirement standardRequirement;

    // Program (optional, but present in key data)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id")
    private Program program;

    public ControlStandardMapping(Control c1, StandardRequirement reqA5, Object o) {
        this.control = c1;
        this.standardRequirement = reqA5;
        this.program = (Program) o;
    }
}
