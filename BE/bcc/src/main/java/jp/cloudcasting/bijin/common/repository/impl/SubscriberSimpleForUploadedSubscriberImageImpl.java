package jp.cloudcasting.bijin.common.repository.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.repository.SubscriberSimpleForUploadedSubscriberImage;
import jp.cloudcasting.bijin.portal.dto.SubscriberSimpleForUploadedSubscriberImageDto;

@Repository
public class SubscriberSimpleForUploadedSubscriberImageImpl implements SubscriberSimpleForUploadedSubscriberImage {

   // SELECT
	private static final String SQL = "SELECT " +
			"s.id, " +
			"u.email, " +
			"j.id, " +
			"c.user_id " +
			"FROM subscriber s " + 
			"INNER JOIN job j ON s.job_id = j.id " + 
			"INNER JOIN client c on j.client_id = c.user_id " +
			"INNER JOIN user u ON u.id = s.model_id ";
	
	@Autowired
    NamedParameterJdbcTemplate jdbcTemplate;
	
	@Override
	public SubscriberSimpleForUploadedSubscriberImageDto find(Long subscriberId) {
		SubscriberSimpleForUploadedSubscriberImageDto dto = jdbcTemplate.queryForObject(createCountSql(subscriberId), setParameter(), (rs, rowNum) -> {
			return new SubscriberSimpleForUploadedSubscriberImageDto(rs.getLong("s.id"), rs.getString("u.email"), rs.getLong("j.id"), rs.getLong("c.user_id"));
		});
		return dto;
	}
	
    private String createCountSql(Long subscriberId) {
        String sql = SQL;
        sql += " where s.id = " + subscriberId;
        return sql;
    }
    
    private ImmutableMap<String, Object> setParameter() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }
}
