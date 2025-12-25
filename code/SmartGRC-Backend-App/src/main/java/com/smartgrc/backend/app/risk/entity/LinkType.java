package com.smartgrc.backend.app.risk.entity;

/**
 * UC-R2: Types of entities that can be linked to risks.
 */
public enum LinkType {
    CONTROL,      // Link to a control
    STANDARD,     // Link to a standard/framework
    ASSET,        // Link to an asset
    POLICY,       // Link to a policy
    PROGRAM,      // Link to a program
    OTHER         // Other entity types
}

