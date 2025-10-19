package jp.cloudcasting.bijin.common.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.dto.SettlementOrderDetailDto;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.repository.SettlementClientOrderPagingRepository;
import jp.cloudcasting.bijin.portal.dto.SettlementClientOrderDto;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.common.repository.SettlementOrderRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;

@Repository
public class SettlementClientOrderPagingRepositoryImpl implements SettlementClientOrderPagingRepository  {

	@Autowired
	NamedParameterJdbcTemplate jdbcTemplate;

	@Autowired
	JobRepository jobRepository;

	@Autowired
	OfferRepository offerRepository;

	@Autowired
	SettlementOrderRepository settlementOrderRepository;

    @Autowired
    SubscriberRepository subscriberRepository;

	@Autowired
	CciProperties cciProperties;

	@Autowired
	SettlementOrderService settlementOrderService;

	@Override
	public Page<SettlementClientOrderDto> findSettlementClientOrderFilter(Integer settlementType,Integer settlementStatus
			,Long userId,Byte status,Byte accountType,String sortColumn,String sortOrder,Pageable pageable) {
	    Objects.requireNonNull(pageable);
	    boolean isComplete =settlementOrderRepository.numUncompleteSettlement(userId) > 0 ? false : true;
	    List<SettlementClientOrderDto> dtoList = jdbcTemplate.query(
	    		createSettlementClientOrderSql(settlementType,settlementStatus,userId,status,accountType,sortColumn
	    				,sortOrder,false),
	    				getSearchParameter(userId,status,accountType,(int) pageable.getOffset(), pageable.getPageSize()),
	    		(rs,rowNum) -> {
	    			return new SettlementClientOrderDto(
	    					rs.getLong("s.order_id")
							,null
	    					,new JobDto(jobRepository.findById(rs.getLong("s.job_id")).orElse(null))
	    					,null
	    					,cciProperties.isStartCCInvoice(rs.getTimestamp("work_date"))
							? calcInvoiceAmount(rs.getLong("s.order_id"),
												rs.getInt("countCancel"),
												rs.getInt("matchingCommissionCost"),
												rs.getLong("matchingCommissionFreeCount"),
												rs.getInt("overMatchingCommissionCost"),
												rs.getLong("addFeeTotal"),
												rs.getInt("remuneration"),
												rs.getInt("s.count"),
												rs.getTimestamp("s.transaction_datetime"),
												rs.getByte("s.increaseType")
							)
							: rs.getInt("invoiceAmount")
                            ,null
                            ,null
                            ,null
                            ,null
	    					,rs.getInt("s.count") - rs.getInt("countCancel")
                            ,null
                            ,null
	    					,rs.getByte("s.status")
                            ,null
                            ,null
	    					,rs.getByte("s.account_type")
	    					,rs.getByte("s.payment_type")
	    					,rs.getTimestamp("s.transaction_datetime")
	    					,null
	    					,rs.getTimestamp("work_date")
                            ,null
	    					,rs.getByte("reportFlag")
                            ,false
                            ,0
                            ,new Long(0)
                            ,new Integer(0)
                            ,new Integer(0)
                            ,new Integer(0)
                            ,rs.getBoolean("s.add_settlement_flag")
	    					);
	    		}
     	);
	    int count = jdbcTemplate.queryForObject(
	    		  createSettlementClientOrderSql(settlementType,settlementStatus,userId,status,accountType,sortColumn,sortOrder,true)
	    		  		,getSearchParameter(userId,status,accountType,-1,-1)
	    		  		,Integer.class);
		return new PageImpl<SettlementClientOrderDto>(dtoList, pageable, count);
	}

	/**
	 * Get job completion report status.
	 *
	 * @param jobIdListForSubscriber
	 * @param jobIdListForOffer
	 * @return map job id and complete status
	 */
	@Override
	public Map<Long, Boolean> findSettlementCompleteStatus(final List<Long> jobIdListForSubscriber, final List<Long> jobIdListForOffer) {
		return jdbcTemplate.query(
			createSettlementCompleteStatusSql(jobIdListForSubscriber, jobIdListForOffer),
				new ResultSetExtractor<Map>(){
					@Override public Map extractData(ResultSet rs) throws SQLException, DataAccessException {
						Map<Long, Boolean> map = new HashMap<>();
						while(rs.next()){
							map.put(rs.getLong("job_id"),rs.getBoolean("report_complete_flg"));
						}
						return map;
					}
				}
		);
	}

