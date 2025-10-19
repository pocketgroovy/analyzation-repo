package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseCopyrightAgreementPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCopyrightAgreementDto;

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
public class EnterpriseCopyrightAgreementPagingRepositoryImpl implements EnterpriseCopyrightAgreementPagingRepository {


	private static final String SQL_SELECT_BASE =
			"SELECT DISTINCT " +
					"j.id, " +
					"j.job_name, " +
					"j.job_type, " +
					"j.main_img, " +
					"oi.image_usage_no_limit, " +
					"oi.image_usage_start, " +
					"oi.image_usage_end, " +
					"oi.information_place ";


	//ベースSQL（カウント選択句）
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT(j.id)) ";

	//検索ベースＳＱＬ（結合句）
	private static final String SQL_FROM_BASE = "FROM job j INNER JOIN offer_item oi ON oi.job_id = j.id LEFT JOIN offer o ON o.job_id = j.id LEFT JOIN subscriber s ON s.job_id = j.id " ;

	//検索ベースＳＱＬ（条件句）
	private static final String SQL_WHERE_BASE =
			"WHERE " + 
				"j.approval_status = 2 " +
				"AND " +
				"oi.copyrighted_matterial_limit = 1 " +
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
	public Page<EnterpriseCopyrightAgreementDto> getCopyrightAgreementPage(
			Pageable pageable,
			long userId,
			int filter
	) {
		Objects.requireNonNull(pageable);

		Integer count = jdbcTemplate.queryForObject(
				createSearchSql(-1, -1, filter, true),
				getSearchParameter(userId, -1, -1),
				Integer.class);

		List<EnterpriseCopyrightAgreementDto> list = jdbcTemplate.query(
				createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), filter, false),
				getSearchParameter(userId, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new EnterpriseCopyrightAgreementDto(
							rs.getLong("j.id"),
							rs.getString("j.job_name"),
							rs.getByte("j.job_type"),
							rs.getString("j.main_img"),
							rs.getByte("oi.image_usage_no_limit"),
							rs.getDate("oi.image_usage_start"),
							rs.getDate("oi.image_usage_end"),
							rs.getString("oi.information_place")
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
			int filter,
			boolean isCount
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		sql += "LEFT JOIN report r ON (r.offer_id = o.id AND r.reporter_type = 2 AND r.evaluation IS NOT NULL) OR (r.subscriber_id = s.id AND r.reporter_type = 2 AND r.evaluation IS NOT NULL) ";

		sql += SQL_WHERE_BASE;

		switch (filter) {
			case 1:
				sql += "AND r.id IS NULL "; // 完了報告待ち
				break;
			case 2:
				sql += "AND r.id IS NOT NULL "; // 完了報告済み
				break;
		}

		sql += "ORDER BY j.id DESC "; // オファー新着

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
