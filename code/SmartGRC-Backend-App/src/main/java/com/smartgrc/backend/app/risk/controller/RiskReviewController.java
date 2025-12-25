package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskReviewRequest;
import com.smartgrc.backend.app.risk.dto.RiskReviewResponse;
import com.smartgrc.backend.app.risk.service.RiskReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskReviewController {

    private final RiskReviewService service;

    @PostMapping("/{riskId}/reviews")
    public RiskReviewResponse create(@PathVariable Long riskId,
                                     @RequestBody RiskReviewRequest req) {
        return service.createReview(riskId, req);
    }

    @GetMapping("/{riskId}/reviews")
    public List<RiskReviewResponse> list(@PathVariable Long riskId) {
        return service.getReviewsForRisk(riskId);
    }

    // UC-R7: Get risks due for review
    @GetMapping("/reviews/due")
    public List<com.smartgrc.backend.app.risk.dto.RiskReviewReminderResponse> getRisksDueForReview() {
        return service.getRisksDueForReview();
    }
}
