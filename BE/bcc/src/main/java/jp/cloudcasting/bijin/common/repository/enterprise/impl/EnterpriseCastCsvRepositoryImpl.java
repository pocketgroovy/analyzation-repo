package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseCastCsvRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastCsvDto;

@Repository
public class EnterpriseCastCsvRepositoryImpl implements EnterpriseCastCsvRepository {

	private static final String SQL =
			"SELECT " +
					"u.name, " +
					"m.profile_code, " +
					"m.gender, " +
					"m.birthdate, " +
					"m.current_prefectures_id, " +
					"m.prefecture_id, " +
					"s.twitter_account_name, " +
					"m.twitter_follower_count, " +
					"m.instagram_account, " +
					"m.instagram_follower_count, " +
					"m.youtube_url, " +
					"m.blog_url, " +
					"m.mail_magazine " +
					"FROM " +
					"user u " +
					"INNER JOIN " +
					"model m " +
					"ON u.id = m.user_id " +
					"LEFT JOIN " +
					"sns s " +
					"ON " +
					"u.id = s.model_id " +
                    "WHERE " +
                    "m.agency_code = :agencyCode " +
                    "AND " +
					"u.user_status = 1 " +
					"ORDER BY " +
					"u.created " +
					"DESC ";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public List<EnterpriseCastCsvDto> makeCastCsv(String agencyCode) {

		List<EnterpriseCastCsvDto> casts = jdbcTemplate.query(
		        SQL,
				new MapSqlParameterSource().addValue("agencyCode", agencyCode),
				(rs, rowNum) -> {
					return new EnterpriseCastCsvDto(
							rs.getString("u.name"),
							rs.getString("m.profile_code"),
							rs.getString("m.gender"),
							rs.getDate("m.birthdate"),
							rs.getByte("m.current_prefectures_id"),
							rs.getByte("m.prefecture_id"),
							rs.getString("s.twitter_account_name"),
							rs.getInt("m.twitter_follower_count"),
							Crypto.decrypt(rs.getString("m.instagram_account")),
							rs.getInt("m.instagram_follower_count"),
							Crypto.decrypt(rs.getString("m.youtube_url")),
							Crypto.decrypt(rs.getString("m.blog_url")),
							rs.getBoolean("m.mail_magazine")
					);
				});

		return casts;
	}

}