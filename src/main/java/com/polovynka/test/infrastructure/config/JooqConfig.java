package com.polovynka.test.infrastructure.config;

import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * JOOQ configuration for database access.
 * 
 * <p>This configuration provides a DSLContext bean that can be used
 * throughout the application for database operations using JOOQ.</p>
 */
@Configuration
public class JooqConfig {
    
    @Autowired
    private DataSource dataSource;
    
    /**
     * Creates a JOOQ DSLContext bean.
     * 
     * @return the configured DSLContext
     */
    @Bean
    public DSLContext dslContext() {
        return DSL.using(dataSource, SQLDialect.POSTGRES);
    }
}
