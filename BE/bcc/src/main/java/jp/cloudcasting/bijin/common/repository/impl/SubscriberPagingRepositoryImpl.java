package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberPagingRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;
import jp.cloudcasting.bijin.portal.dto.SubscriberDto;
import jp.cloudcasting.bijin.portal.dto.SubscriberLimitDto;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.PageUtil;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.*;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;
import org.thymeleaf.util.ListUtils;

import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import java.util.*;
import java.util.function.BiFunction;


@Repository
public class SubscriberPagingRepositoryImpl extends AbstractPagingRepository<Subscriber> implements SubscriberPagingRepository{

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	SubscriberRepository subscriberRepository;

    @Autowired @Lazy
    DatabaseService databaseService;

    @Override
    public Page<Subscriber> getModelHistory(String profileCode, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return findAll((table, cb) -> cb.equal(table.get("profileCode"), profileCode), sort, direction, pageable);
    }

    @Override
    protected Page<Subscriber> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

    @Override
    public Page<Subscriber> getSettlementCast(final long settlementOrderId,final byte status
    		,final int pageNumber, final int pageSize) {
    	PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		Direction direction = PageUtil.toDirection("DESC");
		List<String> sort = Collections.singletonList("id");
		return customJpaJoinReportRepository.findAll((table, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(table.get("settlementOrderId"), settlementOrderId));
			predicate.add(cb.lessThanOrEqualTo(table.get("job.workEndDatetime"), (Expression) cb.literal(new Date())));
			if(status!=0) {
				predicate.add(
						cb.and(
							cb.equal(table.get("report.status"),Constants.Report.Attendance.ABSENCE),
							cb.equal(table.get("report.reporterType"),Constants.Report.ReporterType.CLIENT)
						)
				);
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		}, sort, direction, pageRequest);
    }
    
