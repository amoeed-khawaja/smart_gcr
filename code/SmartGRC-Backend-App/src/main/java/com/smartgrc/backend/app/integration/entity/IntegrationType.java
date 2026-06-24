package com.smartgrc.backend.app.integration.entity;

/**
 * UC-X2: Types of integrations
 */
public enum IntegrationType {
    TICKET_SYSTEM,  // Jira, ServiceNow, etc.
    CMDB,           // Configuration Management Database
    IDP,            // Identity Provider
    SIEM,           // Security Information and Event Management
    GRC_TOOL,       // Other GRC tools
    CUSTOM_API      // Custom REST API
}

