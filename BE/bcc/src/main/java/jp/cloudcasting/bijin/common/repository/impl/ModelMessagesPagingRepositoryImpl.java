package jp.cloudcasting.bijin.common.repository.impl;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.repository.ModelMessagesPagingRepository;
import jp.cloudcasting.bijin.portal.dto.model.ModelMessageSearchDto;

@Repository
public class ModelMessagesPagingRepositoryImpl implements ModelMessagesPagingRepository{
	
	private static final String BASE_SQL = 
			"SELECT " +
			"m.sender_datetime AS sender_datetime , " + 
			"m.message AS message , " +
			"m.read_flg AS read_flg, " + 
			"m.receiver_type AS receiver_type, " + 
			"ir.admin_approval_flag AS admin_approval_flag, " +
			"ir.cast_acknowledgment_flag AS cast_acknowledgment_flag, " +
			"o.id AS offer_id, " + 
			"o.status AS offer_status, " + 
			"o.job_id AS offer_job_id, " + 
			"jo.job_type AS offer_job_type, " + 
			"jo.job_name AS offer_job_name, " + 
			"jo.main_img AS offer_main_img, " + 
			"s.id AS subscriber_id, " + 
			"s.job_id AS subscriber_job_id, " + 
			"s.subscriber_status AS subscriber_status, " + 
			"s.settlement_status AS settlement_status, " +
			"js.job_type AS subscriber_job_type, " + 
			"js.job_name AS subscriber_job_name, " + 
			"js.main_img AS subscriber_main_img, " +
			"jo.recruitment_end_datetime " +
			"FROM message m " +
			"  LEFT JOIN increase_remuneration ir ON ir.message_id = m.id " +
			"  LEFT JOIN offer o ON o.id = m.offer_id " + 
			"  LEFT JOIN model mo on mo.user_id = o.receiver_id " + 
			"  LEFT JOIN job jo on jo.id = o.job_id " + 
			"  LEFT JOIN subscriber s ON s.id = m.subscriber_id " + 
			"  LEFT JOIN job js on js.id = s.job_id " +
			"WHERE m.display_flag!=1 ";
	
	private static final String SQL_SELECT_COUNT_BASE_START = 
			"SELECT COUNT(*) FROM( SELECT m.id FROM message m " +
			"  LEFT JOIN increase_remuneration ir On ir.message_id = m.id " +
			"  LEFT JOIN offer o ON o.id = m.offer_id " + 
			"  LEFT JOIN model mo on mo.user_id = o.receiver_id " + 
			"  LEFT JOIN job jo on jo.id = o.job_id " + 
			"  LEFT JOIN subscriber s ON s.id = m.subscriber_id " + 
			"  LEFT JOIN job js on js.id = s.job_id " +
			"WHERE display_flag!=1 ";
	private static final String SQL_SELECT_COUNT_BASE_END = ") count";
	
	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;
	 
	 @Override
	 public Page<ModelMessageSearchDto> selectModelMessageList(
			 byte searchType,
			 List<BigInteger> messageIdList,
			 Pageable pageable) {
		 Objects.requireNonNull(pageable);
		 Integer count = jdbcTemplate.queryForObject(
					createTalentSearchSql(searchType, messageIdList, -1, -1, true),
					getTalentSearchParameter(-1, -1),
					Integer.class);
		 List<ModelMessageSearchDto> messageList = jdbcTemplate.query(createTalentSearchSql(searchType, messageIdList, (int) pageable.getOffset(), pageable.getPageSize(), false),
				 getTalentSearchParameter((int) pageable.getOffset(), pageable.getPageSize()),
				 (rs, rowNum) -> {
					 return new ModelMessageSearchDto(
							 rs.getDate("sender_datetime"),
							 rs.getString("message"),
							 rs.getBoolean("read_flg"),
							 rs.getByte("receiver_type"),
							 rs.getLong("offer_id"),
							 rs.getByte("offer_status"),
							 rs.getLong("offer_job_id"),
							 rs.getByte("offer_job_type"),
							 rs.getString("offer_job_name"),
							 rs.getString("offer_main_img"),
							 rs.getLong("subscriber_id"),
							 rs.getLong("subscriber_job_id"),
							 rs.getByte("subscriber_status"),
							 rs.getByte("subscriber_job_type"),
							 rs.getString("subscriber_job_name"),
							 rs.getString("subscriber_main_img"),
							 rs.getByte("settlement_status"),
							 rs.getByte("admin_approval_flag"),
							 rs.getByte("cast_acknowledgment_flag"),
							 rs.getDate("recruitment_end_datetime")
							 );
				 });
		 return new PageImpl<>(messageList, pageable, count);
	 }
	 
	 /**
	  * 条件検索SQL作成
	  * @param searchType (NotNull)
	  * @param messageIdList (NotNull)
	  * @param startLimit (NotNull)
	  * @param endLimit (NotNull)
	  * @param isCount (NotNull)
	  * @return SQL文字列
	  */
	private String createTalentSearchSql(
			byte searchType,
			List<BigInteger> messageIdList,
			int startLimit,
			int endLimit,
			boolean isCount) {
		String sql = "";
		// countクエリーの場合
		if (isCount == true){
			sql += SQL_SELECT_COUNT_BASE_START;
		} else {
			sql += BASE_SQL;
		}
		/**
		 *  絞り込み条件設定
		 */
		String idList = messageIdList.stream().map(id -> id.toString()).collect(Collectors.joining(","));
		if (!idList.isEmpty()) {
			sql += "AND m.id IN (" + idList + ") ";
		} else {
			sql += "AND m.id IN (0) ";
		}

		// 未読絞り込み
		if (searchType == (byte) 2) {
			sql += "AND (m.read_flg = 0 AND (m.receiver_type = 2 OR m.receiver_type >= 4)) ";
		}
		
		//「合格・検討中」
		if (searchType == (byte) 3) {
			//s.subscriber_status：0=応募中、2=合格、3=検討中
			//o.status：0=事務局承認待ち、6=新規オファー、7=保留/検討中、8=承諾中/合格候補、9=承諾中/合格候補、10=合格
			sql += "AND (s.subscriber_status IN (0, 2, 3) OR o.status IN (0, 6, 7, 8, 9, 10)) ";
		}
		// GROUP BY
		sql += "GROUP BY m.offer_id,m.subscriber_id ";
		// ORDER BY
		sql += "ORDER BY m.sender_datetime DESC";
		// offset limit設定
		if (startLimit > -1 && endLimit > -1){
			sql += " LIMIT :startLimit, :endLimit ";
		}
		// countクエリーの場合
		if (isCount == true){
			sql += SQL_SELECT_COUNT_BASE_END;
		}
		return sql;
	}
	
	/**
	 * 条件検索パラメータ取得
	 * @param startLimit (NotNull)
	 * @param endLimit (NotNull)
	 * @return ImmutableMap (条件検索Builder)
	 */
	private ImmutableMap<String, Object> getTalentSearchParameter(
			int startLimit,
			int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();


		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}

}
