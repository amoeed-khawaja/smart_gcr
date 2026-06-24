package com.smartgrc.backend.app.asset.entity;

/**
 * UC-S2: Types of nodes in a data flow
 */
public enum DataFlowNodeType {
    SOURCE,      // Where data originates
    DESTINATION, // Where data ends up
    INTERMEDIATE, // Intermediate processing point
    STORAGE      // Data storage location
}

