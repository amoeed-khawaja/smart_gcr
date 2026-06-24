package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import com.smartgrc.backend.app.control.repository.ControlImplementationRepository;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.entity.*;
import com.smartgrc.backend.app.risk.repository.RiskCategoryRepository;
import com.smartgrc.backend.app.risk.repository.RiskLinkRepository;
import com.smartgrc.backend.app.risk.repository.RiskMitigationRepository;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.risk.spec.RiskSpecification;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RiskServiceImpl implements RiskService {

    private final RiskRepository riskRepository;
    private final RiskCategoryRepository riskCategoryRepository;
    private final UserRepository userRepository;
    private final ControlRepository controlRepository;
    private final ControlImplementationRepository implementationRepository;
    private final RiskMitigationRepository mitigationRepository;
    private final RiskLinkRepository linkRepository;
    private final StandardRepository standardRepository;
    private final RiskAssessmentService assessmentService;

    @Override
    public RiskResponse create(RiskRequest request) {
        Risk risk = new Risk();

        // basic fields
        risk.setCode(request.getCode());
        risk.setTitle(request.getTitle());
        risk.setDescription(request.getDescription());
        // UC-R1: Enhanced fields
        risk.setScenario(request.getScenario());
        risk.setCause(request.getCause());
        risk.setConsequence(request.getConsequence());
        risk.setRelatedAssets(request.getRelatedAssets());
        // Handle category - can be null
        if (request.getCategoryId() != null) {
            RiskCategory category = riskCategoryRepository.findById(request.getCategoryId())
                    .orElse(null); // Allow null if category doesn't exist
            risk.setCategory(category);
        }
        risk.setType(request.getType());
        risk.setStatus(request.getStatus() != null ? request.getStatus() : RiskStatus.OPEN);

        risk.setLikelihood(request.getLikelihood());
        risk.setImpact(request.getImpact());

        // ownership (UC-R2: Mandatory)
        if (request.getOwnerId() == null) {
            throw new IllegalArgumentException("Risk Owner is mandatory. Please specify an owner.");
        }
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));
        risk.setOwner(owner);
        if (request.getReviewerId() != null) {
            User reviewer = userRepository.findById(request.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
            risk.setReviewer(reviewer);
        }

        // controls
        List<Control> controls = resolveControls(request.getControlIds());
        risk.setRelatedControls(controls);

        // treatment
        applyTreatment(risk,
                request.getTreatmentPlan(),
                request.getTreatmentDueDate(),
                request.getTreatmentStatus());

        // scores
        computeInherentScore(risk);
        computeResidualScore(risk);

        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskResponse update(Long id, RiskRequest request) {
        Risk risk = getRiskOrThrow(id);

        if (request.getTitle() != null) risk.setTitle(request.getTitle());
        if (request.getDescription() != null) risk.setDescription(request.getDescription());
        // UC-R1: Enhanced fields
        if (request.getScenario() != null) risk.setScenario(request.getScenario());
        if (request.getCause() != null) risk.setCause(request.getCause());
        if (request.getConsequence() != null) risk.setConsequence(request.getConsequence());
        if (request.getRelatedAssets() != null) risk.setRelatedAssets(request.getRelatedAssets());
        if (request.getCategoryId() != null) {
            RiskCategory category = riskCategoryRepository.findById(request.getCategoryId())
                    .orElse(null); // Allow null if category doesn't exist
            risk.setCategory(category);
        }
        if (request.getType() != null) risk.setType(request.getType());
        if (request.getStatus() != null) risk.setStatus(request.getStatus());

        if (request.getLikelihood() != null) risk.setLikelihood(request.getLikelihood());
        if (request.getImpact() != null) risk.setImpact(request.getImpact());

        // UC-R2: Owner is mandatory - cannot be removed
        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found"));
            risk.setOwner(owner);
        } else if (risk.getOwner() == null) {
            throw new IllegalArgumentException("Risk Owner is mandatory. Cannot remove owner.");
        }
        if (request.getReviewerId() != null) {
            User reviewer = userRepository.findById(request.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
            risk.setReviewer(reviewer);
        }

        if (request.getControlIds() != null) {
            List<Control> controls = resolveControls(request.getControlIds());
            risk.setRelatedControls(controls);
        }

        applyTreatment(risk,
                request.getTreatmentPlan(),
                request.getTreatmentDueDate(),
                request.getTreatmentStatus());

        computeInherentScore(risk);
        computeResidualScore(risk);

        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }


    @Override
    public RiskResponse updateAssessment(Long id, Integer likelihood, Integer impact) {
        Risk risk = getRiskOrThrow(id);
        if (likelihood != null) risk.setLikelihood(likelihood);
        if (impact != null) risk.setImpact(impact);

        computeInherentScore(risk);
        computeResidualScore(risk);

        // UC-R3: Note: Assessment history is now tracked via RiskAssessmentService.recordInherentAssessment()
        // This method updates the risk directly for backward compatibility
        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateControls(Long id, List<Long> controlIds) {
        Risk risk = getRiskOrThrow(id);
        List<Control> controls = resolveControls(controlIds);
        risk.setRelatedControls(controls);

        computeResidualScore(risk);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateTreatment(Long id, String plan, LocalDate dueDate, TreatmentStatus status) {
        Risk risk = getRiskOrThrow(id);
        applyTreatment(risk, plan, dueDate, status);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    public RiskResponse updateStatus(Long id, RiskStatus status) {
        Risk risk = getRiskOrThrow(id);
        risk.setStatus(status);
        return toResponse(riskRepository.save(risk));
    }

    @Override
    @Transactional(readOnly = true)
    public RiskResponse getById(Long id) {
        return toResponse(getRiskOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RiskResponse> search(RiskSearchRequest req, int page, int size) {
        Specification<Risk> spec = RiskSpecification.build(req);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Risk> result = riskRepository.findAll(spec, pageable);

        // Filter out risks with invalid categories and map to response
        List<RiskResponse> content = result.getContent().stream()
                .filter(risk -> {
                    try {
                        // Try to access category - if it's missing, this will throw
                        if (risk.getCategory() != null) {
                            risk.getCategory().getTitle(); // Trigger lazy load
                        }
                        return true;
                    } catch (Exception e) {
                        // Category doesn't exist - skip this risk
                        System.err.println("Skipping risk " + risk.getId() + " - invalid category: " + e.getMessage());
                        return false;
                    }
                })
                .map(this::toResponse)
                .toList();

        return PagedResponse.<RiskResponse>builder()
                .content(content)
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .last(result.isLast())
                .build();
    }

    // ------------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------------

    private Risk getRiskOrThrow(Long id) {
        return riskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + id));
    }

    private List<Control> resolveControls(List<Long> controlIds) {
        if (controlIds == null || controlIds.isEmpty()) {
            return Collections.emptyList();
        }
        return controlRepository.findAllById(controlIds);
    }

    private void applyTreatment(Risk risk, String plan, LocalDate dueDate, TreatmentStatus status) {
        if (plan != null) risk.setTreatmentPlan(plan);
        if (dueDate != null) risk.setTreatmentDueDate(dueDate);
        if (status != null) {
            risk.setTreatmentStatus(status);
        } else if (risk.getTreatmentStatus() == null) {
            risk.setTreatmentStatus(TreatmentStatus.NOT_STARTED);
        }
    }

    private void computeInherentScore(Risk risk) {
        Integer likelihood = risk.getLikelihood();
        Integer impact = risk.getImpact();
        if (likelihood == null || impact == null) {
            risk.setInherentScore(null);
            risk.setInherentRating(null);
            return;
        }
        int score = likelihood * impact;
        risk.setInherentScore(score);
        risk.setInherentRating(computeRating(score));
    }

    private void computeResidualScore(Risk risk) {
        // Use the entity's method which considers mitigations
        risk.computeResidualScore();
        // Also calculate review frequency
        risk.calculateReviewFrequency();
    }

    private String computeRating(int score) {
        if (score >= 20) return "Critical";
        if (score >= 12) return "High";
        if (score >= 6)  return "Medium";
        return "Low";
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RiskResponse> search(RiskSearchRequest request) {

        int page = Math.max(request.getPage(), 0);
        int size = request.getSize() <= 0 ? 20 : request.getSize();

        PageRequest pageable = PageRequest.of(page, size);

        var spec = RiskSpecification.build(request);

        Page<Risk> resultPage = riskRepository.findAll(spec, pageable);

        var content = resultPage.getContent().stream()
                .map(this::toResponse)
                .toList();

        return PagedResponse.<RiskResponse>builder()
                .content(content)
                .page(resultPage.getNumber())
                .size(resultPage.getSize())
                .totalElements(resultPage.getTotalElements())
                .totalPages(resultPage.getTotalPages())
                .last(resultPage.isLast())
                .build();
    }

    private RiskResponse toResponse(Risk risk) {
        return RiskResponse.builder()
                .id(risk.getId())
                .code(risk.getCode())
                .title(risk.getTitle())
                .description(risk.getDescription())
                .categoryTitle(
                        risk.getCategory() != null ? risk.getCategory().getTitle() : null
                )
                .type(risk.getType())
                .status(risk.getStatus())
                .likelihood(risk.getLikelihood())
                .impact(risk.getImpact())
                .inherentScore(risk.getInherentScore())
                .residualScore(risk.getResidualScore())
                .inherentRating(risk.getInherentRating())
                .residualRating(risk.getResidualRating())
                .ownerName(
                        risk.getOwner() != null ? risk.getOwner().getFullName() : null
                )
                .reviewerName(
                        risk.getReviewer() != null ? risk.getReviewer().getFullName() : null
                )
                // UC-R1: Enhanced fields
                .scenario(risk.getScenario())
                .cause(risk.getCause())
                .consequence(risk.getConsequence())
                .relatedAssets(risk.getRelatedAssets())
                .treatmentType(risk.getTreatmentType())
                .nextReviewDate(risk.getNextReviewDate())
                .reviewFrequencyMonths(risk.getReviewFrequencyMonths())
                .riskAppetiteThreshold(risk.getRiskAppetiteThreshold())
                .treatmentPlan(risk.getTreatmentPlan())
                .treatmentDueDate(risk.getTreatmentDueDate())
                .treatmentStatus(
                        risk.getTreatmentStatus() != null ? risk.getTreatmentStatus().name() : null
                )
                // UC-R2: Close/Archive fields
                .closeRationale(risk.getCloseRationale())
                .isArchived(risk.getIsArchived())
                .archivedDate(risk.getArchivedDate())
                .build();
    }

    // ------------------------------------------------------------------------
    // UC-R1: Enhanced Risk Lifecycle Methods
    // ------------------------------------------------------------------------

    @Override
    public RiskResponse selectTreatment(Long id, TreatmentType treatmentType, String plan, LocalDate dueDate, String justification) {
        Risk risk = getRiskOrThrow(id);

        // Business Rule: High residual above appetite cannot be "Accepted" without explicit approval + justification
        if (treatmentType == TreatmentType.ACCEPT && risk.exceedsAppetite()) {
            if (justification == null || justification.isBlank()) {
                throw new IllegalArgumentException(
                        "High residual risk (score: " + risk.getResidualScore() + 
                        ") above appetite threshold (" + risk.getRiskAppetiteThreshold() + 
                        ") cannot be accepted without explicit justification. " +
                        "Please provide a detailed justification for accepting this risk."
                );
            }
            // Could also require approval workflow here - for now, justification is required
        }

        risk.setTreatmentType(treatmentType);
        if (plan != null) risk.setTreatmentPlan(plan);
        if (dueDate != null) risk.setTreatmentDueDate(dueDate);
        
        // Update status based on treatment type
        if (treatmentType == TreatmentType.MITIGATE) {
            risk.setStatus(RiskStatus.IN_TREATMENT);
            risk.setTreatmentStatus(TreatmentStatus.IN_PROGRESS);
        } else if (treatmentType == TreatmentType.ACCEPT) {
            risk.setStatus(RiskStatus.APPROVED);
        } else if (treatmentType == TreatmentType.AVOID) {
            risk.setStatus(RiskStatus.CLOSED);
        }

        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskMitigationResponse addMitigation(Long riskId, RiskMitigationRequest request) {
        Risk risk = getRiskOrThrow(riskId);

        // Validate that either controlId or implementationId is provided
        if (request.getControlId() == null && request.getImplementationId() == null) {
            throw new IllegalArgumentException("Either controlId or implementationId must be provided");
        }
        if (request.getControlId() != null && request.getImplementationId() != null) {
            throw new IllegalArgumentException("Cannot specify both controlId and implementationId");
        }

        RiskMitigation mitigation = RiskMitigation.builder()
                .risk(risk)
                .description(request.getDescription())
                .effectiveness(request.getEffectiveness())
                .build();

        String warning = null;
        boolean isRetired = false;
        String implementationStatus = null;

        if (request.getControlId() != null) {
            Control control = controlRepository.findById(request.getControlId())
                    .orElseThrow(() -> new EntityNotFoundException("Control not found"));
            mitigation.setControl(control);
            mitigation.setMitigationType("CONTROL");
        } else {
            // UC-R4: Link implementation with status tracking
            ControlImplementation impl = implementationRepository.findById(request.getImplementationId())
                    .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));
            
            mitigation.setImplementation(impl);
            mitigation.setMitigationType("IMPLEMENTATION");
            
            // UC-R4: Track implementation status
            if (impl.getStatus() != null) {
                implementationStatus = impl.getStatus().name();
                
                // UC-R4: Business Rule - Handle retired implementations
                if ("RETIRED".equals(implementationStatus)) {
                    isRetired = true;
                    warning = "This implementation is RETIRED. Linkage is preserved for historical purposes. " +
                             "Consider replacing with an active implementation.";
                    // Allow linking retired implementations (keep historical linkage)
                } else if ("PLANNED".equals(implementationStatus)) {
                    // UC-R4: Planned mitigation reduces effectiveness only partially (configurable)
                    // Effectiveness is already reduced in computeResidualScore (20% for PLANNED)
                    warning = "This implementation is PLANNED. It will only partially reduce risk effectiveness. " +
                             "Consider using IN_PLACE implementations for full effectiveness.";
                }
            }
        }

        RiskMitigation saved = mitigationRepository.save(mitigation);
        
        // Recalculate residual score (considers implementation status)
        computeResidualScore(risk);
        riskRepository.save(risk);

        RiskMitigationResponse response = toMitigationResponse(saved);
        response.setImplementationStatus(implementationStatus);
        response.setIsRetired(isRetired);
        response.setWarning(warning);
        
        return response;
    }

    @Override
    public void removeMitigation(Long riskId, Long mitigationId) {
        Risk risk = getRiskOrThrow(riskId);
        RiskMitigation mitigation = mitigationRepository.findById(mitigationId)
                .orElseThrow(() -> new EntityNotFoundException("Mitigation not found"));
        
        if (!mitigation.getRisk().getId().equals(riskId)) {
            throw new IllegalArgumentException("Mitigation does not belong to this risk");
        }

        mitigationRepository.delete(mitigation);
        
        // Recalculate residual score
        computeResidualScore(risk);
        riskRepository.save(risk);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskMitigationResponse> getMitigations(Long riskId) {
        Risk risk = getRiskOrThrow(riskId);
        List<RiskMitigation> mitigations = mitigationRepository.findByRiskId(riskId);
        return mitigations.stream()
                .map(this::toMitigationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RiskResponse updateResidualAssessment(Long id, Integer likelihood, Integer impact) {
        Risk risk = getRiskOrThrow(id);
        
        // UC-R5: Legacy method - for backward compatibility
        // Update residual likelihood/impact (re-evaluation after mitigations)
        if (likelihood != null) {
            risk.setLikelihood(likelihood);
        }
        if (impact != null) {
            risk.setImpact(impact);
        }

        // Recalculate residual score
        computeResidualScore(risk);
        
        return toResponse(riskRepository.save(risk));
    }

    // ------------------------------------------------------------------------
    // UC-R5: Rate Residual Risk
    // ------------------------------------------------------------------------

    @Override
    public RiskResponse recordResidualAssessment(Long id, ResidualAssessmentRequest request) {
        Risk risk = getRiskOrThrow(id);
        
        // UC-R5: Precondition validation
        if (risk.getInherentScore() == null) {
            throw new IllegalArgumentException("Inherent assessment must exist before recording residual assessment. Please record inherent assessment first.");
        }
        
        if (risk.getMitigations() == null || risk.getMitigations().isEmpty()) {
            throw new IllegalArgumentException("Mitigations must be linked before recording residual assessment. Please link mitigations first.");
        }

        // Update residual likelihood/impact
        if (request.getLikelihood() != null) {
            risk.setLikelihood(request.getLikelihood());
        }
        if (request.getImpact() != null) {
            risk.setImpact(request.getImpact());
        }

        // Recalculate residual score
        computeResidualScore(risk);
        riskRepository.save(risk);

        // UC-R5: Record assessment in history
        if (request.getLikelihood() != null && request.getImpact() != null) {
            assessmentService.recordResidualAssessment(id, request.getLikelihood(), request.getImpact(), 
                    request.getNotes(), request.getAssessedById());
        }
        
        // UC-R5: Compare to appetite thresholds
        boolean exceedsAppetite = risk.exceedsAppetite();
        
        // UC-R5: Business Rule - If above appetite, force treatment decision workflow
        if (exceedsAppetite && request.getForceTreatmentDecision() != null && request.getForceTreatmentDecision()) {
            // If residual score exceeds appetite and no treatment selected, require treatment decision
            if (risk.getTreatmentType() == null) {
                throw new IllegalArgumentException(
                        "Residual risk score (" + risk.getResidualScore() + 
                        ") exceeds appetite threshold (" + risk.getRiskAppetiteThreshold() + 
                        "). Treatment decision is required. Please select a treatment type (ACCEPT, MITIGATE, TRANSFER, or AVOID)."
                );
            }
            
            // UC-R5: Business Rule - Approval required for accept above appetite
            if (risk.getTreatmentType() == TreatmentType.ACCEPT) {
                if (request.getNotes() == null || request.getNotes().isBlank()) {
                    throw new IllegalArgumentException(
                            "Approval required for accepting risk above appetite threshold. " +
                            "Please provide detailed justification in the notes field."
                    );
                }
                // Could trigger approval workflow here
            }
        }

        // Save updated risk
        Risk saved = riskRepository.save(risk);
        
        return toResponse(saved);
    }

    private RiskMitigationResponse toMitigationResponse(RiskMitigation mitigation) {
        RiskMitigationResponse.RiskMitigationResponseBuilder builder = RiskMitigationResponse.builder()
                .id(mitigation.getId())
                .riskId(mitigation.getRisk().getId())
                .description(mitigation.getDescription())
                .mitigationType(mitigation.getMitigationType())
                .effectiveness(mitigation.getEffectiveness());

        if (mitigation.getControl() != null) {
            builder.controlId(mitigation.getControl().getId())
                   .controlCode(mitigation.getControl().getCode())
                   .controlName(mitigation.getControl().getName());
        }
        if (mitigation.getImplementation() != null) {
            ControlImplementation impl = mitigation.getImplementation();
            builder.implementationId(impl.getId())
                   .implementationName(impl.getName())
                   .controlIdForImplementation(impl.getControl() != null ? impl.getControl().getId() : null);
            
            // UC-R4: Include implementation status
            if (impl.getStatus() != null) {
                String status = impl.getStatus().name();
                builder.implementationStatus(status);
                builder.isRetired("RETIRED".equals(status));
                
                // UC-R4: Generate warning for retired or planned implementations
                if ("RETIRED".equals(status)) {
                    builder.warning("This implementation is RETIRED. Linkage preserved for historical purposes.");
                } else if ("PLANNED".equals(status)) {
                    builder.warning("This implementation is PLANNED. It will only partially reduce risk effectiveness.");
                }
            }
        }

        return builder.build();
    }

    // ------------------------------------------------------------------------
    // UC-R4: Search Available Implementations for Mitigation
    // ------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<AvailableImplementationResponse> searchAvailableImplementations(String query, Long controlId) {
        List<ControlImplementation> implementations;
        
        if (controlId != null) {
            // Search implementations for a specific control
            implementations = implementationRepository.findByControlId(controlId);
        } else {
            // Search all implementations
            implementations = implementationRepository.findAll();
        }
        
        // Filter by query if provided
        if (query != null && !query.isBlank()) {
            String lowerQuery = query.toLowerCase();
            implementations = implementations.stream()
                    .filter(impl -> 
                        (impl.getName() != null && impl.getName().toLowerCase().contains(lowerQuery)) ||
                        (impl.getDescription() != null && impl.getDescription().toLowerCase().contains(lowerQuery)) ||
                        (impl.getControl() != null && impl.getControl().getName() != null && 
                         impl.getControl().getName().toLowerCase().contains(lowerQuery))
                    )
                    .collect(Collectors.toList());
        }
        
        return implementations.stream()
                .map(this::toAvailableImplementationResponse)
                .collect(Collectors.toList());
    }
    
    private AvailableImplementationResponse toAvailableImplementationResponse(ControlImplementation impl) {
        AvailableImplementationResponse.AvailableImplementationResponseBuilder builder = 
                AvailableImplementationResponse.builder()
                .id(impl.getId())
                .name(impl.getName())
                .description(impl.getDescription())
                .relatedAssets(impl.getRelatedAssets())
                .status(impl.getStatus() != null ? impl.getStatus().name() : null)
                .isRetired(impl.getStatus() != null && "RETIRED".equals(impl.getStatus().name()));
        
        if (impl.getControl() != null) {
            builder.controlId(impl.getControl().getId())
                   .controlCode(impl.getControl().getCode())
                   .controlName(impl.getControl().getName());
        }
        
        if (impl.getOwner() != null) {
            builder.ownerName(impl.getOwner().getUsername());
        }
        
        return builder.build();
    }

    // ------------------------------------------------------------------------
    // UC-R2: Risk Register Management
    // ------------------------------------------------------------------------

    @Override
    public RiskResponse closeRisk(Long id, String rationale) {
        Risk risk = getRiskOrThrow(id);
        
        if (rationale == null || rationale.isBlank()) {
            throw new IllegalArgumentException("Close rationale is required when closing a risk.");
        }

        risk.setStatus(RiskStatus.CLOSED);
        risk.setCloseRationale(rationale);
        
        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskResponse archiveRisk(Long id) {
        Risk risk = getRiskOrThrow(id);
        
        if (risk.getStatus() != RiskStatus.CLOSED) {
            throw new IllegalArgumentException("Only closed risks can be archived.");
        }

        risk.setIsArchived(true);
        risk.setArchivedDate(LocalDate.now());
        
        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskResponse unarchiveRisk(Long id) {
        Risk risk = getRiskOrThrow(id);
        
        risk.setIsArchived(false);
        risk.setArchivedDate(null);
        
        Risk saved = riskRepository.save(risk);
        return toResponse(saved);
    }

    @Override
    public RiskLinkResponse addLink(Long riskId, RiskLinkRequest request) {
        Risk risk = getRiskOrThrow(riskId);

        RiskLink link = RiskLink.builder()
                .risk(risk)
                .linkType(request.getLinkType())
                .description(request.getDescription())
                .relationshipType(request.getRelationshipType())
                .build();

        // Set the appropriate entity based on linkType
        switch (request.getLinkType()) {
            case CONTROL:
                if (request.getControlId() == null) {
                    throw new IllegalArgumentException("controlId is required for CONTROL link type");
                }
                Control control = controlRepository.findById(request.getControlId())
                        .orElseThrow(() -> new EntityNotFoundException("Control not found"));
                link.setControl(control);
                break;
            case STANDARD:
                if (request.getStandardId() == null) {
                    throw new IllegalArgumentException("standardId is required for STANDARD link type");
                }
                Standard standard = standardRepository.findById(request.getStandardId())
                        .orElseThrow(() -> new EntityNotFoundException("Standard not found"));
                link.setStandard(standard);
                break;
            case ASSET:
                if (request.getAssetReference() == null || request.getAssetReference().isBlank()) {
                    throw new IllegalArgumentException("assetReference is required for ASSET link type");
                }
                link.setAssetReference(request.getAssetReference());
                break;
            case POLICY:
            case PROGRAM:
            case OTHER:
                if (request.getEntityReference() == null || request.getEntityReference().isBlank()) {
                    throw new IllegalArgumentException("entityReference is required for " + request.getLinkType() + " link type");
                }
                link.setEntityReference(request.getEntityReference());
                break;
        }

        RiskLink saved = linkRepository.save(link);
        return toLinkResponse(saved);
    }

    @Override
    public void removeLink(Long riskId, Long linkId) {
        Risk risk = getRiskOrThrow(riskId);
        RiskLink link = linkRepository.findById(linkId)
                .orElseThrow(() -> new EntityNotFoundException("Link not found"));
        
        if (!link.getRisk().getId().equals(riskId)) {
            throw new IllegalArgumentException("Link does not belong to this risk");
        }

        linkRepository.delete(link);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RiskLinkResponse> getLinks(Long riskId) {
        Risk risk = getRiskOrThrow(riskId);
        List<RiskLink> links = linkRepository.findByRiskId(riskId);
        return links.stream()
                .map(this::toLinkResponse)
                .collect(Collectors.toList());
    }

    private RiskLinkResponse toLinkResponse(RiskLink link) {
        RiskLinkResponse.RiskLinkResponseBuilder builder = RiskLinkResponse.builder()
                .id(link.getId())
                .riskId(link.getRisk().getId())
                .linkType(link.getLinkType())
                .description(link.getDescription())
                .relationshipType(link.getRelationshipType());

        if (link.getControl() != null) {
            builder.controlId(link.getControl().getId())
                   .controlCode(link.getControl().getCode())
                   .controlName(link.getControl().getName());
        }
        if (link.getStandard() != null) {
            builder.standardId(link.getStandard().getId())
                   .standardName(link.getStandard().getName());
        }
        if (link.getAssetReference() != null) {
            builder.assetReference(link.getAssetReference());
        }
        if (link.getEntityReference() != null) {
            builder.entityReference(link.getEntityReference());
        }

        return builder.build();
    }
}