package jp.cloudcasting.bijin.common.repository.impl;

import jp.cloudcasting.bijin.common.repository.ProductionRecommendCastsRepository;
import jp.cloudcasting.bijin.portal.dto.RecommendCastDto;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.google.common.collect.ImmutableMap;

@Repository
public class ProductionRecommendCastsRepositoryImpl implements ProductionRecommendCastsRepository {

	private static final String SQL_SELECT_BASE =
			"SELECT "
			+ "m.user_id AS user_id, "
			+ "u.name AS name, "
			+ "m.profile_code AS profile_code, "
			+ "m.bms_image_hash1 AS bms_image_hash1, "
			+ "m.catch_copy AS catch_copy, "
			+ "m.gender AS gender, "
			+ "m.birthdate AS birthdate, "
			+ "m.height AS height, "
			+ "m.current_prefectures_id AS current_prefectures_id, "
			+ "m.priority AS priority";

	private static final String SQL_SELECT_COUNT_BASE = "SELECT COUNT(*) ";

	private static final String SQL1_FROM_BASE =
			"FROM "
			+ "model m "
			+ "INNER JOIN user u "
			+ "ON u.id = m.user_id "
			+ "INNER JOIN agency a "
			+ "ON a.linked_production_code = m.agency_code ";

	private static final String SQL2_FROM_BASE =
			"FROM "
			+ "model m "
			+ "INNER JOIN user u "
			+ "ON u.id = m.user_id "
			+ "LEFT JOIN agency a "
			+ "ON a.linked_production_code = m.agency_code ";

	private static final String SQL_WHERE_BASE =
			"WHERE "
			+ "u.user_status = 1 "
			+ "AND m.is_open_profile = 1 ";

	private static String SQL_COUNT = "SELECT COUNT(*) FROM model m INNER JOIN user u ON u.id = m.user_id  WHERE u.user_status = 1 AND m.is_open_profile = 1";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<RecommendCastDto> findProductionRecommendCasts(Pageable pageable, String agencyCode) {

		Objects.requireNonNull(pageable);
		List<RecommendCastDto> dtoList = jdbcTemplate.query(
				createProductionRecommendCastsSearchSql((int) pageable.getOffset(), pageable.getPageSize(), agencyCode, false),
				getSearchParameter((int) pageable.getOffset(), pageable.getPageSize(), agencyCode, false),
				(rs, rowNum) -> {
					return new RecommendCastDto(
							rs.getLong("user_id"),
							rs.getString("name"),
							rs.getString("profile_code"),
							rs.getString("bms_image_hash1"),
							rs.getString("catch_copy"),
							rs.getString("gender"),
							rs.getDate("birthdate"),
							rs.getShort("height"),
							rs.getByte("current_prefectures_id")
					);
				});
		Integer count = jdbcTemplate.queryForObject(
				createProductionRecommendCastsSearchSql(-1, -1, agencyCode, true),
				getSearchParameter(-1, -1, agencyCode, true),
				Integer.class);

		return new PageImpl<>(dtoList, pageable, count);
	}

	private String createProductionRecommendCastsSearchSql(int startLimit, int endLimit, String agencyCode, boolean isCount) {
		String sql = "";

		if (isCount) {
			//件数取得
			sql = SQL_COUNT;
		} else {
			if (agencyCode != null) {
				//優先表示するproduction所属キャスト取得
				sql += "(" + SQL_SELECT_BASE + ", 1 AS sort_key ";
				sql += SQL1_FROM_BASE;
				sql += SQL_WHERE_BASE;
				sql += "AND a.code = :agencyCode) ";

				sql += " UNION ALL (";
			}
			//優先度表示以外のキャスト取得
			sql += SQL_SELECT_BASE + ", 2 AS sort_key ";
			sql += SQL2_FROM_BASE;
			sql += SQL_WHERE_BASE;
			if (agencyCode != null) {
				sql += "AND (a.code <> :agencyCode OR a.code IS NULL) ) ";
			}

			//ソートと取得ページ
			sql += "ORDER BY sort_key ASC, priority DESC, user_id DESC ";
			sql += "LIMIT :startLimit, :endLimit ";
		}

		return sql;
	}

	private ImmutableMap<String, Object> getSearchParameter(int startLimit, int endLimit, String agencyCode, boolean isCount) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}
}
