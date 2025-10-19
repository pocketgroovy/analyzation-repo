package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.repository.MailInfoRepository;
import jp.cloudcasting.bijin.portal.dto.MailInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * HBLAB 20210129 get data send mail repository
 */
@Repository
public class MailInfoRepositoryImpl implements MailInfoRepository {


    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    //Get job nam and user info
    @Override
    public List<MailInfoDto> getMailInfo(long jobId, byte status, long jobType) {
        CryptoConverter cryptoConverter = new CryptoConverter();
        List<MailInfoDto> list = jdbcTemplate.query(
                chooseSql(jobType),
                getParameter(jobId, status),
                (rs, rowNum) -> {
                    return new MailInfoDto(
                            rs.getLong("id"),
                            jobType == 0 ? cryptoConverter.convertToEntityAttribute(rs.getString("name")) : rs.getString("name"),
                            cryptoConverter.convertToEntityAttribute(rs.getString("email")),
                            rs.getString("job_name")
                    );
                });
        return list;
    }

    //Set param to Sql
    private ImmutableMap<String, Object> getParameter(long jobId, byte status) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("status", status);
        builder.put("jobId", jobId);
        return builder.build();
    }

    //get sql for job type
    private String chooseSql(long jobType) {
        String sql = "";
        if (jobType == 1) {
            sql = "SELECT\n" +
                    "    o.id\n" +
                    "    , u.name\n" +
                    "    , u.email\n" +
                    "    , j.job_name \n" +
                    "FROM\n" +
                    "    offer o join user u \n" +
                    "        on o.receiver_id = u.id join job j \n" +
                    "        on j.id = o.job_id \n" +
                    "WHERE\n" +
                    "   o.job_id = :jobId\n" +
                    "    AND o.status = :status";
        } else if (jobType == 0) {
            sql = "SELECT\n" +
                    "    s.id\n" +
                    "    , s.nickname as name\n" +
                    "    , u.email\n" +
                    "    , j.job_name \n" +
                    "FROM\n" +
                    "    subscriber s join job j \n" +
                    "        on s.job_id = j.id \n" +
                    " INNER JOIN user u ON u.id = s.model_id \n" +
                    "WHERE\n" +
                    "    s.job_id = :jobId \n" +
                    "    AND s.subscriber_status = :status";
        }
        return sql;
    }
}
