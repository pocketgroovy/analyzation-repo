package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseOfferPagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseOfferDto;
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
public class EnterpriseOfferPagingRepositoryImpl implements EnterpriseOfferPagingRepository {

	private static final String SQL_SELECT_BASE =
			"SELECT " +
					"j.id, " +
					"j.job_name, " +
					"j.job_type, " +
					"j.offer_type, " +
					"j.client_name, " +
					"j.main_img, " +
					"j.work_prefecture_id, " +
					"j.work_start_datetime, " +
					"j.recruitment_end_datetime, " +
					"o.id, " +
					"o.status, " +
					"u.name, " +
					"u.id "
					;

	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

	private static final String SQL_FROM_BASE = "FROM job j INNER JOIN offer o on o.job_id = j.id INNER JOIN model m ON m.user_id = o.receiver_id AND m.agency_code = :agencyCode INNER JOIN user u ON u.id = m.user_id ";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<EnterpriseOfferDto> getEnterpriseJobPageByAgency(String agencyCode, Pageable pageable, String sortColumn, String offerStatus) {

		Integer count = jdbcTemplate.queryForObject(
			createSearchSql(-1, -1, sortColumn, true, offerStatus),
			getSearchParameter(agencyCode, -1, -1),
			Integer.class);

		List<EnterpriseOfferDto> list = jdbcTemplate.query(
			createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sortColumn, false, offerStatus),
			getSearchParameter(agencyCode, (int) pageable.getOffset(), pageable.getPageSize()),
			(rs, rowNum) -> {
				return new EnterpriseOfferDto(
						rs.getLong("j.id"),
						rs.getString("j.job_name"),
						rs.getByte("j.job_type"),
						rs.getInt("j.offer_type"),
						rs.getString("j.client_name"),
						rs.getString("j.main_img"),
						rs.getString("j.work_prefecture_id"),
						rs.getTimestamp("j.work_start_datetime"),
						rs.getTimestamp("j.recruitment_end_datetime"),
						rs.getLong("o.id"),
						rs.getByte("o.status"),
						rs.getString("u.name"),
						rs.getLong("u.id")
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
			String offerStatus
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		if (offerStatus == null) {
			offerStatus = "";
		}

    	switch (offerStatus) {
    		case "unanswered": // 未回答
				sql += "WHERE o.status = 6 ";
    			break;
			case "consideration": // 検討中
				sql += "WHERE o.status IN (7, 8, 9) ";
				break;
			case "establishment": // 成立
				sql += "WHERE o.status = 10 ";
				break;
			case "unsuccessful": // 不成立
				sql += "WHERE o.status IN (2, 3, 4) ";
				break;
			default: // すべて
				sql += "WHERE o.status IN (2, 3, 4, 6, 7, 8, 9, 10) ";
				break;
		}
				
		if (!isCount) {

			if (sortColumn == null || sortColumn == "") {
				sortColumn = "registerDatetime";
			}
			switch (sortColumn) {
				case "registerDatetime": // 新着
					sql += "ORDER BY j.id DESC ";
					break;
				case "recruitmentEndDatetime": // 締切
					sql += "ORDER BY j.recruitment_end_datetime ASC ";
					break;
				case "workStartDatetime": // 稼働予定日
					sql += "ORDER BY j.work_start_datetime ASC ";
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
	private ImmutableMap<String, Object> getSearchParameter(String agencyCode, int startLimit, int endLimit) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}
		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
    }
}