package com.smartgrc.backend.app.init;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Helper class to control seeder execution.
 * Set spring.jpa.hibernate.ddl-auto=create-drop or use force-reseed profile to clear and reseed.
 */
@Component
public class SeederHelper {

    @Value("${spring.jpa.hibernate.ddl-auto:update}")
    private String ddlAuto;

    @Value("${seeder.force-reseed:false}")
    private boolean forceReseed;

    public boolean shouldReseed() {
        return "create-drop".equals(ddlAuto) || "create".equals(ddlAuto) || forceReseed;
    }
}