	private String createSettlementClientOrderSql(Integer settlementType,Integer settlementStatus,Long userId
			,Byte status,Byte accountType,String sortColumn,String sortOrder,boolean isCount) {
	    String sql="SELECT ";
	    if(!isCount) {
	    	sql += " s.order_id, "
	    		+ " s.job_id, "
	    		+ " s.offer_id, "
	    		+ " (select count(1)"
				+ "  from job_cancel jc"
				+ "  where jc.order_id = s.order_id"
				+ "    and jc.status = 1"
				+ "    and (jc.type = 0 || jc.type = 1)) as countCancel, "
				+ " s.matching_commission_cost           as matchingCommissionCost, "
				+ " s.matching_commission_free_count     as matchingCommissionFreeCount, "
				+ " s.over_matching_commission_cost      as overMatchingCommissionCost, "
				+ " s.add_fee_total                      as addFeeTotal, "
				+ " s.remuneration                       as remuneration, "
				+ " s.invoice_amount                     as invoiceAmount, "
	    		+ " s.count, "
                + " s.add_settlement_flag, "
	    		+ " s.status, "
	    		+ " s.account_type, "
	    		+ " s.payment_type, "
	    		+ " s.transaction_datetime, "
	    		+ " s.increase_type as increaseType, "
	    		+ " j.work_start_datetime AS work_date, "
	    		+ " j.job_name AS project_name, "
                + " j.report_flag AS reportFlag ";
	    } else {
	    	sql += " COUNT(s.order_id) ";
	    }
	    //必要なテーブルをjoin
	    //j : 決済テーブルに結びついている案件(募集、指名両方を含む)
	    //c : 案件を募集(指名)したクライアント
	    //uu: クライアントに結びついているユーザー
    	sql += "FROM settlement_order s "
    		+ " LEFT JOIN job j ON s.job_id = j.id "
    		+ " LEFT JOIN client c ON j.client_id = c.user_id ";

    	//WHERE条件作成
    	//カード種別がdummyのものを除外、<>はnull(合否確定のもの)も除外されるためnullのものを取得する条件を追加
	    String where = " (credit_company_name<>'dummy' OR credit_company_name IS NULL) ";
        //案件種別条件の追加
	    where += (settlementType != null) ? ((settlementType == 0) ? " AND j.job_type=0" : " AND j.job_type=1") : "";
	    //決済履歴を取得しようとしているクライアントに結びつく決済履歴のみを取得する条件追加
	    if(userId!=null) {
            where += " AND j.client_id=:userID ";
	    }
	    //決済ステータスでソート(合否確定のものも表示するため、未使用になる)
	    //以前はクレジット決済後のものを表示するのに使用
	    if(status!=null) {
	    	where += " AND s.status=:status";
	    }
        //決済方法でソート(合否確定のものも表示するため、未使用になる)
	    //以前は決済方法がカード決済のものを表示するために使用
	    if(accountType!=null) {
	    	where += " AND s.account_type=:accountType";
	    }
	    //キャスト評価による絞りこみ
	    if(settlementStatus!=null) {
	    	switch(settlementStatus) {
	    	case 1:
	    	    //現在時刻が稼働開始日時より小さい(稼働開始前)を取得する。
	    	    where += " AND "
                        + " j.work_start_datetime > now() ";
                break;
	    	case 2:
	    	    //追加決済フラグが0、かつ完了フラグが0
	    		where += " AND "
	    				+ "s.add_settlement_flag = 0 AND j.report_flag = 0 ";
	    		break;
	    	case 3:
                //完了フラグが1
	    		where += " AND j.report_flag = 1 ";
	    		break;
	    	}
	    }
	    sql += " WHERE " + where;
    	if (!isCount){
		    //ソート条件作成
		    String column = (sortColumn!=null) ? sortColumn : "order_id";
		    String order = (sortOrder !=null) ? sortOrder : "DESC";
	    	switch(column) {
		    	case "name":	//案件名
		    		column= " project_name ";
		    		break;
		    	case "stday":	//決済日
		    		column=" s.transaction_datetime ";
		    		break;
		    	case "wkday":	//稼働日
		    		column= " work_date ";
		    		break;
		    	case "cost":	//金額
		    		column=" s.invoice_amount ";
		    		break;
		    	case "status":	//完了報告
		    		column=" reportFlag ";
		    		break;
	    	}
	    	sql += " ORDER BY " + column + " " + order;
    		sql += " LIMIT :startLimit, :endLimit ";
    	}
	    return sql;
	}

	private int calcInvoiceAmount(long orderId,
								   int countCancel,
								   int matchingCommissionCost,
								   long matchingCommissionFreeCount,
								   int overMatchingCommissionCost,
								   long addFeeTotal,
								   int remuneration,
								   int count,
								   Date transactionDatetime,
								   Byte increaseType) {
		List<SettlementOrderDetailDto> orderCancelList = settlementOrderService.getSettlementOrderCancels(orderId);
		long cost;
		long consumptionTaxCostHandled;
		int availablePerson = count - countCancel;
		long countDiscount = Math.min(matchingCommissionFreeCount, availablePerson);
		boolean isCancelAll = count - countCancel == 0;

		if (isCancelAll) {
			overMatchingCommissionCost = 0;
		}

		cost = ((long) remuneration * (count - countCancel)) +
				(matchingCommissionCost * ((count - countCancel) - countDiscount)) +
				addFeeTotal +
				overMatchingCommissionCost +
				calcTotalCancelAmount(orderCancelList, remuneration);
		consumptionTaxCostHandled = (long) Math.floor(cost * getConsumptionTaxValue(transactionDatetime));
		if (increaseType == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
			return (int) cost;
		}
		return (int) (cost + consumptionTaxCostHandled);
	}

