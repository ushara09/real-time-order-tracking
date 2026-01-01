package com.example.order_service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfig implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static boolean initialized = false;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // Only run once after the application context is fully initialized
        if (!initialized) {
            fixOrdersTable();
            initialized = true;
        }
    }

    private void fixOrdersTable() {
        try {
            // Check if the table exists first
            String checkTableSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'orders'";
            Integer tableCount = jdbcTemplate.queryForObject(checkTableSql, Integer.class);
            
            if (tableCount != null && tableCount > 0) {
                // Fix the id column to have AUTO_INCREMENT
                String sql = "ALTER TABLE orders MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT";
                jdbcTemplate.execute(sql);
                logger.info("Successfully fixed orders table: id column now has AUTO_INCREMENT");
            } else {
                logger.debug("Orders table does not exist yet, Hibernate will create it with AUTO_INCREMENT");
            }
        } catch (Exception e) {
            // If there's an error, log it but don't fail startup
            // The table might already be correct or Hibernate will create it properly
            logger.warn("Could not alter orders table (this is OK if table doesn't exist yet or is already correct): {}", e.getMessage());
        }
    }
}

