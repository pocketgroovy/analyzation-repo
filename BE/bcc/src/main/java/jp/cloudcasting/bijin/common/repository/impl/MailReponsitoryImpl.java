package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.MailRepository;
import jp.cloudcasting.bijin.portal.dto.JobForMailDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MailReponsitoryImpl implements MailRepository {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String SQL_JOB = "SELECT j.id, j.job_name, j.client_name, j.client_id FROM job j WHERE j.id = :jobId";

    @Override
    public JobForMailDto getJobById(Long jobId) {
        List<JobForMailDto> dtoList = jdbcTemplate.query(
                SQL_JOB,
                getJobPageParameter(jobId, "jobId"),
                (rs, rowNum) -> {
                    return new JobForMailDto(
                            rs.getLong("id"),
                            rs.getString("job_name"),
                            rs.getString("client_name"),
                            rs.getLong("client_id")
                    );
                }
        );
        return (dtoList.size() == 0) ? null : dtoList.get(0);
    }

    /**
     * 条件検索パラメータ取得
     *
     * @param jobId
     * @return
     */
    private ImmutableMap<String, Object> getJobPageParameter(Long jobId, String key) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put(key, jobId);
        return builder.build();
    }
}
