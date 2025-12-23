package com.smartgrc.backend.app.program.service;

import com.smartgrc.backend.app.program.dto.ProgramRequest;
import com.smartgrc.backend.app.program.dto.ProgramResponse;

import java.util.List;

public interface ProgramService {

    ProgramResponse createProgram(ProgramRequest request);

    ProgramResponse updateProgram(Long id, ProgramRequest request);

    ProgramResponse getProgram(Long id);

    List<ProgramResponse> getAllPrograms();

    void deleteProgram(Long id);

    ProgramResponse addStandardToProgram(Long programId, Long standardId);

    ProgramResponse removeStandardFromProgram(Long programId, Long standardId);
}
