package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.AdminPaymentStatementMonthPagingRepository;
import jp.cloudcasting.bijin.portal.dto.admin.CastPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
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
public class AdminPaymentRecordStatementMonthRepositoryImpl implements AdminPaymentStatementMonthPagingRepository {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<CastPaymentStatementMonthDto> findRecord(Pageable pageable, String profileCode, String sort, String order) {

	    Objects.requireNonNull(pageable);

	    List<CastPaymentStatementMonthDto> dtoList;
	    	dtoList = jdbcTemplate.query(
				makeSelectSql(profileCode, sort, order),
				makeSelectParameter(profileCode, pageable),
				(rs,rowNum) -> {
					CastPaymentStatementMonthDto dto = new CastPaymentStatementMonthDto(
							BigIntObfuscator.obfuscate(rs.getLong("id")),
							rs.getString("profile_code"),
							rs.getString("name"),
							rs.getDate("payment_date"),
							rs.getLong("sum_payment_amount"),
							rs.getTimestamp("register_datetime"),
							rs.getByte("version")
							);
					return dto;
				}
		 );
	    
	    // count
	    int count = jdbcTemplate.queryForObject(
	    		makeCountSql(profileCode),
	    		makeCountParameter(profileCode),
	    		Integer.class);

		return new PageImpl<CastPaymentStatementMonthDto>(dtoList, pageable, count);
	}
	
	private String makeSelectSql(String profileCode, String sort, String order) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT apr.id, apr.profile_code, us.name as name, apr.payment_date, apr.sum_payment_amount, apr.register_datetime, apr.version");
		sb.append(" FROM cast_payment_statement_month apr");
		sb.append(" INNER JOIN model md");
		sb.append(" ON apr.profile_code = md.profile_code");
		sb.append(" INNER JOIN user us");
		sb.append(" ON md.user_id = us.id ");
		if (profileCode != null) {
			sb.append("WHERE apr.profile_code = :profileCode ");
		}

		// group
		sb.append("GROUP BY apr.profile_code, apr.payment_date, apr.id ");

		// order by
		String orderBy = "";
		if (Objects.isNull(sort)) {
			sort = "";
		}
		switch (sort) {
			case "castName": {
				orderBy = "us.name ";
				break;
			}
			case "paymentDate": {
				orderBy = "apr.payment_date ";
				break;
			}
			case "sumPaymentAmount": {
				orderBy = "apr.sum_payment_amount ";
				break;
			}
			case "registerDatetime": {
				orderBy = "apr.register_datetime ";
				break;
			}
		}

		// order
		if (StringUtils.isNotBlank(orderBy)) {
			sb.append("ORDER BY ").append(orderBy).append(order).append(", apr.register_datetime DESC ");
		} else {
			sb.append("ORDER BY apr.register_datetime DESC ");
		}
		
		// limit
		sb.append("LIMIT :offset, :size");
		
		return sb.toString();
	}
	
	private ImmutableMap<String, Object> makeSelectParameter(String profileCode, Pageable pageable) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (!Objects.isNull(profileCode)) {
			builder.put("profileCode", profileCode);
		}
		builder.put("offset", (int) pageable.getOffset());
		builder.put("size", pageable.getPageSize());

		return builder.build();
	}
	
	private String makeCountSql(String profileCode) {
		StringBuilder sb = new StringBuilder();
		sb.append("SELECT count(1) FROM cast_payment_statement_month apr ");
		if (!Objects.isNull(profileCode)) {
			sb.append("WHERE profile_code = :profileCode ");
		}
		
		return sb.toString();
	}
	
	private ImmutableMap<String, Object> makeCountParameter(String profileCode) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (!Objects.isNull(profileCode)) {
			builder.put("profileCode", profileCode);
		}

		return builder.build();
	}

}