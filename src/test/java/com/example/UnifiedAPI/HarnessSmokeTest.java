package com.example.UnifiedAPI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class HarnessSmokeTest extends IntegrationTestBase{

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads()
    {
        assertThat(true).isTrue();
    }

    @Test
    void databaseConnectionWorks()
    {
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
    }

    @Test
    void flywayRanAllMigrations()
    {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = 1",
                Integer.class
        );
        assertThat(count).isGreaterThanOrEqualTo(8);
    }



}
