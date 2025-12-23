package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskCategoryRequest;
import com.smartgrc.backend.app.risk.dto.RiskCategoryResponse;
import com.smartgrc.backend.app.risk.entity.RiskCategory;
import com.smartgrc.backend.app.risk.repository.RiskCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskCategoryService {

    private final RiskCategoryRepository repository;

    public RiskCategoryResponse create(RiskCategoryRequest request) {

        RiskCategory category = RiskCategory.builder()
                .title(request.getTitle())
                .summary(request.getSummary())
                .build();

        RiskCategory saved = repository.save(category);

        return RiskCategoryResponse.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .summary(saved.getSummary())
                .build();
    }

    public List<RiskCategoryResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(c -> RiskCategoryResponse.builder()
                        .id(c.getId())
                        .title(c.getTitle())
                        .summary(c.getSummary())
                        .build())
                .toList();
    }
}
