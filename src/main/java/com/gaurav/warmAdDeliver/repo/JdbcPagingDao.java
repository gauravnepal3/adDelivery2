package com.gaurav.warmAdDeliver.repo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class JdbcPagingDao {
    private final JdbcTemplate jdbc;
    public JdbcPagingDao(JdbcTemplate jdbc){ this.jdbc = jdbc; }

    /** Page raw campaign IDs to avoid loading graphs into heap. */
    public List<Integer> campaignIds(int offset, int limit){
        return jdbc.query(
                "SELECT campaign_id FROM campaign ORDER BY campaign_id OFFSET ? LIMIT ?",
                ps -> { ps.setInt(1, offset); ps.setInt(2, limit); },
                (rs, i) -> rs.getInt(1)
        );
    }
}