	private double getConsumptionTaxValue(Date transactionDatetime) {
		if (transactionDatetime == null) {
			return 0.10;
		}
		LocalDate transactionDatetimeHandled = transactionDatetime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		LocalDate compareDate = LocalDate.of(2019, 8, 30);

		if (transactionDatetimeHandled.isBefore(compareDate)) {
			return 0.08;
		}
		return 0.10;
	}

	private long calcTotalCancelAmount(List<SettlementOrderDetailDto> orderCancelList,
									   int remunerationFirstSettlementOrder) {
		long total = 0;
		int matchingCommissionCost = 0;
		double amountItem = 0;
		for (SettlementOrderDetailDto dto : orderCancelList) {
			if (!dto.isAddSettlementFlag()) {
				if (dto.getMatchingCommissionFreeCount() == 0) {
					matchingCommissionCost = dto.getMatchingCommissionCost();
				}
			} else {
				if (dto.getMatchingCommissionFreeCount() == 0) {
					matchingCommissionCost = dto.getOverMatchingCommissionCost();
				}
			}
			if (dto.getCancelRate() == null) {
				dto.setCancelRate(0);
			}
			amountItem = Math.floor((remunerationFirstSettlementOrder + matchingCommissionCost) * (Double.parseDouble(String.valueOf(dto.getCancelRate())) / 100));
			total += amountItem;
		}
		return total;
	}

	  /**
	   * 条件検索パラメータ取得
	   * @return
	   */
	  private ImmutableMap<String, Object> getSearchParameter(
			  Long userId,
			  Byte status,
			  Byte accountType,
	          int startLimit,
	          int endLimit
	          ) {
	      ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
	      if (userId != null) {
	          builder.put("userID", userId);
	      }
	      if (status != null) {
	          builder.put("status", status);
	      }
	      if (accountType != null) {
	          builder.put("accountType", accountType);
	      }
	      if (startLimit > -1 && endLimit > -1){
	          builder.put("startLimit", startLimit);
	          builder.put("endLimit", endLimit);
	      }
	      return builder.build();
	  }

	/**
	 * Get sql statement get status complete report.
	 *
	 * @param jobIdListForSubscriber
	 * @param jobIdListForOffer
	 * @return sql statement get status complete report
	 */
	private String createSettlementCompleteStatusSql(final List<Long> jobIdListForSubscriber, final List<Long> jobIdListForOffer) {
		String paramsForSubscriber = getJobIdParameter(jobIdListForSubscriber);
		String paramsForOffer = getJobIdParameter(jobIdListForOffer);
		StringBuilder sqlBuilder = new StringBuilder();
		sqlBuilder.append("SELECT ")
			.append(" s.job_id, ")
			.append(" CASE sum(s.count) WHEN sb.pass_num THEN 1 ELSE 0 END as report_complete_flg ")
			.append(" FROM settlement_order s ")
			.append(" LEFT JOIN ( ");

		if (!paramsForSubscriber.isEmpty()){
			sqlBuilder.append(" SELECT job_id, count(sub.id) as pass_num ")
				.append(" FROM subscriber sub")
				.append(" LEFT JOIN job jb ON jb.id = sub.job_id ")
				.append(" WHERE sub.subscriber_status = 2 ")
				.append(" AND sub.job_id IN ( ")
				.append(paramsForSubscriber)
				.append(" ) GROUP BY job_id ");
		}

		if (!paramsForSubscriber.isEmpty() && !paramsForOffer.isEmpty()){
			sqlBuilder.append(" UNION ALL ");
		}

		if (!paramsForOffer.isEmpty()){
			sqlBuilder.append(" SELECT job_id, count(o.id) as pass_num ")
				.append(" FROM offer o")
				.append(" LEFT JOIN job jb ON jb.id = o.job_id ")
				.append(" WHERE o.status IN(8, 9, 10) ")
				.append(" AND o.job_id IN ( ")
				.append(paramsForOffer)
				.append(" ) GROUP BY job_id ");
		}

		sqlBuilder.append(" ) sb ON sb.job_id = s.job_id ")
			.append(" WHERE s.status != 0 ")
			.append(" AND s.job_id IN ( ")
			.append(paramsForSubscriber);

		if(!paramsForSubscriber.isEmpty() && !paramsForOffer.isEmpty()){
			sqlBuilder.append(",");
		}

		sqlBuilder.append(paramsForOffer)
			.append(" ) ")
			.append("GROUP BY s.job_id");
		return sqlBuilder.toString();
	}

	/**
	 * Get list job id as string.
	 * @param jobIds
	 * @return list param as string
	 */
	private String getJobIdParameter(List<Long> jobIds){
	  	if (Objects.isNull(jobIds) || jobIds.isEmpty()){
	  		return "";
	  	}
	  	StringBuilder params = new StringBuilder();
	  	for (Long id : jobIds){
	  		params.append(id);
	  		params.append(",");
	  	}
	  	params.deleteCharAt(params.length() - 1);
	  	return params.toString();
	}
}