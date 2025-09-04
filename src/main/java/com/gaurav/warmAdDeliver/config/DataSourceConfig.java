package com.gaurav.warmAdDeliver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {
    @Bean
    JdbcTemplate jdbcTemplate(DataSource dataSource){
        var jt= new JdbcTemplate(dataSource);
        jt.setFetchSize(1_000);
        return jt;
    }
}
