package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.enums.CancelType;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.SettlementOrderDtoRepository;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.dto.SettlementOrderAdminDto;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import jp.cloudcasting.bijin.v2.model.dto.SettlementOrderDetailDto;
import jp.cloudcasting.bijin.v2.repository.JobCancelRepository;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Created by s-okyu on 2017/08/23.
 */
@Repository
public class SettlementOrderDtoPagingRepositoryImpl implements SettlementOrderDtoRepository{
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;
    @Autowired
    JobRepository jobRepository;

	@Autowired
	JobCancelRepository jobCancelRepository;

	@Autowired
	CciProperties cciProperties;

	@Autowired
	SettlementOrderService settlementOrderService;

    //決済一覧BASE SQL
    private static final String SQL_SELECT_SETTLEMENT_ORDER_LIST_BASE = "SELECT "
			+ " so.order_id, "
			+ " so.job_id, "
			+ " j.client_name, "
			+ " (select count(1)"
			+ "  from job_cancel jc"
			+ "  where jc.order_id = so.order_id"
			+ "    and jc.status = 1"
			+ "    and (jc.type = 0 || jc.type = 1)) as countCancel, "
			+ " so.invoice_amount, "
			+ " so.remuneration, "
			+ " so.consumption_tax_cost, "
			+ " so.sony_payment_cost, "
			+ " so.matching_commission_cost, "
			+ " so.count, "
			+ " so.register_datetime, "
			+ " so.status, "
			+ " so.status_text, "
			+ " so.credit_company_name, "
			+ " so.account_type, "
			+ " so.payment_type, "
			+ " so.transaction_datetime, "
			+ " so.remarks, "
			+ " j.report_flag, "
			+ " so.matching_commission_free_count, "
			+ " so.add_fee_total, "
			+ " so.over_matching_commission_cost, "
			+ " so.add_settlement_flag, "
			+ " u.type_id, "
			+ " c.usage_corporate_abbreviation, "
			+ " c.corporate_abbreviation, "
			+ " a.name, "
			+ " so.increase_type "
			+ "FROM settlement_order so "
			+ " LEFT JOIN job j ON so.job_id = j.id "
			+ " LEFT JOIN client c ON j.client_id = c.user_id "
			+ " LEFT JOIN user u ON c.user_id = u.id "
			+ " LEFT JOIN alliance a ON a.id = u.alliance_id ";

    private static final String SQL_SELECT_SETTLEMENT_ORDER_COUNT_BASE = "SELECT COUNT(1) FROM settlement_order so "
    																		+ " LEFT JOIN job j ON so.job_id = j.id "
    																		+ " LEFT JOIN client c ON j.client_id = c.user_id "
    																		+ " LEFT JOIN user u ON c.user_id = u.id "
    																		+ " LEFT JOIN settlement_cancel sc on so.order_id = sc.order_id "
																			+ " LEFT JOIN alliance a ON a.id = u.alliance_id ";

	private static final String SQL_ADMIN_WHERE_BASE = " WHERE so.job_id IS NOT NULL AND (so.status = 0 OR so.status = 1)";


