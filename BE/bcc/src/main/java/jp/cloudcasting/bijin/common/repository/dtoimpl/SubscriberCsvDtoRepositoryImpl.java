package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.SubscriberCsvDtoRepository;
import jp.cloudcasting.bijin.portal.dto.csv.SubscriberCsvDto;

import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class SubscriberCsvDtoRepositoryImpl implements SubscriberCsvDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    JobCancelService jobCancelService;
    

    @Override
    public Integer count(Long jobId) {
        Integer count = jdbcTemplate.queryForObject(
        createCountSql(jobId),
        getSearchParameter(),
        Integer.class);
        return count;
    }


    @Override
    public List<SubscriberCsvDto> findByList(Long jobId) {
        return jdbcTemplate.query(
                createSearchSql(jobId),
                (rs, rowNum1) -> {
                    return new SubscriberCsvDto(
                            rs.getLong("s.id"),
                            rs.getLong("s.job_id"),
                            rs.getString("s.profile_code"),
                            rs.getString("m.agency_code"),
                            rs.getString("s.image_path"),
                            rs.getByte("s.subscriber_status"),
                            rs.getString("s.nickname"),
                            rs.getString("s.tel"),
                            rs.getString("s.free_answer1"),
                            rs.getString("s.free_answer2"),
                            rs.getString("s.free_answer3"),
                            rs.getString("s.free_answer4"),
                            rs.getString("s.free_answer5"),
                            rs.getString("s.picture1"),
                            rs.getString("s.picture2"),
                            rs.getString("s.movie"), //HBLAB 20210319 Add video label
                            rs.getTimestamp("s.register_datetime"),
                            rs.getTimestamp("s.work_end_datetime"),
                            rs.getString("s.remarks"),
                            rs.getInt("j.appearance_fee"),
                            rs.getByte("s.increase_flag"),
                            rs.getInt("s.add_fee"),
                            rs.getInt("s.cast_service_commission"),
                            rs.getByte("u.type_id"),
                            rs.getTimestamp("od.operation_start_datetime"),
                            rs.getTimestamp("od.operation_end_datetime"),
                            rs.getString("s.video_url")
                    );
                });
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createCountSql(Long jobId) {
        String sql="SELECT COUNT(*) ";

        //必要なテーブルをjoin
        sql += "FROM subscriber s "
            + " INNER JOIN job j ON s.job_id = j.id "
            + " INNER JOIN user u ON j.client_id = u.id "
            + " INNER JOIN model m ON s.profile_code = m.profile_code ";
        
        if (jobId != null) {
            //WHERE条件作成
            sql += " WHERE s.job_id = " + jobId;
        }

        return sql;
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(Long jobId) {
        String sql="SELECT ";

        sql += "    s.id, "
            + " s.job_id, "
            + " s.profile_code, "
            + " m.agency_code, "
            + " s.image_path, "
            + " s.subscriber_status, "
            + " s.nickname, "
            + " s.tel, "
            + " s.free_answer1, "
            + " s.free_answer2, "
            + " s.free_answer3, "
            + " s.free_answer4, "
            + " s.free_answer5, "
            + " s.picture1, "
            + " s.picture2, "
            + " s.movie, " //HBLAB 20210319 Add video label
            + " s.register_datetime, "
            + " s.work_end_datetime, "
            + " s.remarks, "
            + " j.appearance_fee, "
            + " s.increase_flag, "
            + " s.add_fee, "
            + " s.cast_service_commission, "
            + " u.type_id, "
            + " m.user_id, "
            + " od.operation_start_datetime, "
            + " od.operation_end_datetime, "
            + " s.video_url ";

        //必要なテーブルをjoin
        sql += "FROM subscriber s "
            + " INNER JOIN job j ON s.job_id = j.id "
            + " INNER JOIN user u ON j.client_id = u.id "
            + " INNER JOIN model m ON s.profile_code = m.profile_code "
            + " LEFT JOIN operation_detail od ON (od.job_id = j.id AND od.cast_id = s.model_id) ";
        
        if (jobId != null) {
            //WHERE条件作成
            sql += " WHERE s.job_id = " + jobId;
        }

        return sql;
    }


    /**
     * 条件パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }

}
