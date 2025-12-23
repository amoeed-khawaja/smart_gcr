package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.entity.RiskAlert;
import com.smartgrc.backend.app.risk.repository.RiskAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk-alerts")
@RequiredArgsConstructor
public class RiskAlertController {

    private final RiskAlertRepository repo;

    @GetMapping("/unread")
    public List<RiskAlert> unread() {
        return repo.findByAcknowledgedFalse();
    }

    @PostMapping("/{id}/acknowledge")
    public void acknowledge(@PathVariable Long id) {
        RiskAlert alert = repo.findById(id)
                .orElseThrow();
        alert.setAcknowledged(true);
        repo.save(alert);
    }
}