    @Override
    public Page<SettlementOrderAdminDto> findByList(int pageNumber, int pageSize, Integer settlementType, Integer paymentType, String clientName, String kanaClientName, String jobCode, String castName, String sortColumn, String sortOrder, String jobName, String orderId, String profileCode, Integer startAmount, Integer endAmount, String startDate, String endDate, Byte cancelType){
    	List<SettlementOrderAdminDto> dtoList = new ArrayList<SettlementOrderAdminDto>();
    	Integer count = 0;
		Pageable pageable = new PageRequest(pageNumber, pageSize);
    	dtoList = jdbcTemplate.query(
    			createSql(settlementType, paymentType, clientName, kanaClientName, jobCode, castName, sortColumn, sortOrder, (int) pageable.getOffset(), pageable.getPageSize(), false, jobName, orderId, profileCode, startAmount, endAmount, startDate, endDate, cancelType),
    			getSearchParameter((int) pageable.getOffset(), pageable.getPageSize()),
    			(rs, rowNum1) -> {
					Job job = jobRepository.findById(rs.getLong("so.job_id")).orElse(null);

    				return new SettlementOrderAdminDto(
    						rs.getLong("so.order_id"),
    						rs.getString("j.client_name"),
    						new JobDto(job),
    						null,
    						rs.getInt("so.invoice_amount"),
    						rs.getInt("so.remuneration"),
    						rs.getInt("so.consumption_tax_cost"),
    						rs.getInt("so.sony_payment_cost"),
    						rs.getInt("so.matching_commission_cost"),
							rs.getInt("so.count"),
    						rs.getTimestamp("so.register_datetime"),
    						rs.getByte("so.status"),
    						rs.getString("so.status_text"),
    						rs.getString("so.credit_company_name"),
    						rs.getByte("so.account_type"),
    						rs.getByte("so.payment_type"),
    						rs.getTimestamp("so.transaction_datetime"),
    						rs.getString("so.remarks"),
    						null,
    						rs.getByte("j.report_flag"),
    						rs.getInt("so.matching_commission_free_count"),
                            rs.getLong("so.add_fee_total"),
                            rs.getInt("so.over_matching_commission_cost"),
                            null,
                            null,
                            null,
                            null,
                            rs.getBoolean("so.add_settlement_flag"),
							null,
							rs.getByte("u.type_id"),
							rs.getByte("c.usage_corporate_abbreviation"),
							rs.getString("c.corporate_abbreviation"),
							cciProperties.isStartCCInvoice(job.getWorkStartDatetime()),
							rs.getString("a.name"),
							rs.getInt("countCancel") > 0,
							rs.getByte("increase_type")
    				);
    			});

    	count = jdbcTemplate.queryForObject(
    			createSql(settlementType, paymentType, clientName, kanaClientName, jobCode, castName, sortColumn, sortOrder, -1, -1, true, jobName, orderId, profileCode, startAmount, endAmount, startDate, endDate, cancelType),
    			getSearchParameter(-1,-1),
    			Integer.class);

		return new PageImpl<>(dtoList, pageable, count);
    }

