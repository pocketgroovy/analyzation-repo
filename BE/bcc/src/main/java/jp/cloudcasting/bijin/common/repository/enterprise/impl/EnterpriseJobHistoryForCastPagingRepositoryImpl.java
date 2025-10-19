package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseJobHistoryForCastPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseJobHistoryForCastDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class EnterpriseJobHistoryForCastPagingRepositoryImpl implements EnterpriseJobHistoryForCastPagingRepository {


	private static final String SQL_SELECT_BASE =
			"SELECT DISTINCT " +
					"j.id, " +
					"j.job_name, " +
					"j.job_type, " +
					"j.offer_type, " +
					"j.main_img, " +
					"j.work_prefecture_id, " +
					"j.recruitment_end_datetime, " +
					"j.work_start_datetime ";


	//ベースSQL（カウント選択句）
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT(j.id)) ";

	//検索ベースＳＱＬ（結合句）
	private static final String SQL_FROM_BASE = "FROM job j LEFT JOIN offer o ON o.job_id = j.id LEFT JOIN subscriber s ON s.job_id = j.id " ;

	//検索ベースＳＱＬ（条件句）
	private static final String SQL_WHERE_BASE =
			"WHERE " + 
				"j.approval_status = 2 " +
				"AND " +
				"( " +
					"(o.receiver_id = :userId AND o.status = 10) " +
					"OR " +
					"(s.model_id = :userId AND s.subscriber_status = 2 AND EXISTS (SELECT so.order_id FROM settlement_order so WHERE so.order_id = s.settlement_order_id)) " +
				") "
			;


	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;


	/**
	 * 条件検索ページャ取得
	 */
	@Override
	public Page<EnterpriseJobHistoryForCastDto> getJobHistoryPage(
			Pageable pageable,
			long userId,
			int sort
	) {
		Objects.requireNonNull(pageable);

		Integer count = jdbcTemplate.queryForObject(
				createSearchSql(-1, -1, sort, true),
				getSearchParameter(userId, -1, -1),
				Integer.class);

		List<EnterpriseJobHistoryForCastDto> list = jdbcTemplate.query(
				createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sort, false),
				getSearchParameter(userId, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new EnterpriseJobHistoryForCastDto(
							rs.getLong("j.id"),
							rs.getString("j.job_name"),
							rs.getByte("j.job_type"),
							rs.getInt("j.offer_type"),
							rs.getString("j.main_img"),
							rs.getString("j.work_prefecture_id"),
							rs.getDate("j.recruitment_end_datetime"),
							rs.getDate("j.work_start_datetime")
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
			int sort,
			boolean isCount
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		if(!isCount) {
			sql += "LEFT JOIN report r ON (r.offer_id = o.id AND r.reporter_type = 2 AND r.evaluation IS NOT NULL) OR (r.subscriber_id = s.id AND r.reporter_type = 2 AND r.evaluation IS NOT NULL) ";
		}

		sql += SQL_WHERE_BASE;


		if (!isCount) {

			switch (sort) {
				case 1:
					sql += "ORDER BY j.recruitment_end_datetime ASC ";
					break;
				case 2:
					sql += "ORDER BY j.appearance_fee DESC ";
					break;
				case 3:
					sql += "ORDER BY r.id ASC ";
					break;
				default:
					sql += "ORDER BY j.recruitment_start_datetime DESC ";
					break;
			}

		}

		if (startLimit > -1 && endLimit > -1){
			sql += "LIMIT :startLimit, :endLimit ";
		}

		return sql;
	}

	/**
	 * 条件検索パラメータ取得
	 *
	 */
	private ImmutableMap<String, Object> getSearchParameter(
			long userId,
			int startLimit,
			int endLimit
		) 
	{
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		builder.put("userId", userId);

		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}

		return builder.build();
	}

}
