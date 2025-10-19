package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.ModelJobHistoryRepository;
import jp.cloudcasting.bijin.portal.dto.ModelJobHistoryDto;
import jp.cloudcasting.bijin.portal.dto.model.CastPaymentStatementMonthLightDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class ModelJobHistoryRepositoryImpl implements ModelJobHistoryRepository  {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<ModelJobHistoryDto> getModelJobHistory(Long userId,String profileCode,byte searchType,String order,String jobType,String searchStatus,Pageable pageable){
				Objects.requireNonNull(pageable);
				
				//指名案件検索のSQL作成
				String sql_subscriber="";
				String sql_offer="";
				String sql="";
				String sort="";
				Integer count= 0;
				sql_subscriber = createSubscriberSearchSql(userId,searchStatus,searchType,false);
				sql = sql_subscriber;
				if(jobType == null){
					sql_subscriber = createSubscriberSearchSql(userId,searchStatus,searchType,false);
					sql_offer = createOfferSearchSql(userId,searchStatus,searchType,false);
					sql = sql_subscriber + " UNION " + sql_offer;
					count = jdbcTemplate.queryForObject(createSubscriberSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class)
							+ jdbcTemplate.queryForObject(createOfferSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class);

				}else{					
					if(jobType.equals("1")){
						sql_subscriber = createSubscriberSearchSql(userId,searchStatus,searchType,false);
						sql = sql_subscriber;
						count = jdbcTemplate.queryForObject(createSubscriberSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class);
					}else if(jobType.equals("2")){
						sql_offer = createOfferSearchSql(userId,searchStatus,searchType,false);
						sql = sql_offer;
						count = jdbcTemplate.queryForObject(createOfferSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class);
					}else{
						sql_subscriber = createSubscriberSearchSql(userId,searchStatus,searchType,false);
						sql_offer = createOfferSearchSql(userId,searchStatus,searchType,false);
						sql = sql_subscriber + " UNION " + sql_offer;
						count = jdbcTemplate.queryForObject(createSubscriberSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class)
								+ jdbcTemplate.queryForObject(createOfferSearchSql(userId,searchStatus,searchType,true),getSearchParameter(userId, profileCode, -1,-1),Integer.class);
					}
				}
				//ソートの指定
				if(order == null){
					sort = " ORDER BY reported_flag DESC,work_end_datetime DESC";
				}else if (order!=null && order.equals("asc")) {
					sort = " ORDER BY sortDate ASC";
				}else{
					sort = " ORDER BY sortDate DESC";
				}
				sql += sort;

				//表示行数
				if ((int) pageable.getOffset() > -1 && pageable.getPageSize() > -1) {
					sql += " LIMIT :startLimit,:endLimit";
				}
				
				List<ModelJobHistoryDto> dtoList = jdbcTemplate.query(
						sql
						,getSearchParameter(userId, profileCode,(int) pageable.getOffset(), pageable.getPageSize())
						,(rs,rowNum) -> {
							CancelStatus cancelStatus = null;
							CancelType cancelType = null;

							if (ObjectUtils.isNotEmpty(rs.getObject("cancel_status"))) {
								cancelStatus = CancelStatus.getEnum(rs.getByte("cancel_status"));
							}

							if (ObjectUtils.isNotEmpty(rs.getObject("cancel_type"))) {
								cancelType = CancelType.getEnum(rs.getByte("cancel_type"));
							}

						return new ModelJobHistoryDto(
								rs.getLong("job_id")
								,BigIntObfuscator.obfuscateForJobId(rs.getLong("job_id"), rs.getByte("job_type"))
								,BigIntObfuscator.obfuscate(rs.getLong("offer_id"))
								,BigIntObfuscator.obfuscate(rs.getLong("job_id"))
								,rs.getString("job_name")
								,rs.getByte("job_type")
								,rs.getString("main_img")
								,rs.getByte("increase_flag")
								,rs.getByte("subscriber_status")
								,rs.getByte("status")
								,rs.getByte("approval_status")
								,rs.getByte("reporter_type")
								,rs.getLong("offer_id")
								,rs.getLong("subscriber_id")
								,rs.getDate("sortDate")
								,(rs.getString("settlement_order_id") != null ? rs.getLong("settlement_order_id") : null)
								,rs.getDate("recruitment_end_datetime")
								,rs.getByte("admin_approval_flag")
								,rs.getByte("cast_acknowledgment_flag")
								,rs.getDate("work_end_datetime")
								,rs.getByte("reported_flag")
								,rs.getByte("settlement_status")
								,rs.getTimestamp("work_start_datetime")
								,cancelStatus
								,cancelType
								,rs.getLong("clientId")
								);
						}
				);
								
		return new PageImpl<ModelJobHistoryDto>(dtoList, pageable, count);
	}

	@Override
	public Page<CastPaymentStatementMonthLightDto> getModelPaymentHistory(Long userId, String profileCode, byte searchType, String order, String jobType, String searchStatus, Pageable pageable) {
		Objects.requireNonNull(pageable);

		StringBuilder sql = new StringBuilder();
		Integer count = 0;
		sql.append(createPaymentSearchSql(profileCode, searchStatus, searchType, false));
		count = jdbcTemplate.queryForObject(createPaymentSearchSql(profileCode, searchStatus, searchType, true), getSearchParameter(userId, profileCode, -1, -1), Integer.class);
		//ソートの指定
		if (order.equals("asc")) {
			sql.append(" ORDER BY payment_date ASC");
		} else {
			sql.append(" ORDER BY payment_date DESC");
		}

		//表示行数
		if ((int) pageable.getOffset() > -1 && pageable.getPageSize() > -1) {
			sql.append(" LIMIT :startLimit,:endLimit");
		}

		List<CastPaymentStatementMonthLightDto> dtoList = jdbcTemplate.query(
				sql.toString()
				, getSearchParameter(userId, profileCode, (int) pageable.getOffset(), pageable.getPageSize())
				, (rs, rowNum) -> {
					return new CastPaymentStatementMonthLightDto(
							rs.getLong("id"),
							BigIntObfuscator.obfuscate(rs.getLong("id")),
							rs.getString("profile_code"),
							rs.getDate("payment_date"),
							rs.getByte("version")
					);
				}
		);

		return new PageImpl<CastPaymentStatementMonthLightDto>(dtoList, pageable, count);
	}

	//募集
	private String createSubscriberSearchSql(Long userId,String searchStatus,Byte searchType,boolean isCount) {
		
		String sql_select="";
		if(isCount){
			sql_select = "SELECT COUNT(*)";
		}else{
			sql_select ="SELECT s.job_id as job_id,j.job_name as job_name,j.job_type as job_type,j.main_img as main_img,s.increase_flag as increase_flag,s.subscriber_status as subscriber_status,0 as status,j.approval_status as approval_status,COALESCE(r.reporter_type,0) as reporter_type,null as offer_id, s.id as subscriber_id,s.register_datetime as sortDate,s.settlement_order_id as settlement_order_id,j.recruitment_end_datetime as recruitment_end_datetime,ir.admin_approval_flag as admin_approval_flag,ir.cast_acknowledgment_flag as cast_acknowledgment_flag,j.work_end_datetime,(case when r.reporter_type = 2 AND s.settlement_order_id is not null then 1 ELSE 0 END) as reported_flag, s.settlement_status, j.work_start_datetime, jc.status as cancel_status, jc.type as cancel_type, j.client_id as clientId ";
		}
		
		String sql_from =" FROM subscriber s inner join job j ON s.job_id = j.id LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON s.id = r.subscriber_id LEFT JOIN ( SELECT DISTINCT subscriber_id,1 as admin_approval_flag,0 as cast_acknowledgment_flag FROM increase_remuneration where admin_approval_flag = 1 AND cast_acknowledgment_flag = 0 ) ir ON s.id = ir.subscriber_id ";
		String job_cancel = "LEFT JOIN (SELECT jc.job_id, jc.model_id, jc.status, jc.type FROM job_cancel jc JOIN (SELECT max(jc2.id) as id FROM job_cancel jc2 WHERE jc2.model_id = :userId AND jc2.order_type = 0 GROUP BY jc2.job_id, jc2.model_id, jc2.order_id, jc2.order_type) AS rs ON jc.id = rs.id) as jc ON j.id = jc.job_id AND s.model_id = jc.model_id ";
		sql_from += job_cancel;
		String sql_where = " WHERE s.model_id = :userId AND approval_status NOT IN(3,4)";
		//WHERE条件作成
		//種別による検索条件の変更
		Byte status;
		if(!(searchStatus == null || searchStatus.isEmpty())){
			status = Byte.parseByte(searchStatus);
		}else{
			//10=ステータス未選択
			status = (byte)10;
		}
		if (status == (byte) 1) {
			// ステータス:応募中
			sql_where += " AND s.subscriber_status = '0' ";
		}else if( status == (byte) 2) {
			// ステータス:検討中
			sql_where += " AND s.subscriber_status = '3' " ;
		}else if (status == (byte) 3) {
			// ステータス:決済待ち
			sql_where += " AND s.subscriber_status = '2' AND s.settlement_status = '0' ";
		} else if (status == (byte) 4) {
			// ステータス:起用確定
			sql_where += " AND s.subscriber_status = '2' AND s.settlement_status IN('1', '2') ";
		} else if (status == (byte) 5) {
			// ステータス:不採用
			sql_where += " AND s.subscriber_status = '4' ";
		}
		//絞り込み条件 1:完了報告、2:明細書、3:すべて		
		if (searchType == (byte) 1) {
			sql_where += " AND s.subscriber_status =2 AND reporter_type is null AND settlement_order_id is not null ";
		} else if (searchType == (byte) 2) {
			sql_where += " AND s.subscriber_status =2 AND reporter_type = 2 AND settlement_order_id is not null ";
		}
	    return sql_select + sql_from + sql_where;
	}

	private String createPaymentSearchSql(String profileCode,String searchStatus,Byte searchType,boolean isCount) {

		String sql_select="";
		if(isCount){
			sql_select = "SELECT COUNT(1)";
		}else{
			sql_select ="SELECT pm.id, pm.profile_code, pm.payment_date, pm.version";
		}

		String sql_from =" FROM cast_payment_statement_month pm";
		String sql_where = " WHERE pm.profile_code = :profileCode";
		String sql_group = " GROUP BY pm.payment_date, pm.id ";
		if (isCount) {
			return sql_select + sql_from + sql_where;
		}
		return sql_select + sql_from + sql_where + sql_group;
	}
	
	//指名
	private String createOfferSearchSql(Long userId,String searchStatus,Byte searchType,boolean isCount) {
		String sql_select="";
		if(isCount){
			sql_select="SELECT COUNT(*) ";
		}else{
			sql_select="SELECT o.job_id as job_id,j.job_name as job_name,j.job_type as job_type,j.main_img as main_img,o.increase_flag as increase_flag,0 as subscriber_status,o.status as status,j.approval_status as approval_status,COALESCE(r.reporter_type,0) as reporter_type,o.id as offer_id, null as subscriber_id,o.request_date as sortDate,o.settlement_order_id as settlement_order_id,j.recruitment_end_datetime as recruitment_end_datetime,ir.admin_approval_flag as admin_approval_flag,ir.cast_acknowledgment_flag as cast_acknowledgment_flag,j.work_end_datetime,(case when r.reporter_type = 2 AND o.settlement_order_id is not null then 1 ELSE 0 END) as reported_flag, o.settlement_status, j.work_start_datetime, jc.status as cancel_status, jc.type as cancel_type, j.client_id as clientId ";
		}
		String sql_from = "FROM offer o inner join job j ON o.job_id = j.id LEFT OUTER JOIN ( SELECT * FROM report WHERE reporter_type<>1 ) r ON o.id = r.offer_id LEFT JOIN ( SELECT DISTINCT offer_id,1 as admin_approval_flag,0 as cast_acknowledgment_flag FROM increase_remuneration WHERE admin_approval_flag = 1 AND cast_acknowledgment_flag = 0 ) ir ON o.id = ir.offer_id ";
		String job_cancel = "LEFT JOIN (SELECT jc.job_id, jc.model_id, jc.status, jc.type FROM job_cancel jc JOIN (SELECT max(jc2.id) as id FROM job_cancel jc2 WHERE jc2.model_id = :userId AND jc2.order_type = 0 GROUP BY jc2.job_id, jc2.model_id, jc2.order_id, jc2.order_type) AS rs ON jc.id = rs.id) as jc ON j.id = jc.job_id AND o.receiver_id = jc.model_id ";
		sql_from += job_cancel;
		String sql_where = "WHERE o.receiver_id = :userId AND recruitment_start_datetime <= now() ";

		//WHERE条件作成
		//種別による検索条件の変更
		Byte status;
		if(!(searchStatus == null || searchStatus.isEmpty())){
			status = Byte.parseByte(searchStatus);
		}else{
			//10=ステータス未選択
			status = (byte)10;
		}
		if (status == (byte) 1 ) {
			// ステータス:回答待ち
			sql_where += " AND o.status = '6' ";
		} else if (status == (byte) 2) {
			// ステータス:辞退
			sql_where += " AND o.status = '3' ";
		} else if (status == (byte) 3) {
			// ステータス:キャスト検討中
			sql_where += " AND o.status = '7' ";
		} else if (status == (byte) 4) {
			// ステータス:承諾（選考待ち）
			sql_where += " AND o.status = '8' ";
		} else if (status == (byte) 5) {
			// ステータス: 成立（合格）
			sql_where += " AND o.status = '10' ";
		} else if (status == (byte) 6) {
			// ステータス: 不成立
			sql_where += " AND o.status IN ('2','4') ";
		}
		//絞り込み条件 1:完了報告、2:明細書、3:すべて		
		if (searchType == (byte) 1) {
			sql_where += " AND o.status =10 AND reporter_type is null AND settlement_order_id is not null ";
		} else if (searchType == (byte) 2) {
			sql_where += " AND o.status =10 AND reporter_type = 2 AND settlement_order_id is not null ";
		} else {	
			sql_where += " AND (o.status IN(2,3,4,8,10) OR ( o.status NOT IN(0,1,2,3,4,5,8,10) AND recruitment_end_datetime > now()) OR (o.status IN (6,7) AND recruitment_end_datetime < now()))" ;
		}
	    return sql_select + sql_from + sql_where;
	}

	/**
	 * 条件検索パラメータ取得
	 * 
	 * @return
	 */
	private ImmutableMap<String, Object> getSearchParameter(Long userId, String profileCode, int startLimit, int endLimit) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		if (userId != null) {
			builder.put("userId", userId);
		}

		if (profileCode != null) {
			builder.put("profileCode", profileCode);
		}

		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
    }
}