    @Override
    public Page<SubscriberDto> getCastsBySettlement(final long settlementOrderId,final byte status
            ,final int pageNumber, final int pageSize, final String subscriberName) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        Direction direction = PageUtil.toDirection("DESC");
        List<String> sort = Collections.singletonList("id");
        return customJpaJoinReportRepository.findAll((table, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("settlementOrderId"), settlementOrderId));
            if (subscriberName != null) {
                predicate.add(cb.equal(table.get("nickname"), subscriberName));
            }
            /*
            predicate.add(cb.lessThanOrEqualTo(table.get("job.workEndDatetime"), (Expression) cb.literal(new Date())));
            if(status!=0) {
                predicate.add(
                        cb.and(
                            cb.equal(table.get("report.status"),Constants.Report.Attendance.ABSENCE),
                            cb.equal(table.get("report.reporterType"),Constants.Report.ReporterType.CLIENT)
                        )
                );
            }
            */
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(SubscriberDto::new);
    }

    @Override
    public Page<SubscriberLimitDto> getCastsBySettlementForClient(final long settlementOrderId,final byte status
            ,final int pageNumber, final int pageSize, final String subscriberName) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        Direction direction = PageUtil.toDirection("DESC");
        List<String> sort = Collections.singletonList("id");
        return customJpaJoinReportRepository.findAll((table, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("settlementOrderId"), settlementOrderId));
            if (subscriberName != null) {
                predicate.add(cb.equal(table.get("nickname"), subscriberName));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(SubscriberLimitDto::new);
    }

    @Override
    public Page<SubscriberDto> getSubscriberPageByJob(final long jobId,final String sortColumn
            ,final int pageNumber, final int pageSize, String order,String agencyCode) {
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";
        Direction direction = PageUtil.toDirection(order);
        List<String> sort = Collections.singletonList("id");
        return customJpaJoinSubscriberRepository.findAll((table, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("job.id"), jobId));
			predicate.add(cb.lessThanOrEqualTo(table.get("job.workEndDatetime"), (Expression) cb.literal(new Date())));
            if(sortColumn != null){
                if(sortColumn.equals("passing")){
                    predicate.add(cb.equal(table.get("subscriberStatus"), 2));
                }else if(sortColumn.equals("failure")){
                    predicate.add(cb.equal(table.get("subscriberStatus"), 4));
                }else if(sortColumn.equals("underReview")){
                    predicate.add(cb.equal(table.get("subscriberStatus"), 3));
                }else if(sortColumn.equals("readFlag")){
                    predicate.add(
                            cb.and(
                                    table.get("messages.readFlg").in(false),
                                    cb.equal(table.get("messages.receiverType"), 1)
                                    ));
                }
            }
            if(agencyCode != null){
                predicate.add(cb.equal(table.get("model.agencyCode"), agencyCode));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(SubscriberDto::new);
    }

    @Override
    public Page<SubscriberDto> getSubscriberPageWithModel(final Integer subscriberStatus,final Byte messageFlg
    		,final String jobName,final String castName,final String sortColumn, String order
    		,final int pageNumber, final int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";
		Direction direction=null;
		List<String> sortList = null;
		if(sortColumn != null && order != null) {
			direction = PageUtil.toDirection(order);
			switch(sortColumn) {
			case "cast":
				sortList = Collections.singletonList("model.user.name");
				break;
			case "jobname":
				sortList = Collections.singletonList("job.jobName");
				break;
			case "registdate":
				sortList = Collections.singletonList("registerDatetime");
				break;
			}
		} else {
			direction = PageUtil.toDirection("desc");
			sortList = Collections.singletonList("job.id");
		}
		Page<SubscriberDto> subscribers = customJpaJoinSubscriberWithModelRepository.findAll((table, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			if (subscriberStatus != null) {
				predicate.add(cb.equal(table.get("subscriberStatus"), subscriberStatus));
			}
			if (messageFlg != null) {
				if (messageFlg == 0) {
					predicate.add(
							cb.or(
									cb.lessThanOrEqualTo(table.get("subscriberStatus"), (Expression) cb.literal(Constants.Subscriber.SubscriberStatus.REFUSAL)),
									cb.greaterThanOrEqualTo(table.get("subscriberStatus"), (Expression) cb.literal(Constants.Subscriber.SubscriberStatus.NOT_PASS))
							)
					);
				} else if (messageFlg == 1) {
					predicate.add(
							cb.or(
									cb.equal(table.get("subscriberStatus"), cb.literal(Constants.Subscriber.SubscriberStatus.PASS)),
									cb.equal(table.get("subscriberStatus"), cb.literal(Constants.Subscriber.SubscriberStatus.SUBSTITUTE))
							)
					);
				}
			}
			if (jobName != null && jobName.length()>0) {
				predicate.add(cb.like(table.get("job.jobName"), "%" + jobName + "%"));
			}
			if (castName != null && castName.length()>0) {
				predicate.add(cb.like(table.get("model.user.name"), "%" + castName + "%"));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		}, sortList, direction, pageRequest).map(SubscriberDto::new);
		return subscribers;
    }

	public Page<SubscriberDto> getCastByJob(final long jobId,final String sortColumn,final int pageNumber
			, final int pageSize,final String sortOrder,final String agencyCode,final String subscriberName) {
		PageRequest pageable = new PageRequest(pageNumber, pageSize);
	    Objects.requireNonNull(pageable);
	    List<SubscriberDto> dtoList = jdbcTemplate.query(
	    		createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,false,subscriberName),
	    				getSearchParameter(jobId,agencyCode,(int) pageable.getOffset(), pageable.getPageSize(),subscriberName),
	    		(rs,rowNum) -> {
    				SubscriberDto subscriberDto = new SubscriberDto(subscriberRepository.findById(rs.getLong("subscriber_id")).orElse(null));
					if (ObjectUtils.isNotEmpty(rs.getObject("cancelType"))) {
						subscriberDto.setCancelType(CancelType.getEnum(rs.getByte("cancelType")));
					}
					return subscriberDto;
	    		}
     	);
	    int count = jdbcTemplate.queryForObject(
	    		createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,true,subscriberName)
	    		  		,getSearchParameter(jobId,agencyCode,-1,-1,subscriberName)
	    		  		,Integer.class);
		return new PageImpl<SubscriberDto>(dtoList, pageable, count);
	}

	//個人情報を省いたエントリー詳細
	public Page<SubscriberLimitDto> getCastLimitByJob(final long jobId, final String sortColumn, final int pageNumber
			, final int pageSize, final String sortOrder, final String agencyCode, final String subscriberName) {
		PageRequest pageable = new PageRequest(pageNumber, pageSize);
		Objects.requireNonNull(pageable);
		List<SubscriberLimitDto> dtoList = jdbcTemplate.query(
				createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,false,subscriberName),
				getSearchParameter(jobId,agencyCode,(int) pageable.getOffset(), pageable.getPageSize(),subscriberName),
				(rs,rowNum) -> {
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    SubscriberLimitDto dto = new SubscriberLimitDto(subscriberRepository.findById(rs.getLong("subscriber_id")).orElse(null),
                            rs.getString("twitter_access_token"), rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosBySubscriberId(rs.getLong("subscriber_id")),
                            candidateDetail);
                    dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 1 ? true : false);
                    return dto;
				}
		);
		int count = jdbcTemplate.queryForObject(
				createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,true,subscriberName)
				,getSearchParameter(jobId,agencyCode,-1,-1,subscriberName)
				,Integer.class);
		return new PageImpl<SubscriberLimitDto>(dtoList, pageable, count);
	}

    @Override
    public Page<SubscriberLimitDto> getCastNotLimitByJob(long jobId, String sortColumn, String sortOrder, String agencyCode, String subscriberName) {
        List<SubscriberLimitDto> dtoList = jdbcTemplate.query(
                createConfirmCastSqlNotLimit(jobId, agencyCode, sortColumn, sortOrder, false, subscriberName),
                getSearchParameter(jobId, agencyCode, -1, -1, subscriberName),
                (rs, rowNum) -> {
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    Subscriber subscriber = subscriberRepository.findById(rs.getLong("subscriber_id")).orElse(null);
                    SubscriberLimitDto dto = new SubscriberLimitDto(subscriber,
                            rs.getString("twitter_access_token"),
                            rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosBySubscriberId(rs.getLong("subscriber_id")),
                            candidateDetail);

                    //Get logo of production start
                    Long organizerId = subscriber.getModel().getOrganizerId();
                    databaseService.setLogoToSubscriberLimitDto(organizerId, dto);
                    //end
                    dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 1 ? true : false);
                    return dto;
                }
        );
        return new PageImpl<SubscriberLimitDto>(dtoList);
    }

	/**
	 * 案件に紐づく応募者の一覧を取得する。
	 * subscriber
	 * 
	 */
	public Page<SubscriberLimitDto> getSubscribersOfJob(final long jobId, final String search, final String sortBy, final String order) {
		
		// create page-request and check it.
		
		// build a sql for fetching subscribers.
		SubscriberSqlBuilder sqlBuilder = new SubscriberSqlBuilder();
		sqlBuilder.createWhere(jobId, search);
		sqlBuilder.setOrder(sortBy, order);
		sqlBuilder.build(false);
		
		// need to set Map for placeholder.
		ImmutableMap.Builder<String, Object> parameterBuilder = new ImmutableMap.Builder<>();
		parameterBuilder.put("jobId", jobId);

		// fetch subscribers in the request condition.
		List<SubscriberLimitDto> dtoList = jdbcTemplate.query(
				sqlBuilder.getSql(),
				parameterBuilder.build(),
                (rs, rowNum) -> {
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    return new SubscriberLimitDto(subscriberRepository.findById(rs.getLong("subscriber_id")).orElse(null),
                            rs.getString("twitter_access_token"),
                            rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosBySubscriberId(rs.getLong("subscriber_id")),
                            candidateDetail,
							databaseService.getExtendWebsites(rs.getLong("model_id")));
				}
		);
		
		// count
		parameterBuilder = new ImmutableMap.Builder<>();
		parameterBuilder.put("jobId", jobId);

		return new PageImpl<SubscriberLimitDto>(dtoList);
	}


	private String createConfirmCastSql(final long jobId,final String agencyCode,final String sortColumn
			,final String sortOrder,final boolean isCount,final String subscriberName) {
    	String sql= "SELECT ";
    	if(!isCount) {
    		sql += " s.id as subscriber_id, "
    				+ "sns.twitter_access_token, "
    				+ "sns.instagram_access_token "
                    + ",(SELECT CASE MIN(read_flg) WHEN 0 THEN 1 ELSE 0 END FROM message m WHERE s.id=m.subscriber_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))) as read_flg "
					+ ",cd.id"
					+ ",cd.external_check_flg"
					+ ",jc.type as cancelType ";

	    } else {
	    	sql += " COUNT(s.id) ";
	    }
    	sql += " FROM subscriber s "
    		+ " INNER JOIN model md ON s.model_id=md.user_id "
    		+ " LEFT JOIN sns ON sns.model_id=s.model_id"
    		+ " LEFT JOIN candidate_detail cd ON cd.subscriber_id = s.id "
		    + " LEFT JOIN (SELECT max(jc.id) id, jc.job_id, jc.type, jc.model_id FROM job_cancel jc WHERE jc.job_id = :jobId AND jc.order_type = 0 AND jc.status = 1 GROUP BY jc.job_id, jc.model_id, jc.order_id, jc.order_type) as jc ON s.job_id = jc.job_id AND s.model_id = jc.model_id";
    	//WHERE条件作成
    	String where = " s.job_id =:jobId ";
    	if(agencyCode!=null) {
    		where += " AND md.agency_code=:agency_code ";
    	}
    	if(subscriberName!=null) {
            where += String.format(" AND (CONVERT(AES_DECRYPT(FROM_BASE64(s.nickname), '%s') USING utf8) LIKE :subscriberName or s.profile_code LIKE :subscriberName)  ", Crypto.SECRET_STRING);
        }
    	sql += " WHERE " + where;
    	if (!isCount){
		    //ソート条件作成
		    String column = (sortColumn!=null) ? sortColumn : "s.id";
		    String order = (sortOrder !=null) ? sortOrder : "desc";
		    String sortStatus="";
	    	switch(column) {
                case "applicants": //応募中
                    sortStatus= " subscriber_status=0 " + order + " ,subscriber_status " + order;
                    break;
		    	case "passing":	//合格
		    		sortStatus= " subscriber_status=2 " + order + " ,subscriber_status " + order;
		    		break;
		    	case "failure":	//不合格
		    		sortStatus= " subscriber_status=4 " + order + " ,subscriber_status " + order;
		    		break;
		    	case "underReview":	//再判定
		    		sortStatus= " subscriber_status=3 " + order + " ,subscriber_status " + order;
		    		break;
		    	case "readFlag":
		    		sortStatus=" read_flg " + order;
		    		break;
		    	default:
		    		sortStatus= column + " " + order;
		    		break;
	    	}
	    	sql += " ORDER BY " + sortStatus;
    		sql += " LIMIT :startLimit, :endLimit ";
    	}
	    return sql;
	}

    private String createConfirmCastSqlNotLimit(final long jobId, final String agencyCode, final String sortColumn
            , final String sortOrder, final boolean isCount, final String subscriberName) {
        String sql = "SELECT ";
        if (!isCount) {
            sql += " s.id as subscriber_id, "
                    + "sns.twitter_access_token, "
                    + "sns.instagram_access_token "
                    + ",(SELECT CASE MIN(read_flg) WHEN 0 THEN 1 ELSE 0 END FROM message m WHERE s.id=m.subscriber_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))) as read_flg "
                    + ",cd.id"
                    + ",cd.external_check_flg ";

        }
        sql += " FROM subscriber s "
                + " INNER JOIN model md ON s.model_id=md.user_id "
                + " LEFT JOIN sns ON sns.model_id=s.model_id"
                + " LEFT JOIN candidate_detail cd ON cd.subscriber_id = s.id ";
        //WHERE条件作成
        String where = " s.job_id =:jobId ";
        if (agencyCode != null) {
            where += " AND md.agency_code=:agency_code ";
        }
        if (subscriberName != null) {
            where += " AND s.nickname=:subscriberName ";
        }
        sql += " WHERE " + where;
        if (!isCount) {
            //ソート条件作成
            String column = (sortColumn != null) ? sortColumn : "md.instagram_follower_count";
            String order = (sortOrder != null) ? sortOrder : "desc";
            String sortStatus = "";
            switch (column) {
                case "applicants": //応募中
                    sortStatus = " subscriber_status=0 " + order + " ,subscriber_status " + order;
                    break;
                case "passing":    //合格
                    sortStatus = " subscriber_status=2 " + order + " ,subscriber_status " + order;
                    break;
                case "failure":    //不合格
                    sortStatus = " subscriber_status=4 " + order + " ,subscriber_status " + order;
                    break;
                case "underReview":    //再判定
                    sortStatus = " subscriber_status=3 " + order + " ,subscriber_status " + order;
                    break;
                case "readFlag":
                    sortStatus = " read_flg " + order;
                    break;
                default:
                    sortStatus = column + " " + order;
                    break;
            }
            sql += " ORDER BY " + sortStatus;
        }
        return sql;
    }

	/**
	 * 条件検索パラメータ取得
	 * @return
	 */
	private ImmutableMap<String, Object> getSearchParameter(
		final Long jobId,
		final String agencyCode,
		final int startLimit,
		final int endLimit,
		final String subscriberName
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (jobId != null) {
			builder.put("jobId", jobId);
		}
		if (agencyCode != null) {
			builder.put("agency_code", agencyCode);
		}
        if (!StringUtils.isEmpty(subscriberName)) {
            builder.put("subscriberName", "%" + subscriberName + "%");
        }
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}

    private CustomJpaRepository<Subscriber, Long> customJpaRepository;
    private CustomJpaRepository<Subscriber, Long> customJpaJoinReportRepository;
    private CustomJpaRepository<Subscriber, Long> customJpaJoinSubscriberRepository;
    private CustomJpaRepository<Subscriber, Long> customJpaJoinSubscriberWithModelRepository;

    @Autowired
    public SubscriberPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepository(
                    Subscriber.class,
                    entityManager,
                    ImmutableMap.of(
                            "job", Job.class,
                            "job.client", Client.class)
                );

        customJpaJoinReportRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
        		Subscriber.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                        .put("report", ImmutablePair.of(Report.class, JoinType.LEFT))
                        .build()
        );
        customJpaJoinSubscriberRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Subscriber.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                        .put("model", ImmutablePair.of(Model.class, JoinType.INNER))
                        .put("messages", ImmutablePair.of(Message.class, JoinType.LEFT))
                        .build()
        );
        customJpaJoinSubscriberWithModelRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Subscriber.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                        .put("model", ImmutablePair.of(Model.class, JoinType.INNER))
                        .put("model.user", ImmutablePair.of(User.class, JoinType.INNER))
                        .build()
        );

    }
}