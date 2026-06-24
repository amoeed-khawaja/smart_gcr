package com.smartgrc.backend.app.dashboard.repository;

import com.smartgrc.backend.app.dashboard.entity.Widget;
import com.smartgrc.backend.app.dashboard.entity.WidgetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WidgetRepository extends JpaRepository<Widget, Long> {
    List<Widget> findByType(WidgetType type);
    List<Widget> findByIsActiveTrue();
    List<Widget> findByRequiresPermission(String permission);
}

