package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.JobAlertRepository;
import jp.cloudcasting.bijin.portal.dto.JobAlertDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.thymeleaf.util.ListUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class JobAlertRepositoryImpl implements JobAlertRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<JobAlertDto> getJobAlertList(String profileCode, long receiverId) {

        if(profileCode == null || receiverId == 0) {
            return null;
        }
        List<JobAlertDto> dtoList = jdbcTemplate.query(
            createSearchSql(profileCode, receiverId),
            getSearchParameter(),
            (rs, rowNum1) -> {
                return new JobAlertDto(
                        rs.getLong("j.id"),
                        rs.getString("j.job_name"),
                        rs.getByte("j.job_type"),
                        BigIntObfuscator.obfuscateForJobId(rs.getLong("j.id"), rs.getByte("j.job_type")),
                        rs.getString("j.main_img"),
                        rs.getInt("j.offer_type"),
                        rs.getString("j.work_prefecture_id"),
                        rs.getTimestamp("j.work_start_datetime"),
                        rs.getLong("s.id"),
                        rs.getLong("o.id"),
                        BigIntObfuscator.obfuscate(rs.getLong("o.id"))
                );
            });
            
        return dtoList;
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(final String profileCode, final long receiverId) {
        String sql="SELECT ";

            sql += "j.id, "
                    + "j.job_name, "
                    + "j.job_type, "
                    + "j.main_img, "
                    + "j.offer_type, "
                    + "j.work_prefecture_id, "
                    + "j.work_start_datetime, "
                    + "s.id, "
                    + "o.id ";

        //必要なテーブルをjoin
        sql += " FROM job j "
                + " LEFT JOIN subscriber s ON s.job_id = j.id "
                + " LEFT JOIN offer o ON o.job_id = j.id ";

        //WHERE条件作成
        String where = " WHERE ";

        where += " ( "
            + " (o.receiver_id = " + receiverId + " AND o.status = 10) "
            + " OR "
            + " (s.profile_code = '" + profileCode + "' AND s.subscriber_status = 2 AND s.settlement_status IN (1, 2))) "
            + " AND j.work_start_datetime >= now() "
            + " AND j.work_start_datetime < DATE_ADD(CURDATE(),interval 4 day) ";
        sql += where;

        String orderby = " ORDER BY ";
        orderby += " j.work_start_datetime ASC ";
        sql += orderby;

        return sql;
    }

    /**
     * 条件パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }

}
