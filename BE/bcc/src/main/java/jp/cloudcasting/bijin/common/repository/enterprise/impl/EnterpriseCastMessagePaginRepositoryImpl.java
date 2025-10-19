package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseCastMessagePagingRepository;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseMessageListDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.crypto.Crypto;

import java.util.List;
import java.util.Objects;

@Repository
public class EnterpriseCastMessagePaginRepositoryImpl implements EnterpriseCastMessagePagingRepository  {

	private static final String SQL_SELECT_BASE =
			"SELECT " +
					"ui.id, " +
					"ui.job_name, " +
					"ui.job_type, " +
					"ui.subscriber_Id, " +
					"ui.offer_Id, " +
					"ui.user_id, " +
					"ui.castName, " +
					"ui.bms_image_hash1, " +
					"ui.client_name, " +
					"ui.sender_datetime, " +
					"ui.unread_count, " +
					"ui.last_message, " +
					"ui.result_status, " +
					"ui.cancelType "
					;

	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

	private static final String SQL_FROM_BASE = 
			"FROM " +
					"( " +
					"( " +
					"SELECT DISTINCT " +
					"j.id AS id, " +
					"j.job_name AS job_name, " +
					"j.job_type AS job_type, " +
					"s.id AS subscriber_Id, " +
					"null AS offer_Id, " +
					"m.user_id AS user_id, " +
					"u.name AS castName, " +
					"m.bms_image_hash1 AS bms_image_hash1, " +
					"j.client_name AS client_name, " +
					"(SELECT MAX(ms.sender_datetime) FROM message ms WHERE ms.subscriber_id = s.id AND ms.display_flag = 0) AS sender_datetime, " +
					"(SELECT count(*) FROM message ms WHERE ms.subscriber_id = s.id AND ms.read_flg = 0 AND ms.receiver_type = 2 AND ms.display_flag = 0) AS unread_count, " +
					"(SELECT count(*) FROM message ms WHERE ms.subscriber_id = s.id AND ms.display_flag = 0) AS message_count, " +
					"(SELECT ms.message FROM message ms WHERE ms.subscriber_id = s.id AND ms.display_flag = 0 ORDER BY ms.sender_datetime DESC LIMIT 1) AS last_message, " +
					"(CASE s.subscriber_status WHEN 2 THEN CASE WHEN s.settlement_order_id IS NOT NULL THEN 1 ELSE 6 END WHEN 4 THEN 4 ELSE 0 END) AS result_status, " +
					"j.work_start_datetime AS work_start_datetime, " +
					"j.work_end_datetime AS work_end_datetime, " +
					"j.recruitment_end_datetime AS recruitment_end_datetime, " +
					"jc_temp.type AS cancelType " +
					"FROM job j " +
					"INNER JOIN subscriber s ON s.job_id = j.id " +
					"INNER JOIN model m ON m.user_id = s.model_id AND m.agency_code = :agencyCode " +
					"INNER JOIN user u ON u.id = m.user_id " +
					"left join (SELECT jc.id, jc.job_id, jc.model_id, jc.status, jc.order_type, jc.type " +
					"           FROM job_cancel jc " +
					"                join (select MAX(jc2.id) as id, jc2.status as status " +
					"                      from job_cancel jc2 " +
					"                      group by jc2.job_id, jc2.model_id, jc2.order_type " +
					"                      having jc2.order_type = 0) as tmp on jc.id = tmp.id where jc.status = 1) as jc_temp " +
					"          on jc_temp.job_id = j.id and jc_temp.model_id = m.user_id " +
					"WHERE s.subscriber_status != 0 " +
					") " +
					"UNION " +
					"( " +
					"SELECT DISTINCT " +
					"j.id AS id, " +
					"j.job_name AS job_name, " +
					"j.job_type AS job_type, " +
					"null AS subscriber_Id, " +
					"o.id AS offer_Id, " +
					"m.user_id AS user_id, " +
					"u.name AS castName, " +
					"m.bms_image_hash1, " +
					"j.client_name, " +
					"(SELECT MAX(ms.sender_datetime) FROM message ms WHERE ms.offer_id = o.id AND ms.display_flag = 0) AS sender_datetime, " +
					"(SELECT count(*) FROM message ms WHERE ms.offer_id = o.id AND ms.read_flg = 0 AND ms.receiver_type = 2 AND ms.display_flag = 0) AS unread_count, " +
					"(SELECT count(*) FROM message ms WHERE ms.offer_id = o.id AND ms.display_flag = 0) AS message_count, " +
					"(SELECT ms.message FROM message ms WHERE ms.offer_id = o.id AND ms.display_flag = 0 ORDER BY ms.sender_datetime DESC LIMIT 1) AS last_message, " +
					"o.status AS result_status, " +
					"j.work_start_datetime AS work_start_datetime, " +
					"j.work_end_datetime AS work_end_datetime, " +
					"j.recruitment_end_datetime AS recruitment_end_datetime, " +
					"jc_temp.type AS cancelType " +
					"FROM job j " +
					"INNER JOIN offer o ON (o.job_id = j.id AND o.status != 1)" +
					"INNER JOIN model m ON m.user_id = o.receiver_id AND m.agency_code = :agencyCode " +
					"INNER JOIN user u ON u.id = m.user_id " +
					"left join (SELECT jc.id, jc.job_id, jc.model_id, jc.status, jc.order_type, jc.type " +
					"           FROM job_cancel jc " +
					"                    join (select MAX(jc2.id) as id, jc2.status as status " +
					"                          from job_cancel jc2 " +
					"                          group by jc2.job_id, jc2.model_id, jc2.order_type " +
					"                          having jc2.order_type = 0) as tmp on jc.id = tmp.id where jc.status = 1) as jc_temp " +
					"          on jc_temp.job_id = o.job_id and jc_temp.model_id = m.user_id " +
					") " +
					") " +
					"AS ui "
					;	


	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Override
	public Page<EnterpriseMessageListDto> findCastMessages(String agencyCode, String word, int refine, int sort,
	Pageable pageable) {

		Integer count = jdbcTemplate.queryForObject(
			createSearchSql(-1, -1, sort, true, word, refine),
			getSearchParameter(agencyCode, -1, -1, word),
			Integer.class);

		List<EnterpriseMessageListDto> list = jdbcTemplate.query(
			createSearchSql((int) pageable.getOffset(), pageable.getPageSize(), sort, false, word, refine),
			getSearchParameter(agencyCode, (int) pageable.getOffset(), pageable.getPageSize(), word),
			(rs, rowNum) -> {
				return new EnterpriseMessageListDto(
						rs.getLong("ui.id"),
						rs.getString("ui.job_name"),
						rs.getByte("ui.job_type"),
						rs.getLong("ui.subscriber_Id"),
						rs.getLong("ui.offer_Id"),
						rs.getLong("ui.user_id"),
						rs.getString("ui.castName"),
						rs.getString("ui.bms_image_hash1"),
						rs.getString("ui.client_name"),
						rs.getTimestamp("ui.sender_datetime"),
						rs.getInt("ui.unread_count"),
						Crypto.decrypt(rs.getString("ui.last_message")),
						rs.getByte("ui.result_status"),
						Objects.isNull(rs.getBigDecimal("ui.cancelType"))
								? null
								: rs.getBigDecimal("ui.cancelType").intValue()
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
			boolean isCount,
			String word,
			int refine
	) {
		String sql = SQL_SELECT_BASE;

		if (isCount){
			sql = SQL_SELECT_COUNT_BASE_START;
		}

		sql += SQL_FROM_BASE;

		sql += "WHERE ui.message_count > 0 ";

		if(word != "") {
			sql += "AND ui.job_name LIKE :word OR ui.castName LIKE :word ";
		}

		switch (refine) {
			case 1:
				sql += "AND ui.unread_count > 0 "; // 未読
				break;
			case 2:
				sql += "AND ui.result_status = 1 "; // 確定
				break;
			case 3:
				sql += "AND ui.result_status = 0 "; // 検討中
				break;
		}

		if (!isCount) {

			switch (sort) {
				case 1:
					sql += "ORDER BY ui.work_start_datetime ASC ";
					break;
				case 2:
					sql += "ORDER BY ui.work_end_datetime ASC ";
					break;
				case 3:
					sql += "ORDER BY ui.recruitment_end_datetime ASC ";
					break;
				default:
					sql += "ORDER BY ui.sender_datetime DESC ";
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
	 * @return
	 */
	private ImmutableMap<String, Object> getSearchParameter(String agencyCode, int startLimit, int endLimit, String word) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}
		if(word != "") {
			builder.put("word", "%" + word + "%");
		}
		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}

	@Override
	public Page<EnterpriseMessageListDto> findOfferMessageFilterWithSearchType(Long clientId,Byte status,String query
			,String sortColumn,String sortOrder,Pageable pageable, String agencyCode ,final byte accountType, Byte searchType) {
	    Objects.requireNonNull(pageable);
	    status= status!=null ? status==0 ? null : status : status;
	    // クライアントの場合は、クライアント未読フラグを後から編集
	    List<EnterpriseMessageListDto> dtoList = jdbcTemplate.query(
			createOfferMessageSqlWithSearchType(clientId,status,query,sortColumn,sortOrder,false, agencyCode, accountType, searchType),
			getSearchParameter(clientId,status,query,agencyCode,(int) pageable.getOffset(), pageable.getPageSize()),
			(rs,rowNum) -> {
				if(rs.getLong("job_type")==0) { // 募集オファー
					EnterpriseMessageListDto emDto = new EnterpriseMessageListDto(
						rs.getLong("job_id"),
						rs.getString("job_name"),
						rs.getByte("job_type"),
						rs.getLong("subscriber_id"),
						0,
						rs.getLong("user_id"),
						rs.getString("castName"),
						rs.getString("bmsImageHash1"),
						rs.getString("clientName"),
						rs.getTimestamp("sender_datetime"),
						rs.getInt("unread_count"),
						Crypto.decrypt(rs.getString("last_message")),
						rs.getByte("result_status"),
						null
					);
					
					emDto.setSubscriberStatusText(rs.getString("subscriber_status_text"));
					emDto.setSubscriberVersion(rs.getLong("version"));
					emDto.setAppearanceFee(rs.getLong("appearance_fee"));
					return emDto;
				} else {    // 指名オファー
					EnterpriseMessageListDto emDto = new EnterpriseMessageListDto(
						rs.getLong("job_id"),
						rs.getString("job_name"),
						rs.getByte("job_type"),
						0,
						rs.getLong("offer_id"),
						rs.getLong("user_id"),
						rs.getString("castName"),
						rs.getString("bmsImageHash1"),
						rs.getString("clientName"),
						rs.getTimestamp("sender_datetime"),
						rs.getInt("unread_count"),
						Crypto.decrypt(rs.getString("last_message")),
						rs.getByte("result_status"),
						null
					);
					
					emDto.setAppearanceFee(rs.getLong("appearance_fee"));
					return emDto;
				}
			}
		);

	    int count = jdbcTemplate.queryForObject(
			createOfferMessageSqlWithSearchType(clientId,status,query,sortColumn,sortOrder,true, agencyCode, accountType, null)
	    		  		,getSearchParameter(clientId,status,query,agencyCode,-1,-1)
	    		  		,Integer.class);
		return new PageImpl<EnterpriseMessageListDto>(dtoList, pageable, count);
	}

	//EP メッセージ管理＞オファーメッセージ
	private String createOfferMessageSqlWithSearchType(Long clientId,Byte status,String query
			,String sortColumn,String sortOrder,boolean isCount, String agencyCode,byte accountType, Byte searchType) {
	    String jobSql;
	    String offerSql;
	    jobSql = AddWhereForOrganizer(" SELECT "
                    + " 0 as job_type, "
                    + " s.id as order_id, "
                    + " '0' as read_flg, "
                    + " (SELECT MAX(sender_datetime) FROM message m WHERE s.id=m.subscriber_id) as sender_datetime, "
                    + " (CASE s.subscriber_status "
                    + "  WHEN 3 THEN "
                    + "   7 "
                    + "  WHEN 2 THEN "
                    + "   CASE "
                    + "    WHEN s.settlement_order_id IS NULL THEN "
                    + "     8 "
                    + "    ELSE "
                    + "     10 "
                    + "   END "
                    + "  END "
                    + " ) as result_status, "
					+ " j.job_name as job_name, "
					+ "(SELECT count(*) FROM message m WHERE m.subscriber_id = s.id AND m.read_flg = 0 AND (m.receiver_type = 1 OR (m.sender_type = 2 AND m.receiver_type IN (3, 8)))) AS unread_count, "
					+ "u.id as user_id, "
					+ "s.version, "
					+ "s.subscriber_status_text, "
					+ "j.appearance_fee, "
					+ "(SELECT message FROM message m WHERE s.id=m.subscriber_id ORDER BY sender_datetime DESC LIMIT 1) as last_message, "
					+ "j.id as job_id, "
					+ "s.id as subscriber_id, "
					+ "0 as offer_id, "
					+ "u.name as castName, "
					+ "m.bms_image_hash1 as bmsImageHash1, "
					+ "j.client_name as clientName "
                    + " FROM subscriber s "
                    + " INNER JOIN job j ON s.job_id=j.id "
                    + " INNER JOIN model m ON s.model_id=m.user_id "
                    + " INNER JOIN user u ON m.user_id=u.id "
                    + " WHERE j.client_id=:clientId "
						,status,query,0);
						
        offerSql= AddWhereForOrganizer(" SELECT "
                    + " 1 as job_type, "
                    + " o.id as order_id,"
                    + " '0' as read_flg, "
                    + " (SELECT MAX(sender_datetime) FROM message m WHERE o.id=m.offer_id) as sender_datetime, "
                    + " o.status as result_status, "
					+ " j.job_name as job_name, "
					+ "(SELECT count(*) FROM message m WHERE m.offer_id = o.id AND m.read_flg = 0 AND (m.receiver_type = 1 OR (m.sender_type = 2 AND m.receiver_type IN (3, 8)))) AS unread_count, "
					+ "u.id AS user_id, "
					+ "0 as version, "
					+ "null as subscriber_status_text, "
					+ "j.appearance_fee, "
					+ "(SELECT message FROM message m WHERE o.id=m.offer_id ORDER BY sender_datetime DESC LIMIT 1) as last_message, "
					+ "j.id as job_id, "
					+ "0 as subscriber_id, "
					+ "o.id as offer_id, "
					+ "u.name as castName, "
					+ "m.bms_image_hash1 as bmsImageHash1, "
					+ "j.client_name as clientName "
                    + " FROM offer o "
                    + " INNER JOIN job j ON o.job_id=j.id "
                    + " INNER JOIN user u ON o.receiver_id=u.id "
					+ " INNER JOIN model m ON u.id=m.user_id "
                    + " WHERE j.client_id=:clientId "
						,status,query,1);
						
    	String sql="SELECT ";
    	if(!isCount) {
    		sql += " * ";
	    } else {
	    	sql += " COUNT(order_id) ";
	    }
    	sql += " FROM (" + jobSql + " UNION" + offerSql + " ) cm ";
    	if (!isCount){
		    //ソート条件作成
		    String column = (sortColumn!=null) ? sortColumn : "sender_datetime";
		    String order = (sortOrder !=null) ? sortOrder : "desc";
	    	switch(column) {
     	    	case "jobName":	//案件名
     	    		column= " job_name ";
     	    		break;
		    	case "updateTime":	//新着順
		    		column= " sender_datetime ";
		    		break;
		    	case "status":	//ステータス
		    		column=" result_status ";
		    		break;
		    	case "readFlag":	//未読フラグ
		    		column= " read_flg ";
		    		break;
	    	}
	    	sql += " ORDER BY " + column + " " + order;
	    	if(sortColumn != null && !column.contains("sender_datetime")) {
	    		sql += " , sender_datetime desc ";
	    	}
    		sql += " LIMIT :startLimit, :endLimit ";
    	}
    	System.out.println(sql);
	    return sql;
	}

	private String AddWhereForOrganizer(String sql,Byte status,String query, int job_type) {
		sql += " AND ";
		  if(status!=null) {
			  if(job_type==0) {   //subscriberの時
				  switch(status) {
					  case 1:     //検討中
						  sql += " s.subscriber_status=:sub_status ";
						  break;
					  case 2:     //決済待ち
						  sql += " s.subscriber_status=:sub_status AND s.settlement_status = 0 ";
						  break;
					  case 3:     //決済完了
						  sql += " s.subscriber_status=:sub_status AND s.settlement_status IN('1', '2') ";
						  break;
				  }
			  } else {            //offerの時
				  sql += " o.status=:off_status";
			  }
		  } else {
			  if(job_type==0) {   //subscriberの時
				  sql += " s.subscriber_status IN (2,3) ";
			  } else {            //offerの時
				  sql += " o.status IN (7,8,9,10)";
			  }
		  }
		  if(query!=null) {
			  sql += " AND "
				  + " (j.job_name LIKE :query OR u.name LIKE :query)";
		  }
		  return sql;
	}

	/**
	* 条件検索パラメータ取得
	* @return
	*/
	private ImmutableMap<String, Object> getSearchParameter(
		Long clientId,
		Byte status,
		String query,
		String agencyCode,
		int startLimit,
		int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if(clientId != null){
		    builder.put("clientId", clientId);
	    }
		if (status != null) {
			switch(status) {
				case 1:			//検討中
					builder.put("sub_status",Constants.Subscriber.SubscriberStatus.SUBSTITUTE );
					builder.put("off_status",7 );
					break;
				case 2:			//決済待ち
					builder.put("sub_status",Constants.Subscriber.SubscriberStatus.PASS );
					builder.put("off_status",8 );
					break;
				case 3:			//決済完了
					builder.put("sub_status",Constants.Subscriber.SubscriberStatus.PASS );
					builder.put("off_status",10 );
					break;
			}
		}
		if (query != null) {
			builder.put("query", "%" + query + "%");
		}
        if (agencyCode != null) {
            builder.put("agencyCode",agencyCode );
        }
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}
}