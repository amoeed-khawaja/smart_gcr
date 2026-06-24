package com.smartgrc.backend.app.program.service;

import com.smartgrc.backend.app.program.dto.CrossMappingRequest;
import com.smartgrc.backend.app.program.dto.CrossMappingResponse;
import com.smartgrc.backend.app.program.entity.CrossMapping;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.CrossMappingRepository;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.repository.StandardRequirementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrossMappingServiceImpl implements CrossMappingService {

    private final CrossMappingRepository crossMappingRepository;
    private final ProgramRepository programRepository;
    private final StandardRequirementRepository standardRequirementRepository;

    @Override
    @Transactional
    public CrossMappingResponse createCrossMapping(Long programId, CrossMappingRequest request) {
        // Validate program exists
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + programId));

        // Validate requirements exist
        StandardRequirement sourceReq = standardRequirementRepository.findById(request.getSourceRequirementId())
                .orElseThrow(() -> new EntityNotFoundException("Source requirement not found: " + request.getSourceRequirementId()));

        StandardRequirement targetReq = standardRequirementRepository.findById(request.getTargetRequirementId())
                .orElseThrow(() -> new EntityNotFoundException("Target requirement not found: " + request.getTargetRequirementId()));

        // Business Rule: Both requirements must belong to standards that are linked to the program
        boolean sourceStandardLinked = program.getStandards().stream()
                .anyMatch(s -> s.getId().equals(sourceReq.getStandard().getId()));
        boolean targetStandardLinked = program.getStandards().stream()
                .anyMatch(s -> s.getId().equals(targetReq.getStandard().getId()));

        if (!sourceStandardLinked) {
            throw new IllegalArgumentException(
                    "Source requirement's standard is not linked to this program. " +
                    "Please add the standard to the program first."
            );
        }
        if (!targetStandardLinked) {
            throw new IllegalArgumentException(
                    "Target requirement's standard is not linked to this program. " +
                    "Please add the standard to the program first."
            );
        }

        // Prevent self-mapping
        if (sourceReq.getId().equals(targetReq.getId())) {
            throw new IllegalArgumentException("Cannot map a requirement to itself.");
        }

        // Check for existing mapping (bidirectional check)
        Optional<CrossMapping> existing = crossMappingRepository
                .findByProgramIdAndSourceRequirementIdAndTargetRequirementId(
                        programId, request.getSourceRequirementId(), request.getTargetRequirementId());
        
        if (existing.isPresent() && existing.get().getActive()) {
            throw new IllegalArgumentException(
                    "A cross-mapping already exists between these requirements in this program."
            );
        }

        // Check reverse mapping
        Optional<CrossMapping> reverseExisting = crossMappingRepository
                .findByProgramIdAndSourceRequirementIdAndTargetRequirementId(
                        programId, request.getTargetRequirementId(), request.getSourceRequirementId());
        
        if (reverseExisting.isPresent() && reverseExisting.get().getActive()) {
            throw new IllegalArgumentException(
                    "A reverse cross-mapping already exists. Consider updating the existing mapping instead."
            );
        }

        // Create new mapping
        CrossMapping mapping = CrossMapping.builder()
                .program(program)
                .sourceRequirement(sourceReq)
                .targetRequirement(targetReq)
                .mappingType(request.getMappingType() != null ? request.getMappingType() : "EQUIVALENT")
                .notes(request.getNotes())
                .active(true)
                .build();

        CrossMapping saved = crossMappingRepository.save(mapping);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public CrossMappingResponse updateCrossMapping(Long programId, Long mappingId, CrossMappingRequest request) {
        CrossMapping mapping = crossMappingRepository.findById(mappingId)
                .orElseThrow(() -> new EntityNotFoundException("Cross-mapping not found: " + mappingId));

        if (!mapping.getProgram().getId().equals(programId)) {
            throw new IllegalArgumentException("Cross-mapping does not belong to the specified program.");
        }

        if (request.getMappingType() != null) {
            mapping.setMappingType(request.getMappingType());
        }
        if (request.getNotes() != null) {
            mapping.setNotes(request.getNotes());
        }

        CrossMapping saved = crossMappingRepository.save(mapping);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCrossMapping(Long programId, Long mappingId) {
        CrossMapping mapping = crossMappingRepository.findById(mappingId)
                .orElseThrow(() -> new EntityNotFoundException("Cross-mapping not found: " + mappingId));

        if (!mapping.getProgram().getId().equals(programId)) {
            throw new IllegalArgumentException("Cross-mapping does not belong to the specified program.");
        }

        // Soft delete - preserve history (UC-P4 requirement)
        mapping.setActive(false);
        crossMappingRepository.save(mapping);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrossMappingResponse> getCrossMappingsByProgram(Long programId) {
        List<CrossMapping> mappings = crossMappingRepository.findByProgramIdAndActiveTrue(programId);
        return mappings.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrossMappingResponse> getCrossMappingsByRequirement(Long programId, Long requirementId) {
        List<CrossMapping> mappings = crossMappingRepository.findByProgramIdAndRequirementId(programId, requirementId);
        return mappings.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrossMappingResponse> findOverlappingRequirements(Long programId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + programId));

        // Get all requirements from all standards in the program
        List<StandardRequirement> allRequirements = program.getStandards().stream()
                .flatMap(standard -> standard.getRequirements().stream())
                .collect(Collectors.toList());

        // Find potential overlaps based on similar titles/descriptions
        // This is a simplified heuristic - in production, you might use NLP or ML
        List<CrossMappingResponse> suggestions = new ArrayList<>();
        
        for (int i = 0; i < allRequirements.size(); i++) {
            StandardRequirement req1 = allRequirements.get(i);
            for (int j = i + 1; j < allRequirements.size(); j++) {
                StandardRequirement req2 = allRequirements.get(j);
                
                // Skip if same standard
                if (req1.getStandard().getId().equals(req2.getStandard().getId())) {
                    continue;
                }

                // Check if mapping already exists
                boolean mappingExists = crossMappingRepository
                        .findByProgramIdAndSourceRequirementIdAndTargetRequirementId(
                                programId, req1.getId(), req2.getId())
                        .isPresent() ||
                        crossMappingRepository
                                .findByProgramIdAndSourceRequirementIdAndTargetRequirementId(
                                        programId, req2.getId(), req1.getId())
                                .isPresent();

                if (mappingExists) {
                    continue;
                }

                // Simple similarity check (can be enhanced)
                double similarity = calculateSimilarity(req1, req2);
                if (similarity > 0.3) { // Threshold for suggesting
                    CrossMappingResponse suggestion = CrossMappingResponse.builder()
                            .sourceRequirement(toRequirementSummary(req1))
                            .targetRequirement(toRequirementSummary(req2))
                            .mappingType(similarity > 0.7 ? "EQUIVALENT" : "SIMILAR")
                            .notes(String.format("Similarity score: %.2f", similarity))
                            .build();
                    suggestions.add(suggestion);
                }
            }
        }

        return suggestions;
    }

    private double calculateSimilarity(StandardRequirement req1, StandardRequirement req2) {
        // Simple word-based similarity (Jaccard similarity)
        String text1 = (req1.getTitle() + " " + (req1.getDescription() != null ? req1.getDescription() : "")).toLowerCase();
        String text2 = (req2.getTitle() + " " + (req2.getDescription() != null ? req2.getDescription() : "")).toLowerCase();
        
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.split("\\s+")));
        
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private CrossMappingResponse toResponse(CrossMapping mapping) {
        return CrossMappingResponse.builder()
                .id(mapping.getId())
                .programId(mapping.getProgram().getId())
                .programName(mapping.getProgram().getName())
                .sourceRequirement(toRequirementSummary(mapping.getSourceRequirement()))
                .targetRequirement(toRequirementSummary(mapping.getTargetRequirement()))
                .mappingType(mapping.getMappingType())
                .notes(mapping.getNotes())
                .active(mapping.getActive())
                .createdAt(mapping.getCreatedAt())
                .updatedAt(mapping.getUpdatedAt())
                .build();
    }

    private CrossMappingResponse.RequirementSummary toRequirementSummary(StandardRequirement req) {
        return CrossMappingResponse.RequirementSummary.builder()
                .id(req.getId())
                .code(req.getCode())
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .standardId(req.getStandard().getId())
                .standardName(req.getStandard().getName())
                .standardCode(req.getStandard().getCode())
                .build();
    }
}

