package com.smartgrc.backend.app.init;

import com.smartgrc.backend.app.dashboard.entity.*;
import com.smartgrc.backend.app.dashboard.repository.*;
import com.smartgrc.backend.app.user.entity.Role;
import com.smartgrc.backend.app.user.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-D1: Data seeder for dashboard layouts, widgets, and KPI queries.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(14)
public class DashboardDataSeeder implements CommandLineRunner {

    private final DashboardLayoutRepository layoutRepository;
    private final WidgetRepository widgetRepository;
    private final KPIQueryRepository kpiQueryRepository;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (layoutRepository.count() > 0) {
            log.info("Dashboard data already exists, skipping seeder");
            return;
        }

        log.info("Seeding dashboard management data...");

        List<Role> roles = roleRepository.findAll();
        if (roles.isEmpty()) {
            log.warn("No roles found, skipping dashboard seeder");
            return;
        }

        // Create widgets first
        List<Widget> widgets = createWidgets();
        
        // Create KPI queries
        createKPIQueries();
        
        // Create dashboard layouts for different roles
        createDashboardLayouts(roles, widgets);
        
        log.info("Dashboard data seeding completed");
    }

    private List<Widget> createWidgets() {
        List<Widget> widgets = new ArrayList<>();

        // Risk Management Widgets
        Widget riskHeatmap = Widget.builder()
                .name("Risk Heatmap")
                .description("Visual representation of risks by likelihood and impact")
                .type(WidgetType.RISK_HEATMAP)
                .queryConfig("{\"query\": \"risk_heatmap\", \"filters\": {}}")
                .displayConfig("{\"chartType\": \"heatmap\", \"colors\": [\"green\", \"yellow\", \"orange\", \"red\"]}")
                .defaultWidth(8)
                .defaultHeight(6)
                .isActive(true)
                .requiresPermission("VIEW_RISKS")
                .build();
        riskHeatmap.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        riskHeatmap.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(riskHeatmap));

        Widget riskTrend = Widget.builder()
                .name("Risk Trend")
                .description("Risk trend over the last 6 months")
                .type(WidgetType.RISK_TREND)
                .queryConfig("{\"query\": \"risk_trend\", \"period\": \"6months\"}")
                .displayConfig("{\"chartType\": \"line\", \"showLegend\": true}")
                .defaultWidth(6)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_RISKS")
                .build();
        riskTrend.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        riskTrend.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(riskTrend));

        // Compliance Widgets
        Widget compliancePercentage = Widget.builder()
                .name("Compliance Percentage")
                .description("Overall compliance percentage across all programs")
                .type(WidgetType.COMPLIANCE_PERCENTAGE)
                .queryConfig("{\"query\": \"compliance_percentage\", \"aggregate\": true}")
                .displayConfig("{\"chartType\": \"gauge\", \"min\": 0, \"max\": 100}")
                .defaultWidth(4)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_COMPLIANCE")
                .build();
        compliancePercentage.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        compliancePercentage.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(compliancePercentage));

        // Audit Widgets
        Widget auditSummary = Widget.builder()
                .name("Audit Summary")
                .description("Summary of active and completed audits")
                .type(WidgetType.AUDIT_SUMMARY)
                .queryConfig("{\"query\": \"audit_summary\", \"status\": [\"PLANNED\", \"IN_PROGRESS\", \"COMPLETED\"]}")
                .displayConfig("{\"chartType\": \"bar\", \"groupBy\": \"status\"}")
                .defaultWidth(6)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_AUDITS")
                .build();
        auditSummary.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        auditSummary.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(auditSummary));

        // Incident Widgets
        Widget incidentSummary = Widget.builder()
                .name("Incident Summary")
                .description("Recent incidents by status and severity")
                .type(WidgetType.INCIDENT_SUMMARY)
                .queryConfig("{\"query\": \"incident_summary\", \"timeRange\": \"30days\"}")
                .displayConfig("{\"chartType\": \"pie\", \"groupBy\": \"status\"}")
                .defaultWidth(6)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_INCIDENTS")
                .build();
        incidentSummary.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        incidentSummary.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(incidentSummary));

        // Control Widgets
        Widget controlEffectiveness = Widget.builder()
                .name("Control Effectiveness")
                .description("Distribution of controls by effectiveness rating")
                .type(WidgetType.CONTROL_EFFECTIVENESS)
                .queryConfig("{\"query\": \"control_effectiveness\", \"groupBy\": \"effectiveness\"}")
                .displayConfig("{\"chartType\": \"bar\", \"horizontal\": true}")
                .defaultWidth(6)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_CONTROLS")
                .build();
        controlEffectiveness.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        controlEffectiveness.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(controlEffectiveness));

        // Policy Widgets
        Widget policyStatus = Widget.builder()
                .name("Policy Status")
                .description("Policies by workflow status")
                .type(WidgetType.POLICY_STATUS)
                .queryConfig("{\"query\": \"policy_status\", \"groupBy\": \"status\"}")
                .displayConfig("{\"chartType\": \"donut\"}")
                .defaultWidth(4)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_POLICIES")
                .build();
        policyStatus.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        policyStatus.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(policyStatus));

        // Project Widgets
        Widget projectProgress = Widget.builder()
                .name("Project Progress")
                .description("Active projects by status and progress")
                .type(WidgetType.PROJECT_PROGRESS)
                .queryConfig("{\"query\": \"project_progress\", \"status\": [\"IN_PROGRESS\", \"PLANNED\"]}")
                .displayConfig("{\"chartType\": \"bar\", \"showProgress\": true}")
                .defaultWidth(8)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_PROJECTS")
                .build();
        projectProgress.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        projectProgress.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(projectProgress));

        // Task Widgets
        Widget taskSummary = Widget.builder()
                .name("Task Summary")
                .description("Tasks by status and priority")
                .type(WidgetType.TASK_SUMMARY)
                .queryConfig("{\"query\": \"task_summary\", \"includeOverdue\": true}")
                .displayConfig("{\"chartType\": \"stackedBar\", \"groupBy\": [\"status\", \"priority\"]}")
                .defaultWidth(6)
                .defaultHeight(4)
                .isActive(true)
                .requiresPermission("VIEW_TASKS")
                .build();
        taskSummary.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        taskSummary.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(taskSummary));

        // KPI Widgets
        Widget kpiMetrics = Widget.builder()
                .name("KPI Metrics")
                .description("Key performance indicators dashboard")
                .type(WidgetType.KPI_METRIC)
                .queryConfig("{\"query\": \"kpi_metrics\", \"kpis\": [\"total_risks\", \"compliance_percentage\", \"open_findings\"]}")
                .displayConfig("{\"chartType\": \"metricCards\", \"layout\": \"grid\"}")
                .defaultWidth(12)
                .defaultHeight(3)
                .isActive(true)
                .build();
        kpiMetrics.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        kpiMetrics.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        widgets.add(widgetRepository.save(kpiMetrics));

        return widgets;
    }

    private void createKPIQueries() {
        // Total Risks KPI
        KPIQuery totalRisks = KPIQuery.builder()
                .name("total_risks")
                .description("Total number of active risks")
                .queryType("JPQL")
                .queryString("SELECT COUNT(r) FROM Risk r WHERE r.status = 'ACTIVE'")
                .targetValue(50.0)
                .unit("count")
                .refreshIntervalSeconds(300)
                .isActive(true)
                .build();
        totalRisks.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        totalRisks.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        kpiQueryRepository.save(totalRisks);

        // Compliance Percentage KPI
        KPIQuery compliancePercentageKPI = KPIQuery.builder()
                .name("compliance_percentage")
                .description("Overall compliance percentage")
                .queryType("SERVICE_METHOD")
                .queryString("complianceService.getOverallCompliancePercentage")
                .targetValue(95.0)
                .unit("%")
                .refreshIntervalSeconds(600)
                .isActive(true)
                .build();
        compliancePercentageKPI.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        compliancePercentageKPI.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        kpiQueryRepository.save(compliancePercentageKPI);

        // Open Findings KPI
        KPIQuery openFindings = KPIQuery.builder()
                .name("open_findings")
                .description("Number of open audit findings")
                .queryType("JPQL")
                .queryString("SELECT COUNT(f) FROM AuditFinding f WHERE f.status = 'OPEN'")
                .targetValue(10.0)
                .unit("count")
                .refreshIntervalSeconds(300)
                .isActive(true)
                .build();
        openFindings.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        openFindings.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        kpiQueryRepository.save(openFindings);

        // Critical Risks KPI
        KPIQuery criticalRisks = KPIQuery.builder()
                .name("critical_risks")
                .description("Number of critical risks")
                .queryType("JPQL")
                .queryString("SELECT COUNT(r) FROM Risk r WHERE r.inherentLikelihood >= 4 AND r.inherentImpact >= 4")
                .targetValue(5.0)
                .unit("count")
                .refreshIntervalSeconds(300)
                .isActive(true)
                .build();
        criticalRisks.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        criticalRisks.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        kpiQueryRepository.save(criticalRisks);

        // Overdue Tasks KPI
        KPIQuery overdueTasks = KPIQuery.builder()
                .name("overdue_tasks")
                .description("Number of overdue tasks")
                .queryType("JPQL")
                .queryString("SELECT COUNT(t) FROM ProjectTask t WHERE t.dueDate < CURRENT_DATE AND t.status != 'COMPLETED'")
                .targetValue(0.0)
                .unit("count")
                .refreshIntervalSeconds(300)
                .isActive(true)
                .build();
        overdueTasks.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        overdueTasks.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        kpiQueryRepository.save(overdueTasks);
    }

    private void createDashboardLayouts(List<Role> roles, List<Widget> widgets) {
        Role riskManagerRole = roles.stream().filter(r -> r.getName().contains("RISK") || r.getName().contains("Risk")).findFirst().orElse(roles.get(0));
        Role complianceRole = roles.stream().filter(r -> r.getName().contains("COMPLIANCE") || r.getName().contains("Compliance")).findFirst().orElse(roles.get(0));
        Role auditRole = roles.stream().filter(r -> r.getName().contains("AUDIT") || r.getName().contains("Audit")).findFirst().orElse(roles.get(0));
        Role adminRole = roles.stream().filter(r -> r.getName().contains("ADMIN") || r.getName().contains("Admin")).findFirst().orElse(roles.get(0));

        // Risk Manager Dashboard
        DashboardLayout riskManagerLayout = DashboardLayout.builder()
                .name("Risk Manager Dashboard")
                .description("Dashboard tailored for risk management activities")
                .roleName("RISK_MANAGER")
                .isDefault(false)
                .layoutConfig("{\"grid\": {\"columns\": 12, \"rows\": 8}, \"widgets\": [{\"id\": 1, \"x\": 0, \"y\": 0, \"w\": 8, \"h\": 6}, {\"id\": 2, \"x\": 8, \"y\": 0, \"w\": 4, \"h\": 4}]}")
                .isActive(true)
                .build();
        riskManagerLayout.setRoles(List.of(riskManagerRole));
        riskManagerLayout.setWidgets(List.of(
                widgets.stream().filter(w -> w.getType() == WidgetType.RISK_HEATMAP).findFirst().orElse(widgets.get(0)),
                widgets.stream().filter(w -> w.getType() == WidgetType.RISK_TREND).findFirst().orElse(widgets.get(1)),
                widgets.stream().filter(w -> w.getType() == WidgetType.KPI_METRIC).findFirst().orElse(widgets.get(9))
        ));
        riskManagerLayout.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        riskManagerLayout.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        layoutRepository.save(riskManagerLayout);

        // Compliance Officer Dashboard
        DashboardLayout complianceLayout = DashboardLayout.builder()
                .name("Compliance Officer Dashboard")
                .description("Dashboard for compliance monitoring and reporting")
                .roleName("COMPLIANCE_OFFICER")
                .isDefault(false)
                .layoutConfig("{\"grid\": {\"columns\": 12, \"rows\": 8}, \"widgets\": [{\"id\": 3, \"x\": 0, \"y\": 0, \"w\": 4, \"h\": 4}, {\"id\": 4, \"x\": 4, \"y\": 0, \"w\": 8, \"h\": 4}]}")
                .isActive(true)
                .build();
        complianceLayout.setRoles(List.of(complianceRole));
        complianceLayout.setWidgets(List.of(
                widgets.stream().filter(w -> w.getType() == WidgetType.COMPLIANCE_PERCENTAGE).findFirst().orElse(widgets.get(2)),
                widgets.stream().filter(w -> w.getType() == WidgetType.CONTROL_EFFECTIVENESS).findFirst().orElse(widgets.get(5)),
                widgets.stream().filter(w -> w.getType() == WidgetType.KPI_METRIC).findFirst().orElse(widgets.get(9))
        ));
        complianceLayout.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        complianceLayout.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        layoutRepository.save(complianceLayout);

        // Audit Manager Dashboard
        DashboardLayout auditLayout = DashboardLayout.builder()
                .name("Audit Manager Dashboard")
                .description("Dashboard for audit management and oversight")
                .roleName("AUDIT_MANAGER")
                .isDefault(false)
                .layoutConfig("{\"grid\": {\"columns\": 12, \"rows\": 8}, \"widgets\": [{\"id\": 4, \"x\": 0, \"y\": 0, \"w\": 6, \"h\": 4}, {\"id\": 5, \"x\": 6, \"y\": 0, \"w\": 6, \"h\": 4}]}")
                .isActive(true)
                .build();
        auditLayout.setRoles(List.of(auditRole));
        auditLayout.setWidgets(List.of(
                widgets.stream().filter(w -> w.getType() == WidgetType.AUDIT_SUMMARY).findFirst().orElse(widgets.get(3)),
                widgets.stream().filter(w -> w.getType() == WidgetType.INCIDENT_SUMMARY).findFirst().orElse(widgets.get(4)),
                widgets.stream().filter(w -> w.getType() == WidgetType.KPI_METRIC).findFirst().orElse(widgets.get(9))
        ));
        auditLayout.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        auditLayout.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        layoutRepository.save(auditLayout);

        // Management Dashboard (Default)
        DashboardLayout managementLayout = DashboardLayout.builder()
                .name("Management Dashboard")
                .description("Executive dashboard with high-level KPIs and summaries")
                .roleName("MANAGEMENT")
                .isDefault(true)
                .layoutConfig("{\"grid\": {\"columns\": 12, \"rows\": 8}, \"widgets\": [{\"id\": 9, \"x\": 0, \"y\": 0, \"w\": 12, \"h\": 3}, {\"id\": 1, \"x\": 0, \"y\": 3, \"w\": 6, \"h\": 4}, {\"id\": 3, \"x\": 6, \"y\": 3, \"w\": 3, \"h\": 4}, {\"id\": 7, \"x\": 9, \"y\": 3, \"w\": 3, \"h\": 4}]}")
                .isActive(true)
                .build();
        managementLayout.setRoles(List.of(adminRole));
        managementLayout.setWidgets(widgets);
        managementLayout.setCreatedAt(toLocalDateTime(Instant.now().minus(30, ChronoUnit.DAYS)));
        managementLayout.setUpdatedAt(toLocalDateTime(Instant.now().minus(1, ChronoUnit.DAYS)));
        layoutRepository.save(managementLayout);
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}

