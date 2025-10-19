package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.List;
import java.util.Objects;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseEntryCastRecommendSelectPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseEntryCastRecommendSelectDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EnterpriseEntryCastRecommendSelectPagingRepositoryImpl implements EnterpriseEntryCastRecommendSelectPagingRepository {

	// SELECT
	private static final String SQL_SELECT_BASE =
			"SELECT " +
					"m.user_id, " +
					"m.profile_code, " +
					"u.email, " +
					"u.name, " +
					"m.bms_image_hash1, " +
					"m.image2, " +
					"m.birthdate, " +
					"m.gender, " +
					"m.current_prefectures_id, " +
					"m.prefecture_id, " +
					"m.occupation, " +
					"m.height, " +
					"m.my_appeal, " +
					"m.wish_work_prefecture_id, " +
					"m.experience, " +
					"m.performance, " +
					"m.last_name, " +
					"m.first_name, " +
					"m.last_name_kana, " +
					"m.first_name_kana, " +
					"m.tel, " +
					"m.zip, " +
					"m.address1, " +
					"sn.twitter_account_name, " +
					"m.twitter_follower_count, " +
					"m.instagram_account, " +
					"m.instagram_follower_count, " +
					"(SELECT COUNT(s.id) from subscriber s WHERE s.job_id = :jobId AND s.model_id = m.user_id) AS entryFlg, " +
					"cr.status as cast_recommend_status, " +
					"cr.reason_sending_proposal, " +
					"cr.detailed_reason "
					;

	// SELECT cast_genre_relation
	private static final String SQL_CAST_GENRE_RELATION_BASE = "SELECT genre_id FROM cast_genre_relation WHERE model_id = :modelId ";

	// SELECT（COUNT）
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

	// FROM
	private static final String SQL_FROM_BASE = 
			"FROM " +
					"model m " +
					"INNER JOIN user u ON u.id = m.user_id " +
					"LEFT JOIN sns sn ON sn.model_id = m.user_id " +
					"INNER JOIN cast_recommend cr ON cr.model_id = m.user_id "
					;

	// WHERE
	private static final String SQL_WHERE_BASE = 
			"WHERE " +
					"m.organizer_id = :organizerId " +
					"AND m.agency_code = :agencyCode " +
					"AND u.user_status = 1 " +
					"AND cr.job_id = :jobId "
					;

					
	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<EnterpriseEntryCastRecommendSelectDto> getEntryCastRecommendSelectListPage(Long organizerId, String agencyCode, long jobId, Pageable pageable, String sortColumn, String word) {

		Integer count = jdbcTemplate.queryForObject(
			createSearchSql(-1, -1, sortColumn, true, word),
			getSearchParameter(organizerId, agencyCode, jobId, word, -1, -1),
			Integer.class);

		List<EnterpriseEntryCastRecommendSelectDto> list = jdbcTemplate.query(
			createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sortColumn, false, word),
			getSearchParameter(organizerId, agencyCode, jobId, word, (int) pageable.getOffset(), pageable.getPageSize()),
			(rs, rowNum) -> {
				return new EnterpriseEntryCastRecommendSelectDto(
						rs.getLong("m.user_id"),
						rs.getString("m.profile_code"),
						Crypto.decrypt(rs.getString("u.email")),
						rs.getString("u.name"),
						rs.getString("m.bms_image_hash1"),
						rs.getString("m.image2"),
						rs.getDate("m.birthdate"),
						rs.getString("m.gender"),
						rs.getByte("m.current_prefectures_id"),
						rs.getByte("m.prefecture_id"),
						rs.getString("m.occupation"),
						rs.getShort("m.height"),
						rs.getString("m.my_appeal"),
						jdbcTemplate.query(
							SQL_CAST_GENRE_RELATION_BASE,
							ImmutableMap.of("modelId", rs.getLong("m.user_id")),
							(rs2, rowNum2) -> {
								return rs2.getLong("genre_id");
							}
						),
						rs.getString("m.wish_work_prefecture_id"),
						rs.getString("m.experience"),
						rs.getString("m.performance"),
						rs.getString("m.last_name"),
						rs.getString("m.first_name"),
						rs.getString("m.last_name_kana"),
						rs.getString("m.first_name_kana"),
						Crypto.decrypt(rs.getString("m.tel")),
						Crypto.decrypt(rs.getString("m.zip")),
						Crypto.decrypt(rs.getString("m.address1")),						
						rs.getString("sn.twitter_account_name"),
						rs.getInt("m.twitter_follower_count"),
						Crypto.decrypt(rs.getString("m.instagram_account")),
						rs.getInt("m.instagram_follower_count"),
						rs.getBoolean("entryFlg"),
						rs.getByte("cast_recommend_status"),
						Objects.isNull(rs.getString("cr.reason_sending_proposal")) ? null : rs.getByte("cr.reason_sending_proposal"),
						rs.getString("cr.detailed_reason")
                        );
			});

		return new PageImpl<>(list, pageable, count);
	}


	/**
	 * 条件検索SQL作成
	 *
	 * @return SQL
	 */
	private String createSearchSql(
			int startLimit,
			int endLimit,
			String sortColumn,
			boolean isCount,
			String word
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		sql += SQL_WHERE_BASE;

		if(word != null && word != "") {
			sql += "AND (u.name like :likeWord OR m.profile_code = :word OR m.catch_copy like :likeWord OR m.my_appeal like :likeWord OR m.performance like :likeWord) ";
		}

		if (!isCount) {

			if (sortColumn == null || sortColumn == "") {
				sortColumn = "registDate";
			}
			switch (sortColumn) {
				case "registDate": // 登録日
					sql += "ORDER BY u.id DESC ";
					break;
				case "name": // キャスト名
					sql += "ORDER BY u.name ASC ";
					break;
				case "age": // 年齢
					sql += "ORDER BY m.birthdate DESC ";
					break;
				case "instagramCount": // Instagram（フォロワー数）
					sql += "ORDER BY m.instagram_follower_count DESC ";
					break;
				case "twitterCount": // Twitter（フォロワー数）
					sql += "ORDER BY m.twitter_follower_count DESC ";
					break;
				default: // 登録日
					sql += "ORDER BY u.id DESC ";
					break;
			}

		}

		if (startLimit > -1 && endLimit > -1) {
			sql += "LIMIT :startLimit, :endLimit ";
		}

		return sql;
	}

	/**
	 * 条件検索パラメータ取得
	 * 
	 * @return
	 */
	private ImmutableMap<String, Object> getSearchParameter(Long organizerId, String agencyCode, long jobId, String word, int startLimit, int endLimit) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		if (organizerId != null) {
			builder.put("organizerId", organizerId);
		}

		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}

		builder.put("jobId", jobId);

		if(word != null && word != "") {
			builder.put("word", word);
			builder.put("likeWord", "%" + word + "%");
		}		

		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
    }
}
