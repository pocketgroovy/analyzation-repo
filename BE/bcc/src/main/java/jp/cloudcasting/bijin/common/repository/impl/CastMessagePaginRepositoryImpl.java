package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.CastMessagePagingRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.JobMessageDto;
import jp.cloudcasting.bijin.portal.dto.MessageListDto;
import jp.cloudcasting.bijin.portal.dto.ListLittleMessageDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class CastMessagePaginRepositoryImpl implements CastMessagePagingRepository  {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	SubscriberRepository subscriberRepository;

	@Autowired
	JobRepository jobRepository;

	@Override
	public Page<MessageListDto> findCastMessageFilter(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, final byte accountType,
													  Integer clientTypeId, Integer typeCheckId) {

		return this.findCastMessageFilterWithSearchType(clientId, status, jobName, castName, jobId, profileCode,
				sortColumn, sortOrder, pageable, agencyCode, accountType, null, clientTypeId, typeCheckId);

	}

	private StringBuilder queryBySubscriberId = new StringBuilder("SELECT s.id,\n" +
			"       s.profile_code,\n" +
			"       s.subscriber_status,\n" +
			"       s.subscriber_status_text,\n" +
			"       s.nickname,\n" +
			"       s.image_path,\n" +
			"       j.id AS jobId,\n" +
			"       j.job_token,\n" +
			"       j.job_name,\n" +
			"       j.job_type,\n" +
			"       j.client_id,\n" +
			"       j.appearance_fee,\n" +
			"       s.settlement_order_id,\n" +
			"       ms.message,\n" +
			"       ms.sender_datetime, \n" +
			"       s.model_id as modelId \n" +
			"FROM subscriber s\n" +
			"INNER JOIN job j ON s.job_id = j.id\n" +
			"LEFT JOIN\n" +
			"  (SELECT message,\n" +
			"          sender_datetime,\n" +
			"          subscriber_id\n" +
			"   FROM message m\n" +
			"   WHERE m.subscriber_id = " );
	private StringBuilder queryBySubscriberIdAndOrderBy = new StringBuilder(" ORDER BY m.id DESC\n" +
			"   LIMIT 1) AS ms ON ms.subscriber_id = s.id\n" +
			"WHERE s.id = ");

	private StringBuilder queryByOfferId = new StringBuilder("SELECT o.id,\n" +
			"       md.profile_code,\n" +
			"       o.status,\n" +
			"       o.status_text,\n" +
			"       u.name,\n" +
			"       md.bms_image_hash1,\n" +
			"       j.id AS jobId,\n" +
			"       j.job_token,\n" +
			"       j.job_name,\n" +
			"       j.job_type,\n" +
			"       j.client_id,\n" +
			"       j.appearance_fee,\n" +
			"       ms.message,\n" +
			"       ms.sender_datetime, \n" +
			"       md.user_id as modelId \n" +
			"FROM offer o\n" +
			"INNER JOIN job j ON o.job_id = j.id\n" +
			"INNER JOIN user u ON u.id = o.receiver_id\n" +
			"INNER JOIN model md ON md.user_id = u.id\n" +
			"LEFT JOIN\n" +
			"  (SELECT message,\n" +
			"          sender_datetime,\n" +
			"          offer_id\n" +
			"   FROM message m\n" +
			"   WHERE m.offer_id = " );
	private StringBuilder queryByOfferIdAndOrderBy = new StringBuilder(" ORDER BY m.id DESC\n" +
			"   LIMIT 1) AS ms ON ms.offer_id = o.id\n" +
			" WHERE o.id = ");
	

	@Override
	public Page<MessageListDto> findCastMessageFilterWithSearchType(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, final byte accountType, Byte searchType, Integer clientTypeId, Integer typeCheckId) {
		Objects.requireNonNull(pageable);

		status = status != null ? status == 0 ? null : status : status;
		// クライアントの場合は、クライアント未読フラグを後から編集
		List<MessageListDto> dtoList;
		if (accountType == AccountType.CLIENT_ACCOUNT_ID) {
			dtoList = jdbcTemplate.query(
					createCastMessageSqlWithSearchType(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, searchType, null),
					getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, null, (int) pageable.getOffset(), pageable.getPageSize()),
					(rs, rowNum) -> {
						if (rs.getLong("job_type") == 1) { // 募集オファー
							MessageListDto dto = new MessageListDto(subscriberRepository.findById(rs.getLong("order_id")).orElse(null));
							dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						} else {    // 指名オファー
							MessageListDto dto = new MessageListDto(offerRepository.findById(rs.getLong("order_id")).orElse(null));
							dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						}
					}
			);
			// プロダクションの場合は、モデル未読フラグを後から編集
		} else if (accountType == AccountType.ORGANIZER_ACCOUNT_ID) {
			dtoList = jdbcTemplate.query(
					createCastMessageSqlWithSearchType(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, searchType, null),
					getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, null, (int) pageable.getOffset(), pageable.getPageSize()),
					(rs, rowNum) -> {
						if (rs.getLong("job_type") == 1) { // 募集オファー
							MessageListDto dto = new MessageListDto(subscriberRepository.findById(rs.getLong("order_id")).orElse(null));
							dto.setModelHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						} else {    // 指名オファー
							MessageListDto dto = new MessageListDto(offerRepository.findById(rs.getLong("order_id")).orElse(null));
							dto.setModelHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						}
					}
			);
		} else {
			if (jobId != null && typeCheckId != null) {
				Job job = jobRepository.findById(jobId).orElse(null);
				if (job == null || job.getJobType() != typeCheckId) {
					return new PageImpl<MessageListDto>(new ArrayList<>(), pageable, 0);
				}
			}
			dtoList = jdbcTemplate.query(
					createCastMessageSql(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, clientTypeId),
					getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, clientTypeId, (int) pageable.getOffset(), pageable.getPageSize()),
					(rs, rowNum) -> {
						if (rs.getLong("job_type") == 1) { //応募案件
							return new MessageListDto(subscriberRepository.findById(rs.getLong("order_id")).orElse(null));
						} else {    //オファー案件
							return new MessageListDto(offerRepository.findById(rs.getLong("order_id")).orElse(null));
						}
					}
			);
		}
		int count = jdbcTemplate.queryForObject(
				createCastMessageSql(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, true, agencyCode, accountType, clientTypeId)
				, getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, clientTypeId, -1, -1)
				, Integer.class);
		return new PageImpl<MessageListDto>(dtoList, pageable, count);
	}

    @Override
    public Page<ListLittleMessageDto> findCientMessageFilterWithSearchType(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, byte accountType, Byte searchType, Integer clientTypeId) {
        Objects.requireNonNull(pageable);
        status = (status != null && status == 0) ? null : status;
        // クライアントの場合は、クライアント未読フラグを後から編集
        List<ListLittleMessageDto> dtoList = null;
        if (accountType == AccountType.CLIENT_ACCOUNT_ID) {
            dtoList = jdbcTemplate.query(
                    createCastMessageSqlWithSearchType(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, searchType, null),
                    getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, null, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
                        if (rs.getLong("job_type") == 1) { // 募集オファー
							ListLittleMessageDto dto = getListLittleMessageDtoBySubcriberId(rs.getLong("order_id"));
                           	dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
                            return dto;
                        }
                        else {    // 指名オファー
							ListLittleMessageDto dto = getListLittleMessageDtoByOfferId(rs.getLong("order_id"));
							dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
                            return dto;
                        }
                    }
            );
            // プロダクションの場合は、モデル未読フラグを後から編集
        }
        else if (accountType == AccountType.ORGANIZER_ACCOUNT_ID) {
            dtoList = jdbcTemplate.query(
                    createCastMessageSqlWithSearchType(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, searchType, null),
                    getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, null, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
						if (rs.getLong("job_type") == 1) { // 募集オファー
							ListLittleMessageDto dto = getListLittleMessageDtoBySubcriberId(rs.getLong("order_id"));
							dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						}
						else {    // 指名オファー
							ListLittleMessageDto dto = getListLittleMessageDtoByOfferId(rs.getLong("order_id"));
							dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 0 ? true : false);
							return dto;
						}
                    }
            );
        } else {
            dtoList = jdbcTemplate.query(
                    createCastMessageSql(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, false, agencyCode, accountType, clientTypeId),
                    getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, clientTypeId, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
						if (rs.getLong("job_type") == 1) {
							return getListLittleMessageDtoBySubcriberId(rs.getLong("order_id"));
						}
						else {
							return getListLittleMessageDtoByOfferId(rs.getLong("order_id"));
						}
                    }
            );
        }
        int count = jdbcTemplate.queryForObject(
                createCastMessageSql(clientId, status, jobName, castName, jobId, profileCode, sortColumn, sortOrder, true, agencyCode, accountType, clientTypeId)
                , getSearchParameter(clientId, status, jobName, castName, jobId, profileCode, agencyCode, clientTypeId, -1, -1)
                , Integer.class);
        return new PageImpl<ListLittleMessageDto>(dtoList, pageable, count);
    }

	private ListLittleMessageDto getListLittleMessageDtoBySubcriberId(long order_id) {
		List<ListLittleMessageDto> dtoList = null;
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		dtoList = jdbcTemplate.query(
				getQuery(order_id, null).toString(),
				builder.build(),
				(rs, rowNum) ->
						new ListLittleMessageDto(
								rs.getLong("s.id"),
								null,
								rs.getString("s.profile_code"),
								rs.getByte("s.subscriber_status"),
								rs.getString("s.subscriber_status_text"),
								new CryptoConverter().convertToEntityAttribute(rs.getString("s.nickname")),
								rs.getString("s.image_path"),
								false,
								rs.getTimestamp("ms.sender_datetime"),
								rs.getString("s.settlement_order_id") != null ? (byte) 1 : (byte) 0,
								new CryptoConverter().convertToEntityAttribute(rs.getString("ms.message")),
								new JobMessageDto(rs.getLong("jobId"), BigIntObfuscator.obfuscateForJobId(rs.getLong("jobId"), rs.getByte("j.job_type")), rs.getString("j.job_token")
										, rs.getString("j.job_name"), rs.getByte("j.job_type"), rs.getLong("j.client_id"), rs.getInt("j.appearance_fee")),
								rs.getLong("j.client_id"),
								rs.getLong("modelId"),
								null
						)
		);
		return (dtoList == null || dtoList.isEmpty()) ? new ListLittleMessageDto() : dtoList.get(0);
	}

	private ListLittleMessageDto getListLittleMessageDtoByOfferId(long order_id) {
		List<ListLittleMessageDto> dtoList = null;
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		dtoList = jdbcTemplate.query(
				getQuery(null, order_id).toString(),
				builder.build(),
				(rs, rowNum) ->
						new ListLittleMessageDto(
								null,
								rs.getLong("o.id"),
								rs.getString("md.profile_code"),
								rs.getByte("o.status"),
								rs.getString("o.status_text"),
								rs.getString("u.name"),
								rs.getString("md.bms_image_hash1"),
								false,
								rs.getTimestamp("ms.sender_datetime"),
								rs.getByte("o.status") == 10 ? (byte) 1 : (byte) 0,
								new CryptoConverter().convertToEntityAttribute(rs.getString("ms.message")),
								new JobMessageDto(rs.getLong("jobId"), BigIntObfuscator.obfuscateForJobId(rs.getLong("jobId"), rs.getByte("j.job_type")), rs.getString("j.job_token")
										, rs.getString("j.job_name"), rs.getByte("j.job_type"), rs.getLong("j.client_id"), rs.getInt("j.appearance_fee")),
								rs.getLong("j.client_id"),
								rs.getLong("modelId"),
								null
						)
		);
		return (dtoList == null || dtoList.isEmpty()) ? new ListLittleMessageDto() : dtoList.get(0);
	}

	private StringBuilder getQuery(Long subscriberId, Long offerId) {
		StringBuilder stringBuilder = new StringBuilder();
		if (subscriberId != null) {
			stringBuilder.append(queryBySubscriberId);
			stringBuilder.append(subscriberId);
			stringBuilder.append(queryBySubscriberIdAndOrderBy);
			stringBuilder.append(subscriberId);
		} else {
			stringBuilder.append(queryByOfferId);
			stringBuilder.append(offerId);
			stringBuilder.append(queryByOfferIdAndOrderBy);
			stringBuilder.append(offerId);
		}

		return stringBuilder;
	}

	private String createCastMessageSql(Long clientId, Byte status, String jobName, String castName, Long offerId, String profileCode
			, String sortColumn, String sortOrder, boolean isCount, String agencyCode, byte accountType, Integer clientTypeId) {
		return createCastMessageSqlWithSearchType(clientId, status, jobName, castName, offerId, profileCode, sortColumn, sortOrder, isCount, agencyCode, accountType, null, clientTypeId);
	}

	private String createCastMessageSqlWithSearchType(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, boolean isCount, String agencyCode, byte accountType, Byte searchType, Integer clientTypeId) {
		String jobSql;
		String offerSql;
		if (accountType == (byte) 1) {
			jobSql = AddWhereWithSearchType(" SELECT "
							+ " 1 as job_type,"
							+ " s.id as order_id,"
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE s.id=m.subscriber_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))),'1') as read_flg, "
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
							+ " j.job_name as job_name "
							+ " FROM subscriber s "
							+ " INNER JOIN job j ON s.job_id=j.id "
							+ " INNER JOIN model m ON s.model_id=m.user_id "
							+ " INNER JOIN user u ON m.user_id=u.id "
							//+ " INNER JOIN (select ms.subscriber_id, max(ms.sender_datetime) as latest_sender_datetime, ms.sender_type as latest_sender_type from message ms group by ms.subscriber_id) as mes on s.id = mes.subscriber_id "
							+ " WHERE j.client_id=:clientId "
					, status, jobName, castName, 0, searchType);
			offerSql = AddWhereWithSearchType(" SELECT "
							+ " 2 as job_type, "
							+ " o.id as order_id, "
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE o.id=m.offer_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))),'1') as read_flg, "
							+ " (SELECT MAX(sender_datetime) FROM message m WHERE o.id=m.offer_id) as sender_datetime, "
							+ " o.status as result_status, "
							+ " j.job_name as job_name "
							+ " FROM offer o "
							+ " INNER JOIN job j ON o.job_id=j.id "
							+ " INNER JOIN user u ON o.receiver_id=u.id "
							+ " INNER JOIN model m ON m.user_id = o.receiver_id "
							//+ " INNER JOIN (select ms.offer_id, max(ms.sender_datetime) as latest_sender_datetime, ms.sender_type as latest_sender_type from message ms group by ms.subscriber_id) as mes on o.id = mes.offer_id "
							+ " WHERE j.client_id=:clientId "
					, status, jobName, castName, 1, searchType);
		} else if (accountType == (byte) 3) {
			jobSql = AddWhereForOrganizer(" SELECT "
							+ " 1 as job_type, "
							+ " s.id as order_id, "
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE s.id=m.subscriber_id AND (m.sender_type=1 OR (m.sender_type=0 AND m.receiver_type IN (2,4,5,6,7)))),'1') as read_flg, "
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
							+ " j.job_name as job_name "
							+ " FROM subscriber s "
							+ " INNER JOIN job j ON s.job_id=j.id "
							+ " INNER JOIN model m ON s.model_id=m.user_id "
							+ " INNER JOIN user u ON m.user_id=u.id "
							+ " WHERE m.agency_code=:agencyCode "
					, status, jobName, castName, 0);
			offerSql = AddWhereForOrganizer(" SELECT "
							+ " 2 as job_type, "
							+ " o.id as order_id,"
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE o.id=m.offer_id AND (m.sender_type=1 OR (m.sender_type=0 AND m.receiver_type IN (2,4,5,6,7)))),'1') as read_flg, "
							+ " (SELECT MAX(sender_datetime) FROM message m WHERE o.id=m.offer_id) as sender_datetime, "
							+ " o.status as result_status, "
							+ " j.job_name as job_name "
							+ " FROM offer o "
							+ " INNER JOIN job j ON o.job_id=j.id "
							+ " INNER JOIN user u ON o.receiver_id=u.id "
							+ " INNER JOIN model m ON u.id=m.user_id "
							+ " WHERE m.agency_code=:agencyCode "
					, status, jobName, castName, 1);
		} else {
			jobSql = AddWhereForAdmin(" SELECT "
							+ " 1 as job_type,"
							+ " s.id as order_id,"
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE s.id=m.subscriber_id AND m.sender_type=1),'1') as read_flg, "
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
							+ " j.job_name as job_name "
							+ " FROM subscriber s "
							+ " INNER JOIN job j ON s.job_id=j.id "
							+ " INNER JOIN model m ON s.model_id= m.user_id "
							+ " INNER JOIN user u1 ON m.user_id= u1.id "
							+ " INNER JOIN user u2 on j.client_id = u2.id "
							+ " WHERE "
					, status, jobName, castName, jobId, profileCode, 0, clientTypeId);
			offerSql = AddWhereForAdmin(" SELECT "
							+ " 2 as job_type, "
							+ " o.id as order_id,"
							+ " COALESCE((SELECT MIN(read_flg) FROM message m WHERE o.id=m.offer_id AND m.sender_type=1),'1') as read_flg, "
							+ " (SELECT MAX(sender_datetime) FROM message m WHERE o.id=m.offer_id) as sender_datetime, "
							+ " o.status as result_status, "
							+ " j.job_name as job_name"
							+ " FROM offer o "
							+ " INNER JOIN job j ON o.job_id=j.id "
							+ " INNER JOIN user u1 ON o.receiver_id = u1.id "
							+ " INNER JOIN model m ON u1.id = m.user_id "
							+ " INNER JOIN user u2 on o.submitter_id = u2.id "
							+ " WHERE "
					, status, jobName, castName, jobId, profileCode, 1, clientTypeId);
		}
		String sql = "SELECT ";
		if (!isCount) {
			sql += " * ";
		} else {
			sql += " COUNT(order_id) ";
		}
		sql += " FROM (" + jobSql + " UNION" + offerSql + " ) cm ";
		if (!isCount) {
			//ソート条件作成
			String column = (sortColumn != null) ? sortColumn : "sender_datetime";
			String order = (sortOrder != null) ? sortOrder : "desc";
			switch (column) {
				case "jobName":    //案件名
					column = " job_name ";
					break;
				case "updateTime":    //新着順
					column = " sender_datetime ";
					break;
				case "status":    //ステータス
					column = " result_status ";
					break;
				case "readFlag":    //未読フラグ
					column = " read_flg ";
					break;
			}
			sql += " ORDER BY " + column + " " + order;
			if (sortColumn != null && !column.contains("sender_datetime")) {
				sql += " , sender_datetime desc ";
			}
			sql += " LIMIT :startLimit, :endLimit ";
		}
		System.out.println(sql);
		return sql;
	}

	private String AddWhere(String sql,Byte status,String jobName,String castName,int job_type) {
		return AddWhereWithSearchType(sql, status, jobName, castName, job_type, null);
	}

	private String AddWhereWithSearchType(String sql, Byte status, String jobName, String castName, int job_type, Byte searchType) {
		sql += " AND ";
		if(status!=null) {
			if(job_type==0) {	//subscriberの時
				switch(status) {
					case 1:		//検討中
						sql += " s.subscriber_status=:sub_status ";
						break;
					case 2:		//決済待ち
						sql += " s.subscriber_status=:sub_status AND s.settlement_status = 0 ";
						break;
					case 3:		//決済完了
						sql += " s.subscriber_status=:sub_status AND s.settlement_status IN('1', '2') ";
						break;
				}
			} else {			//offerの時
				sql	+= " o.status=:off_status";
			}
		} else {
			if(job_type==0) {	//subscriberの時
				sql += " s.subscriber_status IN (2,3) ";
			} else {			//offerの時
				sql	+= " o.status IN (7,8,9,10)";
			}
		}
		//案件名（プルダウンメニューで選択、完全一致）
		if(jobName!=null) {
			sql += " AND "
				+ " j.job_name LIKE :jobName ";
		}
		//キャスト名（テキスト入力、部分一致）
		if(!StringUtils.isEmpty(castName)) {
			if(job_type==0) {
				sql += " AND (u.name LIKE :castName OR s.profile_code LIKE :castName ) ";
			} else {
				sql += " AND (u.name LIKE :castName OR m.profile_code LIKE :castName ) ";
			}
		}
		
		if (searchType != null) {
			if (searchType == 2) {
			    if (job_type==0) {
					sql += " AND (select m.read_flg FROM message m where m.subscriber_id = s.id AND m.display_flag = 0 AND m.sender_type <> 1 order by m.id desc limit 1) = 0 ";
			    } else {
					sql += " AND (select m.read_flg FROM message m where m.offer_id = o.id AND m.display_flag = 0 AND m.sender_type <> 1 order by m.id desc limit 1) = 0 ";
				}				
						//+ " mes.latest_sender_datetime in (2, 3, 4, 5, 6, 7) ";
			} else if (searchType == 3) {
			    if (job_type==0) {
                    sql += " AND (select m.sender_type FROM message m where m.subscriber_id = s.id order by m.id desc limit 1) = 1 ";
                } else {
                    sql += " AND (select m.sender_type FROM message m where m.offer_id = o.id order by m.id desc limit 1) = 1 ";
                }
						//+ " mes.latest_sender_datetime = 1 ";
			}
		}

		return sql;
	}

	private String AddWhereForAdmin(String sql, Byte status, String jobName, String castName, Long jobId, String profileCode, int job_type, Integer clientTypeId) {
		if (status != null) {
			if (job_type == 0) {   //subscriberの時
				switch (status) {
					case 1:     //検討中
						sql += " s.subscriber_status=:sub_status ";
						break;
					case 2:     //決済待ち
						sql += " s.subscriber_status=:sub_status AND s.settlement_order_id IS NULL ";
						break;
					case 3:     //決済完了
						sql += " s.subscriber_status=:sub_status AND s.settlement_order_id IS NOT NULL ";
						break;
				}
			} else {            //offerの時
				sql += " o.status=:off_status";
			}
		} else {
			if (job_type == 0) {   //subscriberの時
				sql += " s.subscriber_status IN (2,3) ";
			} else {            //offerの時
				sql += " o.status IN (7,8,9,10)";
			}
		}
		if (jobName != null) {
			sql += " AND "
					+ " j.job_name LIKE :jobName ";
		}
		if (castName != null) {
			sql += " AND "
					+ " u1.name LIKE :castName ";
		}
		if (jobId != null) {
			sql += " AND "
					+ " j.id = :jobId ";

		}
		if (profileCode != null && !profileCode.isEmpty()) {
			sql += " AND "
					+ " m.profile_code = :profileCode ";
		}

		if (clientTypeId != null) {
			sql += " AND "
					+ " u2.type_id = :clientTypeId ";
		}

		return sql;
	}
       private String AddWhereForOrganizer(String sql,Byte status,String jobName,String castName,int job_type) {
         sql += " AND ";
           if(status!=null) {
               if(job_type==0) {   //subscriberの時
                   switch(status) {
                       case 1:     //検討中
                           sql += " s.subscriber_status=:sub_status ";
                           break;
                       case 2:     //決済待ち
                           sql += " s.subscriber_status=:sub_status AND s.settlement_order_id IS NULL ";
                           break;
                       case 3:     //決済完了
                           sql += " s.subscriber_status=:sub_status AND s.settlement_order_id IS NOT NULL ";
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
           if(jobName!=null) {
               sql += " AND "
                   + " j.job_name LIKE :jobName ";
           }
           if(castName!=null) {
               sql += " AND "
                   + " u.name LIKE :castName ";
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
			String jobName,
			String castName,
			Long jobId,
			String profileCode,
			String agencyCode,
			Integer clientTypeId,
			int startLimit,
			int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (clientId != null) {
			builder.put("clientId", clientId);
		}
		if (status != null) {
			switch (status) {
				case 1:            //検討中
					builder.put("sub_status", Constants.Subscriber.SubscriberStatus.SUBSTITUTE);
					builder.put("off_status", 7);
					break;
				case 2:            //決済待ち
					builder.put("sub_status", Constants.Subscriber.SubscriberStatus.PASS);
					builder.put("off_status", 8);
					break;
				case 3:            //決済完了
					builder.put("sub_status", Constants.Subscriber.SubscriberStatus.PASS);
					builder.put("off_status", 10);
					break;
			}
		}
		if (jobName != null) {
			builder.put("jobName", "%" + jobName + "%");
		}
		if (agencyCode != null) {
			builder.put("agencyCode", agencyCode);
		}
		if (castName != null) {
			builder.put("castName", "%" + castName + "%");
		}
		if (jobId != null) {
			builder.put("jobId", jobId);
		}
		if (profileCode != null) {
			builder.put("profileCode", profileCode );
		}
		if (clientTypeId !=null) {
			builder.put("clientTypeId", clientTypeId);
		}

		if (startLimit > -1 && endLimit > -1) {
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}
}
