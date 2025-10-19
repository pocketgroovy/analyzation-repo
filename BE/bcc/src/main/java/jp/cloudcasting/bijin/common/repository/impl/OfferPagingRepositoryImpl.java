package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.CustomJpaRepository;
import jp.cloudcasting.bijin.common.repository.OfferPagingRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.OfferRejectRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
public class OfferPagingRepositoryImpl extends AbstractPagingRepository<Offer> implements OfferPagingRepository {

    private CustomJpaRepository<Offer, Long> customJpaRepository;
    private CustomJpaRepository<Offer, Long> customJpaJoinReportRepository;
    private CustomJpaRepository<Offer, Long> customJpaJoinSubscriberRepository;
    private CustomJpaRepository<Offer, Long> customJpaAdminOfferRepository;
    private CustomJpaRepository<Offer, Long> customJpaOrganizerOfferRepository;

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	OfferRejectRepository offerRejectRepository;

    @Autowired @Lazy
	DatabaseService databaseService;

    @Autowired
    public OfferPagingRepositoryImpl(EntityManager entityManager) {
        customJpaRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Offer.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("userBySubmitterId", ImmutablePair.of(User.class, JoinType.LEFT))
                        .put("userByReceiverId", ImmutablePair.of(User.class, JoinType.LEFT))
                        .put("settlementOrder", ImmutablePair.of(SettlementOrder.class, JoinType.LEFT))
                        .build()
        );
        customJpaJoinReportRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Offer.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                .put("report", ImmutablePair.of(Report.class, JoinType.LEFT))
                .build()
        );
        customJpaJoinSubscriberRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Offer.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                        .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                        .put("talent", ImmutablePair.of(Model.class, JoinType.INNER))
                        .put("messages", ImmutablePair.of(Message.class, JoinType.LEFT))
                        .build()
        );
        customJpaAdminOfferRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Offer.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                .put("settlementOrder", ImmutablePair.of(SettlementOrder.class, JoinType.LEFT))
                .put("userByReceiverId", ImmutablePair.of(User.class, JoinType.INNER))
                .put("job.client", ImmutablePair.of(Client.class, JoinType.INNER))
                .put("job.client.user", ImmutablePair.of(User.class, JoinType.INNER))
                .build()
        );
        customJpaOrganizerOfferRepository = CustomJpaRepository.createCustomJpaRepositoryWithJoinType(
                Offer.class,
                entityManager,
                new ImmutableMap.Builder<String, Pair<Class<? extends CryptColumns>, JoinType>>()
                .put("job", ImmutablePair.of(Job.class, JoinType.INNER))
                .put("userByReceiverId", ImmutablePair.of(User.class, JoinType.INNER))
                .put("talent", ImmutablePair.of(Model.class, JoinType.INNER))
                .put("job.client", ImmutablePair.of(Client.class, JoinType.INNER))
                .put("job.client.user", ImmutablePair.of(User.class, JoinType.INNER))
                .build()
        );
    }

    @Override
    public Page<Offer> findAll(BiFunction<TableExpression, CriteriaBuilder, Predicate> where, List<String> sort, Sort.Direction direction, Pageable pageable) {
        return customJpaRepository.findAll(where, sort, direction, pageable);
    }

    @Override
    public Page<Offer> getSettlementCast(final long settlementOrderId,final byte status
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
            if(sortColumn != null){
                if(sortColumn.equals("passing")){
                    predicate.add(
                            cb.or(
                                    cb.equal(table.get("status"), 8),
                                    cb.equal(table.get("status"), 9),
                                    cb.equal(table.get("status"), 10)
                                    ));
                }else if(sortColumn.equals("failure")){
                    predicate.add(
                            cb.or(
                                    cb.equal(table.get("status"), 2),
                                    cb.equal(table.get("status"), 3),
                                    cb.equal(table.get("status"), 4)
                            ));
                }else if(sortColumn.equals("underReview")){
                    predicate.add(cb.equal(table.get("status"), 7));
                }else if(sortColumn.equals("readFlag")){
                    predicate.add(
                            cb.and(
                                    table.get("messages.readFlg").in(false),
                                    cb.equal(table.get("messages.receiverType"), 1)
                                    ));
                }
            }
            if(agencyCode != null){
                predicate.add(cb.equal(table.get("talent.agencyCode"), agencyCode));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        }, sort, direction, pageRequest).map(SubscriberDto::new);
    }

    @Override
    public Page<OfferClientDto> getAdminOffer(final Byte requestNum,final String clientName,final String kanaClientName
    		,final String castName,final String jobId, final String jobName, final String sortColumn, String order
    		,final int pageNumber, final int pageSize) {
    	PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";
		Direction direction = PageUtil.toDirection(order);
		String tmpJobid = null;
		String tmpClientTypeId = null;
		if (jobId != null){
			tmpJobid = getJobId(jobId);
			tmpClientTypeId = getClientTypeId(jobId);
		}

		final String compareJobId = tmpJobid;
		final String compareClientTypeId = tmpClientTypeId;

		List<String> sortList = null;
		if(sortColumn != null && order != null) {
			switch(sortColumn) {
			case "name":
				sortList = Collections.singletonList("job.client.user.name");
				break;
			case "startdate":
				sortList = Collections.singletonList("job.recruitmentStartDatetime");
				break;
			case "enddate":
				sortList = Collections.singletonList("job.recruitmentEndDatetime");
				break;
			case "wstartdate":
				sortList = Collections.singletonList("job.workStartDatetime");
				break;
			}
		} else {
			sortList = Collections.singletonList("job.id");
		}
		Page<OfferClientDto> offerClients = customJpaAdminOfferRepository.findAll((table, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(table.get("job.jobType"),1));

			// 下書き
			if (requestNum != null && requestNum == 11) {
				predicate.add(cb.equal(table.get("job.approvalStatus"),(byte)0));
			} else {
				predicate.add(cb.greaterThanOrEqualTo(table.get("job.approvalStatus"), (Expression) cb.literal((byte) 1)));

				if (requestNum != null) {
					if (requestNum == 2) {
						predicate.add(
								cb.and(
										cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte) 4)),
										cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte) 2))
								));
					} else if (requestNum == 7) {
						predicate.add(
								cb.and(
										cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte) 9)),
										cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte) 7))
								));
					} else if (requestNum == 8) {
						predicate.add(cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte) 9)));
					} else if (requestNum == 10) {
						predicate.add(cb.equal(table.get("settlementOrder.status"), (Expression) cb.literal((byte) 1)));
					} else if (requestNum == 99) {
					} else {
						predicate.add(cb.equal(table.get("status"), requestNum));
					}
				}
			}

			List<Predicate> orPredicate = new ArrayList<>();
			if(clientName!=null) {
				orPredicate.add(cb.like(table.get("job.client.user.name"), "%" + clientName + "%"));
			}
			if(kanaClientName!=null) {
				orPredicate.add(cb.like(table.get("job.client.user.kana"), "%" + kanaClientName + "%"));
			}
			if(castName!=null) {
				orPredicate.add(cb.like(table.get("userByReceiverId.name"), "%" + castName + "%"));
			}
			if(compareJobId!=null) {
				orPredicate.add(cb.equal(table.get("job.id"), compareJobId));
			}
			if(jobName!=null) {
				orPredicate.add(cb.like(table.get("job.jobName"), "%" + jobName + "%"));
			}
			if(!ListUtils.isEmpty(orPredicate)) {
				predicate.add(orPredicate.stream().reduce(cb::or).get());
			}

			if(compareClientTypeId != null){
				predicate.add(cb.equal(table.get("job.client.user.typeId"), compareClientTypeId));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		} , sortList, direction, pageRequest).map(OfferClientDto::new);
    	return offerClients;
    }

	@Override
	public Page<OfferClientDto> getAdminDraftOffer(final Byte requestNum,final String clientName,final String kanaClientName
			,final String castName,final String jobId,final String sortColumn, String order
			,final int pageNumber, final int pageSize) {
		PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
		order = order != null ? order : "desc";
		Direction direction = PageUtil.toDirection(order);
		String tmpJobid = null;
		if (jobId != null){
			tmpJobid = getJobId(jobId);
		}

		final String compareJobId = tmpJobid;
		List<String> sortList = null;
		if(sortColumn != null && order != null) {
			switch(sortColumn) {
				case "name":
					sortList = Collections.singletonList("job.client.user.name");
					break;
				case "startdate":
					sortList = Collections.singletonList("job.recruitmentStartDatetime");
					break;
				case "enddate":
					sortList = Collections.singletonList("job.recruitmentEndDatetime");
					break;
				case "wstartdate":
					sortList = Collections.singletonList("job.workStartDatetime");
					break;
			}
		} else {
			sortList = Collections.singletonList("job.id");
		}
		Page<OfferClientDto> offerClients = customJpaAdminOfferRepository.findAll((table, cb) -> {
			List<Predicate> predicate = new ArrayList<>();
			predicate.add(cb.equal(table.get("job.jobType"),1));
			//predicate.add(cb.greaterThanOrEqualTo(table.get("job.approvalStatus"),(Expression) cb.literal((byte)0)));
			predicate.add(cb.equal(table.get("job.approvalStatus"),(byte)0));
			if(requestNum!=null) {
				if(requestNum==2){
					predicate.add(
							cb.and(
									cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)4)),
									cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)2))
							));
				}else if(requestNum==7){
					predicate.add(
							cb.and(
									cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)9)),
									cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)7))
							));
				}else if(requestNum==8){
					predicate.add(cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)9)));
				}else if(requestNum==10){
					predicate.add(cb.equal(table.get("settlementOrder.status"), (Expression) cb.literal((byte)1)));
				}else if(requestNum==99){
				}else{
					predicate.add(cb.equal(table.get("status"),requestNum));
				}
			}
			if(clientName!=null) {
				predicate.add(cb.like(table.get("job.client.user.name"), "%" + clientName + "%"));
			}
			if(kanaClientName!=null) {
				predicate.add(cb.like(table.get("job.client.user.kana"), "%" + kanaClientName + "%"));
			}
			if(castName!=null) {
				predicate.add(cb.like(table.get("userByReceiverId.name"), "%" + castName + "%"));
			}
			if(compareJobId!=null) {
				predicate.add(cb.equal(table.get("job.id"), compareJobId));
			}
			return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
		} , sortList, direction, pageRequest).map(OfferClientDto::new);
		return offerClients;
	}

    @Override
    public Page<OfferClientForOrganizerDto> getOrganizerOffer(final Byte requestNum,final String clientName
            ,final String castName,final String jobName,final String agencyCode,final Long organizerId,final String sortColumn, String order
            ,final int pageNumber, final int pageSize) {
        final Map<String, List<String>> sortColumns = new ImmutableMap.Builder<String, List<String>>()
                .put("name", ImmutableList.of("userByReceiverId.name"))
                .put("jobName", ImmutableList.of("job.jobName"))
                .put("clientName", ImmutableList.of("job.client.user.name"))
                .put("status", ImmutableList.of("status"))
                .build();
        PageRequest pageRequest = new PageRequest(pageNumber, pageSize);
        order = order != null ? order : "desc";
        Direction direction = PageUtil.toDirection(order);
        List<String> sortList = sortColumn == null ? Collections.singletonList("id") : sortColumns.get(sortColumn);
        Page<OfferClientForOrganizerDto> offerClients = customJpaOrganizerOfferRepository.findAll((table, cb) -> {
            List<Predicate> predicate = new ArrayList<>();
            predicate.add(cb.equal(table.get("job.jobType"),1));
            predicate.add(
            	cb.or(
					cb.and(
							cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)4)),
							cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)2))
					),
					cb.greaterThanOrEqualTo(table.get("status"),(Expression) cb.literal((byte)6))
			));
            if(requestNum!=null) {//ステータス絞りこみ
                if(requestNum==2){
                    predicate.add(
                            cb.and(
                                    cb.lessThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)4)),
                                    cb.greaterThanOrEqualTo(table.get("status"), (Expression) cb.literal((byte)2))
                            ));
                }else if(requestNum==7){
                    predicate.add(cb.equal(table.get("status"), (Expression) cb.literal((byte)7)));
                }else if(requestNum==8){
                    predicate.add(
                            cb.or(
                                    cb.equal(table.get("status"), (Expression) cb.literal((byte)8)),
                                    cb.equal(table.get("status"), (Expression) cb.literal((byte)9))
                            ));
                }else if(requestNum==10){
                    predicate.add(cb.equal(table.get("status"), (Expression) cb.literal((byte)10)));
                }else if(requestNum==99){
                }else{
                    predicate.add(cb.equal(table.get("status"),requestNum));
                }
            }
            if(clientName!=null && jobName!=null && castName!=null){
                predicate.add(
                        cb.or(
                                cb.like(table.get("job.client.user.name"), "%" + clientName + "%"),
                                cb.like(table.get("job.jobName"), "%" + jobName + "%"),
                                cb.like(table.get("userByReceiverId.name"), "%" + castName + "%")
                        ));
            }else if(clientName!=null && jobName!=null){
                predicate.add(
                        cb.or(
                                cb.like(table.get("job.client.user.name"), "%" + clientName + "%"),
                                cb.like(table.get("job.jobName"), "%" + jobName + "%")
                        ));
            }else if(jobName!=null && castName!=null){
                predicate.add(
                        cb.or(
                                cb.like(table.get("job.jobName"), "%" + jobName + "%"),
                                cb.like(table.get("userByReceiverId.name"), "%" + castName + "%")
                        ));
            }else if(clientName!=null && castName!=null){
                predicate.add(
                        cb.or(
                                cb.like(table.get("job.client.user.name"), "%" + clientName + "%"),
                                cb.like(table.get("userByReceiverId.name"), "%" + castName + "%")
                        ));
            }else if(clientName!=null){
                predicate.add(cb.like(table.get("job.client.user.name"), "%" + clientName + "%"));
            }else if(jobName!=null){
                predicate.add(cb.like(table.get("job.jobName"), "%" + jobName + "%"));
            }else if(castName!=null){
                predicate.add(cb.like(table.get("userByReceiverId.name"), "%" + castName + "%"));
            }
            if(agencyCode!=null){
                predicate.add(cb.equal(table.get("talent.agencyCode"),agencyCode));
            }
            if(organizerId!=null){
                predicate.add(cb.equal(table.get("talent.organizerId"),organizerId));
            }
            return ListUtils.isEmpty(predicate) ? null : predicate.stream().reduce(cb::and).get();
        } , sortList, direction, pageRequest).map(OfferClientForOrganizerDto::new);
        return offerClients;
    }

	public Page<SubscriberDto> getCastByJob(final long jobId,final String sortColumn,final int pageNumber
			, final int pageSize,final String sortOrder,final String agencyCode, final String subscriberName) {
		PageRequest pageable = new PageRequest(pageNumber, pageSize);
	    Objects.requireNonNull(pageable);
	    List<SubscriberDto> dtoList = jdbcTemplate.query(
	    		createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,false, subscriberName),
	    				getSearchParameter(jobId,agencyCode,(int) pageable.getOffset(), pageable.getPageSize(), subscriberName),
	    		(rs,rowNum) -> {
					Offer offer = offerRepository.findById(rs.getLong("order_id")).orElse(null);
					OfferReject offerReject = offerRejectRepository.findOfferRejectByOfferId(rs.getLong("offer_id"));

					SubscriberDto subscriberDto = new SubscriberDto(offer,offerReject);
					if (ObjectUtils.isNotEmpty(rs.getObject("cancelType"))) {
						subscriberDto.setCancelType(CancelType.getEnum(rs.getByte("cancelType")));
					}
					return subscriberDto;
	    		}
     	);
	    int count = jdbcTemplate.queryForObject(
	    		createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,true, subscriberName)
	    		  		,getSearchParameter(jobId,agencyCode,-1,-1, subscriberName)
	    		  		,Integer.class);
		return new PageImpl<SubscriberDto>(dtoList, pageable, count);
	}

	public Page<SubscriberLimitDto> getCastLimitByJob(final long jobId, final String sortColumn, final int pageNumber
			, final int pageSize, final String sortOrder, final String agencyCode, final String subscriberName) {
		PageRequest pageable = new PageRequest(pageNumber, pageSize);
		Objects.requireNonNull(pageable);
		List<SubscriberLimitDto> dtoList = jdbcTemplate.query(
				createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,false, subscriberName),
				getSearchParameter(jobId,agencyCode,(int) pageable.getOffset(), pageable.getPageSize(), subscriberName),
				(rs,rowNum) -> {
                    Offer offer = offerRepository.findById(rs.getLong("order_id")).orElse(null);
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    SubscriberLimitDto dto = new SubscriberLimitDto(offer, rs.getString("twitter_access_token"),
                            rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosByOfferId(offer.getId()),
                            candidateDetail);
					dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 1 ? true : false);
					return dto;
				}
		);
		int count = jdbcTemplate.queryForObject(
				createConfirmCastSql(jobId,agencyCode,sortColumn,sortOrder,true, subscriberName)
				,getSearchParameter(jobId,agencyCode,-1,-1, subscriberName)
				,Integer.class);
		return new PageImpl<SubscriberLimitDto>(dtoList, pageable, count);
	}

	@Override
    public Page<SubscriberLimitDto> getCastNotLimitByJob(long jobId, String sortColumn, String sortOrder, String agencyCode, String subscriberName) {
        List<SubscriberLimitDto> dtoList = jdbcTemplate.query(
                createConfirmCastSqlNotLimit(jobId, agencyCode, sortColumn, sortOrder, false),
                getSearchParameter(jobId, agencyCode, -1, -1, subscriberName),
                (rs, rowNum) -> {
                    Offer offer = offerRepository.findById(rs.getLong("order_id")).orElse(null);
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    SubscriberLimitDto dto = new SubscriberLimitDto(offer, rs.getString("twitter_access_token"),
                            rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosByOfferId(offer.getId()),
                            candidateDetail);

                    //Get logo of production start
                    Long organizerId = offer.getTalent().getOrganizerId();
                    databaseService.setLogoToSubscriberLimitDto(organizerId, dto);
                    //end
                    dto.setClientHasUnreadMessages(rs.getLong("read_flg") == 1 ? true : false);
                    return dto;
                }
        );
		return new PageImpl<SubscriberLimitDto>(dtoList);
	}

	private String createConfirmCastSql(final long jobId, final String agencyCode, final String sortColumn
			, final String sortOrder, final boolean isCount, final String subscriberName) {
    	String sql= "SELECT ";
    	if(!isCount) {
			sql += " o.id as order_id, "
					+ "o.id as offer_id, "
    				+ "sns.twitter_access_token, "
    				+ "sns.instagram_access_token "
	    			+ ",(SELECT CASE MIN(read_flg) WHEN 0 THEN 1 ELSE 0 END FROM message m WHERE o.id=m.offer_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))) as read_flg "
					+ ",cd.id "
					+ ",cd.external_check_flg "
					+ ",j.recruitment_end_datetime "
					+ ",jc.type as cancelType ";
	    } else {
	    	sql += " COUNT(o.id) ";
	    }
    	sql += " FROM offer o "
    		+ " INNER JOIN job j ON o.job_id=j.id "
    		+ " INNER JOIN model md ON md.user_id=o.receiver_id "
    		+ " LEFT JOIN sns ON sns.model_id=o.receiver_id "
    		+ " LEFT JOIN candidate_detail cd ON cd.offer_id = o.id "
    		+ " INNER JOIN user u ON u.id = o.receiver_id "
            + " LEFT JOIN (SELECT max(jc.id) id, jc.job_id, jc.type, jc.model_id FROM job_cancel jc WHERE jc.job_id = :jobId AND jc.order_type = 0 AND jc.status = 1 GROUP BY jc.job_id, jc.model_id, jc.order_id, jc.order_type) as jc ON o.job_id = jc.job_id AND o.receiver_id = jc.model_id";
    	//WHERE条件作成
    	String where = " j.id=:jobId ";
    	if(agencyCode!=null) {
    		where += " AND md.agency_code=:agency_code ";
    	}
		if(subscriberName!=null) {
			where += " AND (u.name LIKE :subscriberName or md.profile_code LIKE :subscriberName)  ";
		}
    	sql += " WHERE " + where;
    	if (!isCount){
		    //ソート条件作成
		    String column = (sortColumn!=null) ? sortColumn : "o.id";
		    String order = (sortOrder !=null) ? sortOrder : "desc";
		    String sortStatus="";
	    	switch(column) {
		    	case "passing":	//合格
		    		sortStatus= " status=10 " + order + " ,status=9 " + order + " ,status=8 " + order + " ,status " + order;
		    		break;
		    	case "failure":	//不合格
		    		sortStatus=" status=4 " + order + " ,status=3 " + order + " ,status=2 " + order + " ,status " + order;
		    		break;
                case "applicants": //オファー中
                    sortStatus=" status=6 " + order + " ,status " + order;
                    break;
		    	case "underReview":	//再判定
		    		sortStatus=" status=7 " + order + " ,status " + order;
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

	private String createConfirmCastSqlNotLimit(final long jobId,final String agencyCode,final String sortColumn
			,final String sortOrder,final boolean isCount) {
		String sql= "SELECT ";
		if(!isCount) {
			sql += " o.id as order_id, "
					+ "o.id as offer_id, "
					+ "sns.twitter_access_token, "
					+ "sns.instagram_access_token "
					+ ",(SELECT CASE MIN(read_flg) WHEN 0 THEN 1 ELSE 0 END FROM message m WHERE o.id=m.offer_id AND (m.receiver_type=1 OR (m.sender_type=3 AND m.receiver_type IN (2,4,5,6,7)))) as read_flg "
					+ ",cd.id "
					+ ",cd.external_check_flg ";
		}
		sql += " FROM offer o "
				+ " INNER JOIN job j ON o.job_id=j.id "
				+ " INNER JOIN model md ON md.user_id=o.receiver_id "
				+ " LEFT JOIN sns ON sns.model_id=o.receiver_id "
				+ " LEFT JOIN candidate_detail cd ON cd.offer_id = o.id ";
		//WHERE条件作成
		String where = " j.id=:jobId ";
		if(agencyCode!=null) {
			where += " AND md.agency_code=:agency_code ";
		}
        sql += " WHERE " + where;
        if (!isCount) {
            //ソート条件作成
            String column = (sortColumn == null) ? "md.instagram_follower_count" : sortColumn;
            String order = (sortOrder == null) ? "desc" : sortOrder;
            String sortStatus = "";
            switch (column) {
                case "passing":    //合格
                    sortStatus = " status=10 " + order + " ,status=9 " + order + " ,status=8 " + order + " ,status " + order;
                    break;
                case "failure":    //不合格
                    sortStatus = " status=4 " + order + " ,status=3 " + order + " ,status=2 " + order + " ,status " + order;
                    break;
                case "applicants": //オファー中
                    sortStatus = " status=6 " + order + " ,status " + order;
                    break;
                case "underReview":    //再判定
                    sortStatus = " status=7 " + order + " ,status " + order;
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
	 * 案件に紐づく応募者の一覧を取得する。
	 * subscriber
	 * 
	 */
    public Page<SubscriberLimitDto> getSubscribersOfJob(final long jobId, final String search, final String sortBy, final String order) {

		// build a sql for fetching subscribers.
		OfferSqlBuilder sqlBuilder = new OfferSqlBuilder();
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
                    Offer offer = offerRepository.findOfferByJobIdAndUserId(rs.getLong("job_id"), rs.getLong("receiver_id"));
                    CandidateDetail candidateDetail = new CandidateDetail();
                    candidateDetail.setId(rs.getLong("cd.id"));
                    candidateDetail.setExternalCheckFlg(rs.getByte("external_check_flg"));
                    return new SubscriberLimitDto(offer, rs.getString("twitter_access_token"),
                            rs.getString("instagram_access_token"),
                            databaseService.listCandidateMemosByOfferId(offer.getId()),
                            candidateDetail,
                            databaseService.getExtendWebsites(offer.getTalent().getUserId()));
				}
		);

        return new PageImpl<SubscriberLimitDto>(dtoList);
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

	private String getJobId(final String target){
		String result = null;		
		String regex = "[1-9](.+$)";

		if (getClientTypeId(target) != null){
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(target);
			if (matcher.find()){
				//前方から0以外の数値を確認したら行末まで取得
				result = matcher.group(0);
			}
		} else{
			//数値化できるか
			if (BigIntObfuscator.listDeobfuscate(target) != null){
				result = BigIntObfuscator.listDeobfuscate(target).toString();
			}
		}

		return result;
	}

	private String getClientTypeId(final String target) {
		String of_client = "OF00";//一般クライアントの指名案件
		String of_production = "PO00";//プロダクションの指名案件
		String of_agent = "AO00";//エージェントの指名案件

		if (target.startsWith(of_client)) {
			return "1";
		} else if (target.startsWith(of_production)) {
			return "3";
		} else if (target.startsWith(of_agent)) {
			return "8";
		}

		return null;
	}
}
