package com.smartgrc.backend.app.program.service;

import com.smartgrc.backend.app.program.dto.ProgramRequest;
import com.smartgrc.backend.app.program.dto.ProgramResponse;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgramServiceImpl implements ProgramService {

    private final ProgramRepository programRepository;
    private final UserRepository userRepository;
    private final StandardRepository standardRepository;

    // --------------------------------------------------------------------
    // CREATE
    // --------------------------------------------------------------------
    @Override
    public ProgramResponse createProgram(ProgramRequest request) {
        if (programRepository.existsByNameIgnoreCase(request.getName())) {
            throw new IllegalArgumentException("Program with given name already exists");
        }

        Program program = new Program();
        program.setName(request.getName());
        program.setDescription(request.getDescription());
        program.setStatus(request.getStatus() != null ? request.getStatus() : "DRAFT");
        program.setStartDate(request.getStartDate());
        program.setTargetMaturity(request.getTargetMaturity());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner user not found: " + request.getOwnerId()));
            program.setOwner(owner);
        }

        // Optional initial mapping to standards
        if (request.getStandardIds() != null && !request.getStandardIds().isEmpty()) {
            List<Standard> standards = standardRepository.findAllById(request.getStandardIds());
            standards.forEach(s -> program.getStandards().add(s));
        }

        Program saved = programRepository.save(program);
        return toResponse(saved);
    }

    // --------------------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------------------
    @Override
    public ProgramResponse updateProgram(Long id, ProgramRequest request) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + id));

        if (request.getName() != null && !request.getName().isBlank()) {
            program.setName(request.getName());
        }

        program.setDescription(request.getDescription());

        if (request.getStatus() != null) {
            program.setStatus(request.getStatus());
        }

        program.setStartDate(request.getStartDate());
        program.setTargetMaturity(request.getTargetMaturity());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner user not found: " + request.getOwnerId()));
            program.setOwner(owner);
        }

        // If standardIds provided, replace mapping with exactly that set
        if (request.getStandardIds() != null) {
            program.getStandards().clear();
            if (!request.getStandardIds().isEmpty()) {
                List<Standard> standards = standardRepository.findAllById(request.getStandardIds());
                standards.forEach(s -> program.getStandards().add(s));
            }
        }

        Program saved = programRepository.save(program);
        return toResponse(saved);
    }

    // --------------------------------------------------------------------
    // GET / LIST
    // --------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public ProgramResponse getProgram(Long id) {
        Program program = programRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + id));
        return toResponse(program);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramResponse> getAllPrograms() {
        return programRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------------------------
    // DELETE
    // --------------------------------------------------------------------
    @Override
    public void deleteProgram(Long id) {
        if (!programRepository.existsById(id)) {
            throw new EntityNotFoundException("Program not found: " + id);
        }
        programRepository.deleteById(id);
    }

    // --------------------------------------------------------------------
    // STANDARD MAPPING (add / remove)
    // --------------------------------------------------------------------
    @Override
    public ProgramResponse addStandardToProgram(Long programId, Long standardId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + programId));
        Standard standard = standardRepository.findById(standardId)
                .orElseThrow(() -> new EntityNotFoundException("Standard not found: " + standardId));

        program.getStandards().add(standard);
        Program saved = programRepository.save(program);
        return toResponse(saved);
    }

    @Override
    public ProgramResponse removeStandardFromProgram(Long programId, Long standardId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + programId));

        program.getStandards().removeIf(s -> s.getId().equals(standardId));
        Program saved = programRepository.save(program);
        return toResponse(saved);
    }

    // --------------------------------------------------------------------
    // HELPER: ENTITY → DTO
    // --------------------------------------------------------------------
    private ProgramResponse toResponse(Program program) {
        return ProgramResponse.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .status(program.getStatus())
                .ownerId(program.getOwner() != null ? program.getOwner().getId() : null)
                .ownerName(program.getOwner() != null ? program.getOwner().getUsername() : null)
                .startDate(program.getStartDate())
                .targetMaturity(program.getTargetMaturity())
                .standards(
                        program.getStandards().stream()
                                .map(s -> ProgramResponse.ProgramStandardSummary.builder()
                                        .id(s.getId())
                                        .name(s.getName())
                                        .version(s.getVersion())
                                        .active(s.isActive())
                                        .build()
                                )
                                .collect(Collectors.toList())
                )
                .build();
    }
}
