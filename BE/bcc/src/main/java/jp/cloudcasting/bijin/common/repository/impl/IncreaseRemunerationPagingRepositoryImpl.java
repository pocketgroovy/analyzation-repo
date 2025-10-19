package jp.cloudcasting.bijin.common.repository.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.repository.IncreaseRemunerationPagingRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.portal.dto.IncreaseRemunerationListDto;
import jp.cloudcasting.bijin.portal.dto.IncreaseRemunerationListPreDto;

@Repository
public class IncreaseRemunerationPagingRepositoryImpl implements IncreaseRemunerationPagingRepository{
	 
	private static final String SORT_COLUM_CAST_NAME_NAME = "cast";
	private static final String SORT_COLUM_JOBID_NAME = "job";
	private static final String SORT_COLUM_JOBID_ID = "jobId";

	/** BASE FROM */
	private static final String BASE_SQL = "SELECT "
			+ "i.id as id, "
			+ "i.offer_id as offer_id, "
			+ "i.subscriber_id as subscriber_id, "
			+ "i.increase_type as increase_type, "
			+ "i.add_fee as add_fee, "
			+ "i.increase_condition as increase_condition, "
			+ "i.increase_flag as increase_flag, "
			+ "i.cast_acknowledgment_flag as cast_acknowledgment_flag, "
			+ "i.admin_approval_flag as admin_approval_flag, "
			+ "i.complete_settlement_flag as complete_settlement_flag, "
			+ "i.payment_timing as payment_timing, "
			+ "i.created as created "
			+ "FROM increase_remuneration as i ";
	
