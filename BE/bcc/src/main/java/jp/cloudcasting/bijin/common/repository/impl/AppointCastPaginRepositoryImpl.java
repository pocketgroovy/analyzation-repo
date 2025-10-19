package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.repository.AppointCastPagingRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class AppointCastPaginRepositoryImpl implements AppointCastPagingRepository  {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	SubscriberRepository subscriberRepository;

	@Override
	public int numAppointCast(final Long organizerId,final String agencyCode) {
		return jdbcTemplate.queryForObject(
	    		createCastMessageSql(organizerId,agencyCode,null,null,null,null,null,true)
	    		  		,getSearchParameter(organizerId,agencyCode,null,null,null,-1,-1)
	    		  		,Integer.class);
	}

	@Override
	public Page<SubscriberManageDto> findAppointCastFilter(final Long organizerId,final String agencyCode
			,final String jobName,final String clientName,final String castName
			,final String sortColumn,final String sortOrder,Pageable pageable) {
	    Objects.requireNonNull(pageable);
	    List<SubscriberManageDto> dtoList = jdbcTemplate.query(
	    		createCastMessageSql(organizerId,agencyCode,jobName,clientName,castName,sortColumn,sortOrder,false),
	    				getSearchParameter(organizerId,agencyCode,jobName,clientName,castName
	    						,(int) pageable.getOffset(), pageable.getPageSize()),
	    		(rs,rowNum) -> {
	    			if(rs.getLong("job_type")==1) { //応募案件
	    				Subscriber subscriber = subscriberRepository.findById(rs.getLong("order_id")).orElse(null);
	    				return new SubscriberManageDto(
	    						new SubscriberDto(subscriber)
	    						,new CastManagementDto(subscriber.getModel())
	    				);
	    			} else {	//オファー案件
	    				Offer offer = offerRepository.findById(rs.getLong("order_id")).orElse(null);
	    				return new SubscriberManageDto(
	    						//TODO: 超暫定対処
	    						new SubscriberDto(offer)
	    						,new CastManagementDto(offer.getTalent())
	    				);
	    			}
	    		}
     	);
	    int count = jdbcTemplate.queryForObject(
	    		createCastMessageSql(organizerId,agencyCode,jobName,clientName,castName,sortColumn,sortOrder,true)
	    		  		,getSearchParameter(organizerId,agencyCode,jobName,clientName,castName,-1,-1)
	    		  		,Integer.class);
		return new PageImpl<SubscriberManageDto>(dtoList, pageable, count);
	}

	@Override
	public Page<SubscriberLimitManageDto> findAppointCastLimitFilter(final Long organizerId,final String agencyCode
			,final String jobName,final String clientName,final String castName
			,final String sortColumn,final String sortOrder,Pageable pageable) {
		Objects.requireNonNull(pageable);
		List<SubscriberLimitManageDto> dtoList = jdbcTemplate.query(
				createCastMessageSql(organizerId,agencyCode,jobName,clientName,castName,sortColumn,sortOrder,false),
				getSearchParameter(organizerId,agencyCode,jobName,clientName,castName
						,(int) pageable.getOffset(), pageable.getPageSize()),
				(rs,rowNum) -> {
					if(rs.getLong("job_type")==1) { //応募案件
						Subscriber subscriber = subscriberRepository.findById(rs.getLong("order_id")).orElse(null);
						return new SubscriberLimitManageDto(
                                new SubscriberLimitDto(subscriber, null, null, null, null)
								,new CastAgentManagementDto(subscriber.getModel())
						);
					} else {	//オファー案件
						Offer offer = offerRepository.findById(rs.getLong("order_id")).orElse(null);
						return new SubscriberLimitManageDto(
								//TODO: 超暫定対処
                                new SubscriberLimitDto(offer, null, null, null, null)
								,new CastAgentManagementDto(offer.getTalent())
						);
					}
				}
		);
		int count = jdbcTemplate.queryForObject(
				createCastMessageSql(organizerId,agencyCode,jobName,clientName,castName,sortColumn,sortOrder,true)
				,getSearchParameter(organizerId,agencyCode,jobName,clientName,castName,-1,-1)
				,Integer.class);
		return new PageImpl<SubscriberLimitManageDto>(dtoList, pageable, count);
	}

	private String createCastMessageSql(final Long organizerId,final String agencyCode,final String jobName
			,final String clientName,final String castName,final String sortColumn
			,final String sortOrder,boolean isCount) {
    	String jobSql = AddWhere(" SELECT "
	    		+ " 1 as job_type,"
	    		+ " s.id as order_id,"
	    		+ " j.id as job_id, "
	    		+ " s.nickname as nickname, "
	    		+ " j.job_name as jobname, "
	    		+ " cu.name as clientname "
	    		+ " FROM subscriber s "
	    		+ " INNER JOIN job j ON s.job_id=j.id "
	    		+ " INNER JOIN user cu ON j.client_id=cu.id"
	    		+ " INNER JOIN model m ON s.model_id=m.user_id "
	    		+ " INNER JOIN user u ON m.user_id=u.id "
	    		+ " WHERE u.user_status=1 "
	    			,organizerId,agencyCode,jobName,clientName,castName,0);
    	String offerSql= AddWhere(" SELECT "
	    		+ " 2 as job_type,"
	    		+ " o.id as order_id,"
	    		+ " j.id as job_id, "
	    		+ " u.name as nickname, "
	    		+ " j.job_name as jobname, "
	    		+ " cu.name as clientname "
	    		+ " FROM offer o "
	    		+ " INNER JOIN job j ON o.job_id=j.id "
	    		+ " INNER JOIN user cu ON j.client_id=cu.id"
	    		+ " INNER JOIN model m ON o.receiver_id=m.user_id "
	    		+ " INNER JOIN user u ON o.receiver_id=u.id "
 	    		+ " WHERE u.user_status=1 "
 	    			,organizerId,agencyCode,jobName,clientName,castName,1);
    	String sql="SELECT ";
    	if(!isCount) {
    		sql += " * ";
	    } else {
	    	sql += " COUNT(order_id) ";
	    }
    	sql += " FROM (" + jobSql + " UNION" + offerSql + " ) cm ";
    	if (!isCount){
		    //ソート条件作成
		    String column = (sortColumn!=null) ? sortColumn : "job_id";
		    String order = (sortOrder !=null) ? sortOrder : "desc";
	    	switch(column) {
		    	case "nickname":	//ニックネーム
		    		column= " nickname ";
		    		break;
		    	case "jobname":		//案件名
		    		column=" jobname ";
		    		break;
		    	case "clientname":	//社名
		    		column= " clientname ";
		    		break;
	    	}
	    	sql += " ORDER BY " + column + " " + order;
    		sql += " LIMIT :startLimit, :endLimit ";
    	}
	    return sql;
	}

	private String AddWhere(String sql
			,final Long organizerId
			,final String agencyCode
			,final String jobName
			,final String clientName
			,final String castName
			,final int job_type) {
		sql += " AND ";
		if(agencyCode!=null) {
			sql+= " m.agency_code=:agencycd ";
		}
		if(organizerId!=null) {
			sql+= " m.organizer_id=:organizerId ";
		}
		sql += " AND ";
		if(job_type==0) {	//subscriberの時
			sql += " s.subscriber_status = 2 "
				+ "AND NOT (s.settlement_order_id IS NULL)";
		} else {			//offerの時
			sql	+= " o.status = 10";
		}
		if(jobName!=null) {
			sql += " AND "
				+ " j.job_name LIKE :jobName ";
		}
		if(clientName!=null) {
			sql += " AND "
				+ " cu.name LIKE :clientName ";
		}
		if(castName!=null) {
			sql += " AND ";
			if(job_type==0) {	//subscriberの時
				sql += " s.nickname LIKE :castName ";
			} else {			//offerの時
				sql += " u.name LIKE :castName ";
			}
		}
		return sql;
	}

	/**
	* 条件検索パラメータ取得
	* @return
	*/
	private ImmutableMap<String, Object> getSearchParameter(
		final Long organizerId,
		final String agencyCode,
		final String jobName,
		final String clientName,
		final String castName,
		final int startLimit,
		final int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (agencyCode !=null) {
			builder.put("agencycd", agencyCode);
		}
		if (organizerId !=null) {
			builder.put("organizerId", organizerId);
		}
		if (jobName != null) {
			builder.put("jobName", "%" + jobName + "%");
		}
		if (clientName != null) {
			builder.put("clientName", "%" + clientName + "%");
		}
		if (castName != null) {
			builder.put("castName", "%" + castName + "%");
		}
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}
}