    /**
     * 検索SQL作成
     * @return SQL
     */
    private String createSql(Integer settlementType, Integer paymentType, String clientName, String kanaClientName, String jobCode, String castName, String sortColumn, String sortOrder, int startLimit, int endLimit, boolean isCount, String jobName, String orderId, String profileCode, Integer startAmount, Integer endAmount, String startDate, String endDate, Byte cancelType) {
    	String sql="";
    	//一覧検索か判定しBASE_SQL設定
    	if(!isCount) {
    		sql = SQL_SELECT_SETTLEMENT_ORDER_LIST_BASE;
    	} else {
    		sql = SQL_SELECT_SETTLEMENT_ORDER_COUNT_BASE;
    	}

		if (Objects.nonNull(cancelType)) {
			if (cancelType == CancelType.NORMAL_PAYMENT.getTypeNumber() || cancelType == CancelType.CANCEL_PAYMENT.getTypeNumber()) {
				sql += " LEFT JOIN (SELECT order_id, count(1) as countCancel FROM job_cancel WHERE status = 1 GROUP BY order_id) jc2 ON jc2.order_id = so.order_id ";
			}
		}

		sql += SQL_ADMIN_WHERE_BASE;

    	//キャスト検索の場合JobIdを事前取得
    	List<Long> jobIdList = new ArrayList<Long>();
		if (StringUtils.isNotEmpty(castName)) {
			jobIdList.addAll(jobRepository.findJobIdJoinSubscriber(castName));
			jobIdList.addAll(jobRepository.findJobIdJoinOffer(castName));
		}

		if (StringUtils.isNotEmpty(profileCode)) {
			jobIdList.addAll(jobRepository.findJobIdJoinSubscriberByProfileCode(profileCode));
			jobIdList.addAll(jobRepository.findJobIdJoinOfferByProfileCode(profileCode));
		}

    	//決済種別判定
    	if (paymentType != null && paymentType == 1) {
			sql += " AND so.credit_company_name != 'dummy' ";
		} else if (paymentType != null && paymentType == 2) {
			sql += " AND so.credit_company_name IS NULL AND NOT(so.payment_type = 0 AND so.account_type = 0)";
		} else if (paymentType != null && paymentType == 3) {
            sql += " AND so.credit_company_name IS NULL AND (so.payment_type = 0 AND so.account_type = 0)";
        } else {
			sql += " AND (so.credit_company_name IS NULL OR so.credit_company_name != 'dummy') ";
		}

    	//案件種別判定
		if (settlementType != null && settlementType == 0) {
			sql += " AND j.job_type = 0 ";
		} else if (settlementType != null && settlementType == 1) {
			sql += " AND j.job_type = 1 ";
		}

		//決済ID検索
		if(StringUtils.isNotEmpty(orderId)){
			orderId = orderId.replaceAll("[^0-9]", "").equals("") ? "0" : orderId.replaceAll("[^0-9]", "");
			sql += " AND so.order_id = " + Long.parseLong(orderId) + " ";
		}

		//オファー名検索
		if(StringUtils.isNotEmpty(jobName)){
			sql += " AND j.job_name LIKE '%" + jobName + "%' ";
		}

		//社名検索
		if (StringUtils.isNotEmpty(clientName)) {
			sql += " AND j.client_name LIKE '%" + clientName + "%' ";
		}

		//社名カナ検索
    	if (StringUtils.isNotEmpty(kanaClientName)) {
    		sql += " AND u.kana LIKE '%" + kanaClientName + "%' ";
    	}

		if (jobCode != null && jobCode.equals("0")){
			jobCode = null;
		}

    	//クライアント検索
    	if (StringUtils.isNotEmpty(jobCode)) {
    		sql += " AND so.job_id LIKE '%" + jobCode + "%' ";
    	}

    	//キャスト検索
		if ((StringUtils.isNotEmpty(castName) || StringUtils.isNotEmpty(profileCode)) && jobIdList.size() > 0) {
			for (int i = 0; i < jobIdList.size(); i++) {
				if (i == 0) {
					sql += " AND (so.job_id = " + jobIdList.get(i);
				} else {
					sql += " OR so.job_id = " + jobIdList.get(i);
				}
			}
			sql += " ) ";
		}

		if (Objects.nonNull(startAmount)) {
			sql += " AND so.invoice_amount >= " + startAmount + " ";
		}

		if (Objects.nonNull(endAmount)) {
			sql += " AND so.invoice_amount <= " + endAmount + " ";
		}

		if (StringUtils.isNotBlank(startDate)) {
			sql += " AND so.transaction_datetime >= '" + startDate + "' ";
		}

		if (StringUtils.isNotBlank(endDate)) {
			sql += " AND so.transaction_datetime <= '" + endDate + "' ";
		}

		if (Objects.nonNull(cancelType)) {
			if (cancelType == CancelType.NORMAL_PAYMENT.getTypeNumber()) {
				sql += " AND jc2.countCancel IS NULL ";
			}
			if (cancelType == CancelType.CANCEL_PAYMENT.getTypeNumber()) {
				sql += " AND jc2.countCancel IS NOT NULL ";
			}
		}

		//表示順
    	if (sortColumn != null && sortOrder != null) {
    		switch(sortColumn) {
    			case "name":
    				sql += " ORDER BY j.job_name ";
    				break;
    			case "work":
    				sql += " ORDER BY j.work_start_datetime ";
    				break;
    			case "settlement":
    				sql += " ORDER BY so.transaction_datetime ";
    				break;
    			case "client":
    				sql += " ORDER BY j.client_name ";
    				break;
    		}
    		sql += sortOrder +" ";
    	} else {
    		sql += " ORDER BY so.order_id desc ";
    	}

    	//ページ
		if (startLimit > -1 && endLimit > -1){
			sql += " LIMIT :startLimit, :endLimit ";
		}

    	return sql;
    }

    /**
     * 条件検索パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(int startLimit, int endLimit) {
    	ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

    	if (startLimit > -1 && endLimit > -1){
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }

        return builder.build();
    }
}
