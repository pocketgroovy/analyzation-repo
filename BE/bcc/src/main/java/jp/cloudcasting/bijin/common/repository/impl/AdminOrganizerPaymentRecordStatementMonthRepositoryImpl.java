package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.AdminOrganizerPaymentStatementMonthPagingRepository;
import jp.cloudcasting.bijin.portal.dto.admin.OrganizerPaymentStatementMonthDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class AdminOrganizerPaymentRecordStatementMonthRepositoryImpl implements AdminOrganizerPaymentStatementMonthPagingRepository {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<OrganizerPaymentStatementMonthDto> findRecord(Pageable pageable, String keyword, boolean searchName, boolean searchAgencyCode, String sort, String order) {

	    Objects.requireNonNull(pageable);

	    List<OrganizerPaymentStatementMonthDto> dtoList;
	    	dtoList = jdbcTemplate.query(
				makeSelectSql(keyword, searchName, searchAgencyCode, sort, order),
				makeSelectParameter(keyword, searchName, searchAgencyCode, pageable),
				(rs,rowNum) -> new OrganizerPaymentStatementMonthDto(
						rs.getLong("id"),
						rs.getString("name"),
						rs.getString("production_code"),
						rs.getDate("payment_date"),
						rs.getLong("sum_payment_amount"),
						rs.getTimestamp("create_at")
						)
		 );
	    
	    // count
	    Integer count = jdbcTemplate.queryForObject(
	    		makeCountSql(keyword, searchName, searchAgencyCode),
	    		makeCountParameter(keyword, searchName, searchAgencyCode),
	    		Integer.class);

		return new PageImpl<>(dtoList, pageable, Objects.isNull(count) ? 0 : count);
	}
	
	private String makeSelectSql(String keyword, boolean searchName, boolean searchAgencyCode, String sort, String order) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT p.id, u.name, p.production_code, p.payment_date, p.sum_payment_amount, p.create_at ");
		sb.append(" FROM prod_payment_statement_month p ");
		sb.append(" INNER JOIN client c ");
		sb.append(" ON LOWER(c.agency_code) = LOWER(p.production_code) ");
		sb.append(" INNER JOIN user u ");
		sb.append(" ON c.user_id = u.id ");
		if (StringUtils.isNotBlank(keyword)) {
			if (searchName) {
				sb.append("WHERE u.name like :keyword ");
			}
			if (searchName && searchAgencyCode) {
				sb.append("OR p.production_code like :keyword ");
			} else if (!searchName && searchAgencyCode) {
				sb.append("WHERE p.production_code like :keyword ");
			}
		}

		// order by
		String orderBy = "";
		if (Objects.isNull(sort)) {
			sort = "";
		}
		switch (sort) {
			case "name": {
				orderBy = "u.name ";
				break;
			}
			case "paymentDate": {
				orderBy = "p.payment_date ";
				break;
			}
			case "sumPaymentAmount": {
				orderBy = "p.sum_payment_amount ";
				break;
			}
			case "registerDatetime": {
				orderBy = "p.create_at ";
				break;
			}
		}

		// order
		if (StringUtils.isNotBlank(orderBy)) {
			sb.append("ORDER BY ").append(orderBy).append(order).append(", p.create_at DESC ");
		} else {
			sb.append("ORDER BY p.create_at DESC ");
		}
		
		// limit
		sb.append("LIMIT :offset, :size");
		
		return sb.toString();
	}
	
	private ImmutableMap<String, Object> makeSelectParameter(String keyword, boolean searchName, boolean searchAgencyCode, Pageable pageable) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (StringUtils.isNotBlank(keyword)) {
			if(searchName || searchAgencyCode) {
				builder.put("keyword", "%" + keyword + "%");
			}
		}
		builder.put("offset", (int) pageable.getOffset());
		builder.put("size", pageable.getPageSize());

		return builder.build();
	}
	
	private String makeCountSql(String keyword, boolean searchName, boolean searchAgencyCode) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT count(1) FROM prod_payment_statement_month p ");
		sb.append(" INNER JOIN client c ");
		sb.append(" ON LOWER(c.agency_code) = LOWER(p.production_code) ");
		sb.append(" INNER JOIN user u ");
		sb.append(" ON c.user_id = u.id ");
		if (StringUtils.isNotBlank(keyword)) {
			if (searchName) {
				sb.append("WHERE u.name like :keyword ");
			}
			if (searchName && searchAgencyCode) {
				sb.append("OR p.production_code like :keyword ");
			} else if (!searchName && searchAgencyCode) {
				sb.append("WHERE p.production_code like :keyword ");
			}
		}
		
		return sb.toString();
	}
	
	private ImmutableMap<String, Object> makeCountParameter(String keyword, boolean searchName, boolean searchAgencyCode) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (StringUtils.isNotBlank(keyword)) {
			if(searchName || searchAgencyCode) {
				builder.put("keyword", "%" + keyword + "%");
			}
		}

		return builder.build();
	}

}