	/** count用　*/
	private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) FROM( SELECT i.id FROM increase_remuneration  i  ";
	private static final String SQL_SELECT_COUNT_BASE_END = ") count ";
	

	/**
	 * WHERE
	 */
	private static final String BASE_WHERE_SQL = "WHERE i.payment_timing IN (:timing) ";
	
	/** BASE ORDERBY*/
	private static final String NOT_TARGET_ORDER_BY_SQL = "ORDER BY CASE i.admin_approval_flag WHEN 0 THEN 1 WHEN 1 THEN 2 ELSE 3 END, i.admin_approval_flag, i.created DESC ";
	
	/**
	 * JOIN
	 */
	/** CAST関連でソートする場合に利用するJOIN */
	private static final String LEFT_JOIN_BY_CAST_SQL = "LEFT JOIN subscriber s ON s.id = i.subscriber_id "
			+ "LEFT JOIN offer o ON o.id = i.offer_id " 
			+ "LEFT JOIN user su ON su.id = s.model_id "
			+ "LEFT JOIN user ou ON ou.id = o.receiver_id ";
	/** JOB関連でソートする場合に利用するJOIN */
	private static final String LEFT_JOIN_BY_JOB_SQL = "LEFT JOIN subscriber s ON s.id = i.subscriber_id " + 
			"LEFT JOIN offer o ON o.id = i.offer_id " + 
			"LEFT JOIN job sj ON sj.id = s.job_id " + 
			"LEFT JOIN job oj ON oj.id = o.job_id ";
	
	
	/**
	 * ORDER BY
	 */
	/** ORDERBY 指定なしの場合に利用 */
//	private static final String ORDERBY_BASE_SQL = "ORDER BY CASE i.adminApprovalFlag WHEN 0 THEN 1 WHEN 1 THEN 2 ELSE 3 END,i.adminApprovalFlag,i.created DESC ";
	/** CASTNAMEでORDER BYする場合に利用 */
	private static final String ORDERBY_CAST_NAME_SQL = "ORDER BY (CASE WHEN su.name IS NULL THEN ou.name ELSE su.name END) ";
	/** JOBNAMEでORDER BYする場合に利用 */
	private static final String ORDERBY_JOB_NAME_SQL = "ORDER BY (CASE WHEN sj.job_name IS NULL THEN oj.job_name ELSE sj.job_name END) ";
	/** JOB_IDでORDER BYする場合に利用 */
	private static final String ORDERBY_JOB_ID_SQL = "ORDER BY (CASE WHEN sj.id IS NULL THEN oj.id ELSE sj.id END) ";

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	SubscriberRepository subscriberRepository;
	
	@Override
	public Page<IncreaseRemunerationListDto> findByList(final List<Byte> paymentTimingList,
			final String sortColumn, final String sortOrder, Byte approvalStatus,final Pageable pageable) {
		Objects.requireNonNull(paymentTimingList);
		Objects.requireNonNull(pageable);
		Integer count = jdbcTemplate.queryForObject(
				createSearchSql(sortColumn, sortOrder, approvalStatus, -1, -1, true),
				getSearchParameter(paymentTimingList, sortColumn, sortOrder, approvalStatus, -1, -1),
				Integer.class);
		List<IncreaseRemunerationListPreDto> preResult = jdbcTemplate.query(createSearchSql(sortColumn, sortOrder, approvalStatus, (int) pageable.getOffset(), pageable.getPageSize(), false),
				getSearchParameter(paymentTimingList, sortColumn, sortOrder, approvalStatus, (int) pageable.getOffset(), pageable.getPageSize()),
				 (rs, rowNum) -> {
					 return new IncreaseRemunerationListPreDto(
							 rs.getLong("id"),
							 rs.getLong("subscriber_id"),
							 rs.getLong("offer_id"),
							 rs.getByte("increase_type"),
							 rs.getInt("add_fee"),
							 rs.getString("increase_condition"),
					         rs.getBoolean("increase_flag"),
							 rs.getByte("cast_acknowledgment_flag"),
							 rs.getByte("admin_approval_flag"),
							 rs.getByte("complete_settlement_flag"),
							 rs.getByte("payment_timing"),
							 rs.getTimestamp("created")
							 );
				 });
		List<Long> subscriberIds = preResult.stream().filter(pre -> pre.getSubscriberId() != 0).map(pre -> pre.getSubscriberId()).collect(Collectors.toList());
		List<Long> offerIds = preResult.stream().filter(pre -> pre.getOfferId() != 0).map(pre -> pre.getOfferId()).collect(Collectors.toList());
		List<Subscriber> selectSubscribers = selectSubscriber(subscriberIds);
		List<Offer> selectOffer = selectOffer(offerIds);
		List<IncreaseRemunerationListDto> increaseRemunerationListDtos = preResult.stream().map(pre -> {
			if (pre.getSubscriberId() != 0) {
				Optional<Subscriber> findFirst = selectSubscribers.stream().filter(s -> s.getId().equals(pre.getSubscriberId())).findFirst();
				return new IncreaseRemunerationListDto(
						pre.getId(),
						findFirst.orElse(null),
						null,
						pre.getIncreaseType(),
						pre.getAddFee(),
						pre.getIncreaseCondition(),
						pre.isIncreaseFlag(),
						pre.getCastAcknowledgmentFlag(),
						pre.getAdminApprovalFlag(),
						pre.getCompleteSettlementFlag(),
						pre.getPaymentTiming(),
						pre.getCreated()
						);
			} else {
				Optional<Offer> findFirst = selectOffer.stream().filter(o -> o.getId().equals(pre.getOfferId())).findFirst();
				return new IncreaseRemunerationListDto(
						pre.getId(),
						null,
						findFirst.orElse(null),
						pre.getIncreaseType(),
						pre.getAddFee(),
						pre.getIncreaseCondition(),
						pre.isIncreaseFlag(),
						pre.getCastAcknowledgmentFlag(),
						pre.getAdminApprovalFlag(),
						pre.getCompleteSettlementFlag(),
						pre.getPaymentTiming(),
						pre.getCreated()
						);
			}
		}).collect(Collectors.toList());
		return new PageImpl<>(increaseRemunerationListDtos, pageable, count);
	}
	
	/**
	 * 条件検索SQL作成
	 * @param sortColumn (NullAllowe)
	 * @param sortOrder (NullAllowe)
	 * @param startLimit (NotNull)
	 * @param endLimit (NotNull)
	 * @param isCount (NotNull)
	 */
	private String createSearchSql(
			final String sortColumn,
			final String sortOrder,
			Byte approvalStatus,
			final int startLimit,
			final int endLimit,
			final boolean isCount) {
		StringBuilder sql = new StringBuilder();
		// countクエリーの場合
		if (isCount == true){
			sql.append(SQL_SELECT_COUNT_BASE_START);
		} else {
			sql.append(BASE_SQL);
		}

		if (approvalStatus == null) approvalStatus = 7;
		
		// JOIN
		if (sortColumn == null) {
		  // SORT指定がない場合
		  sql.append(BASE_WHERE_SQL);
		  sql.append(getApproveConditions(approvalStatus)); //Add other conditions
		  sql.append(NOT_TARGET_ORDER_BY_SQL);
		} else if (sortColumn.equals(SORT_COLUM_CAST_NAME_NAME)) {
		  // キャスト名でソート指定されていた場合
		  sql.append(LEFT_JOIN_BY_CAST_SQL);
		  sql.append(BASE_WHERE_SQL);
		  sql.append(getApproveConditions(approvalStatus)); //Add other conditions
		  sql.append(ORDERBY_CAST_NAME_SQL).append(sortOrder);
		} else if (sortColumn.equals(SORT_COLUM_JOBID_ID)) {
		  // JOBID名でソート指定されていた場合
		  sql.append(LEFT_JOIN_BY_JOB_SQL);
		  sql.append(BASE_WHERE_SQL);
		  sql.append(getApproveConditions(approvalStatus)); //Add other conditions
		  sql.append(ORDERBY_JOB_ID_SQL).append(sortOrder);
		} else if (sortColumn.equals(SORT_COLUM_JOBID_NAME)) {
		  // JOB名でソート指定されていた場合
		  sql.append(LEFT_JOIN_BY_JOB_SQL);
		  sql.append(BASE_WHERE_SQL);
		  sql.append(getApproveConditions(approvalStatus)); //Add other conditions
		  sql.append(ORDERBY_JOB_NAME_SQL).append(sortOrder);
		}
		
		// offset limit設定
		if (startLimit > -1 && endLimit > -1){
			sql.append(" LIMIT :startLimit, :endLimit ");
		}
		// countクエリーの場合
		if (isCount == true){
			sql.append(SQL_SELECT_COUNT_BASE_END);
		}
		return sql.toString();
	}

	/**
	 * Get query conditions by showing approval status
	 * @param approvalStatus
	 * @return
	 */
	private String getApproveConditions(Byte approvalStatus) {
		String approveConditions = "";
		switch (approvalStatus) {
			case 0:
				approveConditions = "AND i.admin_approval_flag = 0 ";
				break;
			case 1:
				approveConditions = "AND i.admin_approval_flag = 1 AND i.cast_acknowledgment_flag = 0 ";
				break;
			case 2:
				approveConditions = "AND i.admin_approval_flag = 2 ";
				break;
			case 3:
				approveConditions = "AND i.admin_approval_flag = 1 AND i.cast_acknowledgment_flag = 1 AND i.complete_settlement_flag = 1 ";
				break;
			case 4:
				approveConditions = "AND i.admin_approval_flag = 1 AND i.cast_acknowledgment_flag = 1 AND i.complete_settlement_flag = 0 ";
				break;
			case 5:
				approveConditions = "AND i.admin_approval_flag = 1 AND i.cast_acknowledgment_flag = 2 ";
				break;
			case 6:
				approveConditions = "AND i.admin_approval_flag = 3 ";
				break;
			default:
				break;
		}

		return approveConditions;
	}
	
	/**
	 * 条件検索パラメータ取得
	 * @param paymentTimingList (NotNull)
	 * @param sortColumn (NullAllowe)
	 * @param sortOrder (NullAllowe)
	 * @param startLimit (NotNull)
	 * @param endLimit (NotNull)
	 * @return ImmutableMap (条件検索Builder)
	 */
	private ImmutableMap<String, Object> getSearchParameter(
			final List<Byte> paymentTimingList,
			final String sortColumn,
			final String sortOrder,
			final Byte approvalStatus,
			final int startLimit,
			final int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
		if (!paymentTimingList.isEmpty()) {
			builder.put("timing", paymentTimingList);
		}
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}
		return builder.build();
	}
	
	private List<Subscriber> selectSubscriber(List<Long> subscriberIds) {
		if (subscriberIds.isEmpty()) {
			return new ArrayList<Subscriber>();
		}
		return subscriberRepository.findSubscribersBySubscriberIds(subscriberIds);
	}
	private List<Offer> selectOffer(List<Long> offerIds) {
		if (offerIds.isEmpty()) {
			return new ArrayList<Offer>();
		}
		return offerRepository.findOffersByOfferIds(offerIds);
	}

}
