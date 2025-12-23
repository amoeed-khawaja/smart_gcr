package com.smartgrc.backend.app.exception.repository;

import com.smartgrc.backend.app.exception.entity.ExceptionEntity;
import com.smartgrc.backend.app.exception.entity.ExceptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExceptionRepository extends JpaRepository<ExceptionEntity, Long> {

    List<ExceptionEntity> findByStatus(ExceptionStatus status);

    List<ExceptionEntity> findByExpiryDateBefore(LocalDate date);
}
