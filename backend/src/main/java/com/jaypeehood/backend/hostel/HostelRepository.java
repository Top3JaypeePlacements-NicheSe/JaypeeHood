package com.jaypeehood.backend.hostel;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class HostelRepository {

    private final JdbcClient jdbcClient;

    public HostelRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<HostelResponse> findAllOrderedByCode() {
        return jdbcClient.sql("""
                SELECT id, code
                FROM hostel
                ORDER BY code ASC
                """)
                .query(HostelResponse.class)
                .list();
    }
}
