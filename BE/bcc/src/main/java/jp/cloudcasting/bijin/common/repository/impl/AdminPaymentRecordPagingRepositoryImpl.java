package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.AdminPaymentRecordPagingRepository;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class AdminPaymentRecordPagingRepositoryImpl implements AdminPaymentRecordPagingRepository {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<AdminPaymentRecordDto> findRecord(Pageable pageable, String profileCode, String sort, String order) {

	    Objects.requireNonNull(pageable);

	    List<AdminPaymentRecordDto> dtoList;
	    	dtoList = jdbcTemplate.query(
				makeSelectSql(profileCode, sort, order),
				makeSelectParameter(profileCode, pageable),
				(rs,rowNum) -> {
					AdminPaymentRecordDto dto = new AdminPaymentRecordDto(
							rs.getLong("id"),
							rs.getString("profile_code"),
							rs.getString("name"),
							rs.getString("address"),
							rs.getString("part1"),
							rs.getString("part2"),
							rs.getString("part3"),
							rs.getString("part4"),
							rs.getString("part5"),
							rs.getString("detail1"),
							rs.getString("detail2"),
							rs.getString("detail3"),
							rs.getString("detail4"),
							rs.getString("detail5"),
							rs.getString("payment1"),
							rs.getString("payment2"),
							rs.getString("payment3"),
							rs.getString("payment4"),
							rs.getString("payment5"),
							rs.getString("payment6"),
							rs.getString("payment7"),
							rs.getString("payment8"),
							rs.getString("payment9"),
							rs.getString("payment10"),
							rs.getString("source1"),
							rs.getString("source2"),
							rs.getString("source3"),
							rs.getString("source4"),
							rs.getString("source5"),
							rs.getString("source6"),
							rs.getString("source7"),
							rs.getString("source8"),
							rs.getString("source9"),
							rs.getString("source10"),
							rs.getString("summary"),
							rs.getString("my_number"),
							rs.getString("era_name"),
							rs.getString("payment_year"),
							rs.getString("admin_name"),
							rs.getString("admin_address"),
							rs.getString("admin_tel"),
							rs.getString("admin_corporate_number"),
							rs.getString("tax_office_number"),
							rs.getString("reference_number"),
							rs.getString("document_type"),
							rs.getByte("status"),
							rs.getTimestamp("created"),
							rs.getTimestamp("updated")
							);
					return dto;
				}
		 );
	    
	    // count
	    int count = jdbcTemplate.queryForObject(
	    		makeCountSql(profileCode),
	    		makeCountParameter(profileCode),
	    		Integer.class);

		return new PageImpl<AdminPaymentRecordDto>(dtoList, pageable, count);
	}
	
	private String makeSelectSql(String profileCode, String sort, String order) {
		String sql = "";
		sql += "SELECT * FROM admin_payment_record apr ";
		if (profileCode != null) {
			sql += "WHERE profile_code = :profileCode ";
		}
		
		// order
		sql += "ORDER BY ";
		if (sort == null) {
			sql += "apr.id ";
		} else {
			sql += sort + " ";
		}
		
		// sort
		order = (order == null) ? "desc" : order;
		sql += order + " ";
		
		// limit
		sql += "LIMIT :offset, :size";
		
		return sql;
	}
	
	private ImmutableMap<String, Object> makeSelectParameter(String profileCode, Pageable pageable) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (profileCode != null) {
			builder.put("profileCode", profileCode);
		}
		builder.put("offset", (int) pageable.getOffset());
		builder.put("size", pageable.getPageSize());

		return builder.build();
	}
	
	private String makeCountSql(String profileCode) {
		String sql = "";
		sql += "SELECT count(1) FROM admin_payment_record apr ";
		if (profileCode != null) {
			sql += "WHERE profile_code = :profileCode ";
		}
		
		return sql;
	}
	
	private ImmutableMap<String, Object> makeCountParameter(String profileCode) {

		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (profileCode != null) {
			builder.put("profileCode", profileCode);
		}

		return builder.build();
	}

}