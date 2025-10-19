package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseDoneOfferPagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseDoneOfferDto;
import jp.cloudcasting.bijin.portal.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.thymeleaf.util.ListUtils;

import java.util.List;
import java.util.Objects;

@Repository
public class EnterpriseDoneOfferPagingRepositoryImpl implements EnterpriseDoneOfferPagingRepository {

	// SELECT
	private static final String SQL_SELECT_BASE =
			"SELECT DISTINCT " +
					"j.id, " +
					"j.job_name, " +
					"j.job_type, " +
					"j.offer_type, " +
					"j.client_name, " +
					"j.main_img, " +
					"j.work_prefecture_id, " +
					"j.work_start_datetime, " +
					"j.recruitment_end_datetime, " +
					"ec.entry_count, " +
					"ec.reject_count, " +
					"ec2.report_count, " +
					"ec3.confirm_count "
					;

	// SELECT（COUNT）
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT j.id) ";

	// FROM
	private static final String SQL_FROM_BASE = 
			"FROM " +
					"job j " +
					"INNER JOIN subscriber s ON s.job_id = j.id " +
					"INNER JOIN model m ON m.user_id = s.model_id AND m.agency_code = :agencyCode " + 
					"LEFT JOIN " + 
					"( " + 
						"SELECT " + 
							"j2.id AS id, " + 
							"COUNT(*) AS entry_count, " +
							"COUNT(s2.subscriber_status IN (1, 4) OR NULL) AS reject_count " + 
						"FROM job j2 " + 
							"INNER JOIN subscriber s2 ON s2.job_id = j2.id " + 
							"INNER JOIN model m2 ON m2.user_id = s2.model_id AND m2.agency_code = :agencyCode " + 
							"GROUP BY j2.id " + 
					") " +
					"AS ec ON j.id = ec.id " + 

					"LEFT JOIN " + 
					"( " + 
						"SELECT " + 
							"j3.id AS id, " + 
							"COUNT(*) AS report_count " + 
						"FROM job j3 " + 
							"INNER JOIN subscriber s3 ON s3.job_id = j3.id " + 
							"INNER JOIN model m3 ON m3.user_id = s3.model_id AND m3.agency_code = :agencyCode " + 
							"INNER JOIN report r ON r.subscriber_id = s3.id " + 
							"WHERE " + 
							"r.reporter_type = 2 AND r.evaluation IS NOT NULL " + 
							"GROUP BY j3.id " + 
					") " +
					"AS ec2 ON j.id = ec2.id " + 

					"LEFT JOIN " + 
					"( " + 
						"SELECT " + 
							"j4.id AS id, " + 
							"COUNT(*) AS confirm_count " + 
						"FROM job j4 " + 
							"INNER JOIN subscriber s4 ON s4.job_id = j4.id " + 
							"INNER JOIN settlement_order so ON so.order_id = s4.settlement_order_id " + 
							"INNER JOIN model m4 ON m4.user_id = s4.model_id AND m4.agency_code = :agencyCode " + 
							"WHERE " + 
							"s4.subscriber_status = 2 " + 
							"GROUP BY j4.id " + 
					") " +
					"AS ec3 ON j.id = ec3.id "
					;

	// WHERE
	private static final String SQL_WHERE_BASE = 
			"WHERE " +
					"j.job_type = 0 " +
					"AND j.approval_status = 2 "
					;

					
	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<EnterpriseDoneOfferDto> getEntryDoneOfferListPage(String agencyCode, Pageable pageable, String sortColumn, String filterColumn) {

		Integer count = jdbcTemplate.queryForObject(
			createSearchSql(-1, -1, sortColumn, true, filterColumn),
			getSearchParameter(agencyCode, -1, -1, filterColumn),
			Integer.class);

		List<EnterpriseDoneOfferDto> list = jdbcTemplate.query(
			createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sortColumn, false, filterColumn),
			getSearchParameter(agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), filterColumn),
			(rs, rowNum) -> {
				return new EnterpriseDoneOfferDto(
						rs.getLong("j.id"),
						rs.getString("j.job_name"),
						rs.getByte("j.job_type"),
						rs.getInt("j.offer_type"),
						rs.getString("j.client_name"),
						rs.getString("j.main_img"),
						rs.getString("j.work_prefecture_id"),
						rs.getTimestamp("j.work_start_datetime"),
						rs.getTimestamp("j.recruitment_end_datetime"),
						rs.getInt("ec.entry_count"),
						rs.getInt("ec.reject_count"),
						rs.getInt("ec2.report_count"),
						rs.getInt("ec3.confirm_count")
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
			String filterColumn
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		sql += SQL_WHERE_BASE;

		if (filterColumn != null && filterColumn != "") {
			switch (filterColumn) {
				case "done": // エントリー済み
					sql += "AND COALESCE(ec3.confirm_count, 0) = 0 AND (COALESCE(ec.entry_count, 0) - COALESCE(ec.reject_count, 0)) > 0 ";
					break;
				case "end": // エントリー終了
					sql += "AND (COALESCE(ec.entry_count, 0) - COALESCE(ec.reject_count, 0)) = 0 ";
					break;
				case "confirm": // 起用確定
					sql += "AND COALESCE(ec3.confirm_count, 0) > 0 AND COALESCE(ec2.report_count, 0) <> (COALESCE(ec.entry_count, 0) - COALESCE(ec.reject_count, 0)) ";
					break;
				case "complete": // 完了
					sql += "AND COALESCE(ec2.report_count, 0) > 0 AND COALESCE(ec2.report_count, 0) = (COALESCE(ec.entry_count, 0) - COALESCE(ec.reject_count, 0)) ";
					break;
				default:
					break;
			}			
		}

		if (!isCount) {

			if (sortColumn == null || sortColumn == "") {
				sortColumn = "registerDatetime";
			}
			switch (sortColumn) {
				case "registerDatetime": // 新着
					sql += "ORDER BY j.id DESC ";
					break;
				case "entryCount": // 応募人数が多い
					sql += "ORDER BY ec.entry_count DESC ";
					break;
				case "recruitmentEndDatetime": // 締切
					sql += "ORDER BY j.recruitment_end_datetime ASC ";
					break;
				case "appearanceFee": // 報酬が高い
					sql += "ORDER BY j.appearance_fee DESC ";
					break;
				default: // 新着
					sql += "ORDER BY j.id DESC ";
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
	private ImmutableMap<String, Object> getSearchParameter(String agencyCode, int startLimit, int endLimit, String filterColumn) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}

		if (agencyCode != null) {
			builder.put("likeAgencyCode", "%" + agencyCode + "%");
		}

		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
    }
}