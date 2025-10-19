package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.SettlementOrderCsvDtoRepository;
import jp.cloudcasting.bijin.portal.dto.csv.SettlementOrderCsvDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.portal.Constants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
public class SettlementOrderCsvDtoRepositoryImpl implements SettlementOrderCsvDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;
    
    @Autowired
    private JdbcTemplate pjdbcTemplate;
    
    private Connection conn = null;


	@Override
	public List<SettlementOrderCsvDto> getSettlementOrderCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate, int limit, int offset) {
		List<SettlementOrderCsvDto> dtoList = jdbcTemplate.query(
				createSearchSql(periodColumn, periodStartDate, periodEndDate, limit, offset, true),
				getSearchParameter(),
				(rs, rowNum1) -> {
					return new SettlementOrderCsvDto(
							rs.getLong("order_id"),
							BigIntObfuscator.obfuscateForJobId(rs.getLong("job_id"), rs.getByte("job_type")),
							rs.getLong("job_id"),
							rs.getByte("job_type"),
							rs.getTimestamp("transaction_datetime"),
							rs.getString("agency_code"),
							rs.getLong("user_id"),
							rs.getString("alliance_indification_code"),
							rs.getString("alliance_name"),
							rs.getByte("usage_corporate_abbreviation"),
							rs.getString("corporate_abbreviation"),
							rs.getString("client_name"),
							rs.getString("kana"),
							rs.getByte("tmp.type_id"),
							Crypto.decrypt(rs.getString("tel")),
							rs.getString("zip"),
							rs.getByte("prefecture_id"),
							Crypto.decrypt(rs.getString("address1")),
							Crypto.decrypt(rs.getString("address2")),
							Crypto.decrypt(rs.getString("staff_division")),
							Crypto.decrypt(rs.getString("staff_position")),
							Crypto.decrypt(rs.getString("staff_name")),
							Crypto.decrypt(rs.getString("staff_name_kana")),
							Crypto.decrypt(rs.getString("email")),
							rs.getString("job_name"),
							Constants.ClientSettlement.PAYMENT_TYPE_LIST[rs.getByte("payment_type")],
							rs.getString("credit_company_name"),
							rs.getInt("count") - rs.getInt("countCancel"),
							rs.getInt("remuneration"),
							rs.getInt("matching_commission_cost"),
							rs.getLong("matching_commission_free_count"),
							rs.getInt("consumption_tax_cost"),
							rs.getInt("invoice_amount"),
							rs.getTimestamp("work_start_datetime"),
							rs.getTimestamp("work_end_datetime"),
							rs.getTimestamp("client_register_datetime"),
							rs.getTimestamp("cast_register_datetime"),
							rs.getInt("add_fee_total"),
							rs.getInt("over_matching_commission_cost"),
							rs.getString("consumption_tax"),
							rs.getString("remarks"),
							rs.getString("profile_code"),
							rs.getString("cast_status") != null ? rs.getString("cast_status") : "",
							rs.getByte("add_settlement_flag"),
							rs.getString("url"),
							rs.getTimestamp("created"),
							rs.getString("alliance_subdomain"),
							rs.getObject("status_cancel") != null ? rs.getInt("status_cancel") : null,
							rs.getString("remarkCancel"),
							rs.getByte("typeCancel"),
							DateTimeUtils.toLocalDateTime(rs.getTimestamp("updatedAtCancel")),
							rs.getByte("increase_type"),
							rs.getFloat("service_cast_fee")
					);
				});
		return dtoList;
	}

	@Override
	public Integer getSizeSettlementOrderCsvListAddCast(Byte periodColumn, int periodStartDate, int periodEndDate) {
		return jdbcTemplate.queryForObject(
				createCountSql(periodColumn,periodStartDate,periodEndDate, true),
				getSearchParameter(),
				Integer.class
				);
	}

	@Override
    public List<SettlementOrderCsvDto> getSettlementOrderCsvMfList(Byte periodColumn, int periodStartDate, int periodEndDate) {
        List<SettlementOrderCsvDto> dtoList = jdbcTemplate.query(
                createSearchMfSql(periodColumn,periodStartDate,periodEndDate, true),
                getSearchParameter(),
                (rs, rowNum1) -> {
                    return new SettlementOrderCsvDto(
                            rs.getLong("order_id"),
                            rs.getLong("job_id"),
                            rs.getByte("job_type"),
                            rs.getInt("rz"),
                            rs.getTimestamp("transaction_datetime"),
                            rs.getLong("user_id"),
                            rs.getString("alliance_indification_code"),
                            rs.getString("alliance_name"),
                            rs.getByte("usage_corporate_abbreviation"),
                            rs.getString("corporate_abbreviation"),
                            rs.getString("client_name"),
                            rs.getString("u.kana"),
                            Crypto.decrypt(rs.getString("tel")),
                            rs.getString("zip"),
                            Crypto.decrypt(rs.getString("address1")),
                            Crypto.decrypt(rs.getString("address2")),
                            Crypto.decrypt(rs.getString("staff_division")),
                            Crypto.decrypt(rs.getString("staff_position")),
                            Crypto.decrypt(rs.getString("staff_name")),
                            Crypto.decrypt(rs.getString("staff_name_kana")),
                            Crypto.decrypt(rs.getString("email")),
                            rs.getString("job_name"),
                            rs.getInt("count"),
                            rs.getInt("remuneration"),
                            rs.getInt("matching_commission_cost"),
                            rs.getLong("matching_commission_free_count"),
                            rs.getInt("consumption_tax_cost"),
                            rs.getInt("over_matching_commission_cost"),
                            rs.getString("consumption_tax"),
                            rs.getString("remarks"),
                            rs.getByte("so.add_settlement_flag"),
                            Constants.ClientSettlement.PAYMENT_TYPE_LIST[rs.getByte("payment_type")],
                            rs.getString("alliance_subdomain"),
							rs.getByte("payment_type"),
							rs.getByte("prefectureId"),
							rs.getInt("invoiceAmount"),
							rs.getByte("increaseType")
                    );
                });
        return dtoList;
    }

	/**
     * 条件検索SQL作成
     * @return SQL
     */
	private String createSearchSql(
			Byte periodColumn,
			int periodStartDate,
			int periodEndDate,
			int limit,
			int offset,
			boolean outputFlag
	) {
        String sql_head =  "SELECT order_id, job_token, job_id, job_type, transaction_datetime, agency_code, user_id, usage_corporate_abbreviation, "
                    + "corporate_abbreviation, client_name, kana, url, created, tmp.type_id, tel, zip, prefecture_id, address1, address2, staff_division, staff_position, staff_name, staff_name_kana, alliance_indification_code, alliance_name, alliance_subdomain, "
                    + "email, job_name, payment_type, credit_company_name, count, remuneration, matching_commission_cost, matching_commission_free_count, "
                    + "consumption_tax_cost, invoice_amount, work_start_datetime, work_end_datetime, client_register_datetime, cast_register_datetime, "
                    + "add_fee_total, over_matching_commission_cost, consumption_tax, remarks, increase_type, "
                    + "IFNULL(tmp1.profile_code, tmp2.profile_code) AS profile_code, tmp1.status AS cast_status, add_settlement_flag, status_cancel, remarkCancel, typeCancel, updatedAtCancel, "
                    + "(select count(1) "
                    + "from job_cancel jc "
                    + "where jc.order_id = tmp.order_id "
                    + "  and jc.status = 1 "
                    + "  and (jc.type = 0 || jc.type = 1)) as countCancel, "
					+ "CASE "
					+ "		WHEN job_type = 1 THEN ( "
					+ "			SELECT o.service_cast_fee "
					+ "			FROM offer o "
					+ "			WHERE o.job_id = tmp.job_id "
					+ "			LIMIT 1 ) "
					+ "		ELSE ( "
					+ "			select j.service_cast_fee "
					+ "			from job j "
					+ "			where j.id = tmp.job_id ) "
					+ "END AS service_cast_fee "
                    + "FROM ( ";

        String sql =  " SELECT so.order_id, "
            		+ "j.job_token, "
            		+ "so.job_id, "
            		+ "j.job_type, " 
            		+ "so.transaction_datetime, " 
            		+ "IFNULL(a.code, c.agency_code) AS agency_code, "
            		+ "c.user_id, " 
            		+ "c.usage_corporate_abbreviation, " 
            		+ "c.corporate_abbreviation, " 
            		+ "j.client_name, " 
            		+ "u.kana, " 
            		+ "u.alliance_indification_code, "
            		+ "al.name AS alliance_name, "
            		+ "al.subdomain AS alliance_subdomain, "
            		+ "c.tel, "
            		+ "c.zip, " 
            		+ "c.prefecture_id, " 
            		+ "c.address1, " 
            		+ "c.address2, " 
            		+ "c.staff_division, " 
            		+ "c.staff_position, "
            		+ "c.staff_name, "
            		+ "c.staff_name_kana, " 
            		+ "u.email,"
            		+ "u.created, "
            		+ "u.type_id, "
            		+ "c.url, "
            		+ "j.job_name, " 
            		+ "so.payment_type, " 
            		+ "so.credit_company_name, " 
            		+ "so.count, " 
            		+ "so.remuneration, " 
            		+ "so.matching_commission_cost, " 
            		+ "so.matching_commission_free_count, " 
            		+ "so.consumption_tax_cost, "
            		+ "so.invoice_amount, " 
            		+ "j.work_start_datetime, " 
            		+ "j.work_end_datetime, " 
            		+ "op.client_register_datetime, " 
            		+ "op.cast_register_datetime, "
            		+ "so.add_fee_total, "
            		+ "so.over_matching_commission_cost, "
            		+ "sc.consumption_tax, "
            		+ "so.remarks, "
            		+ "so.add_settlement_flag, "
            		+ "so.increase_type ";

        //必要なテーブルをjoin
        sql += "FROM settlement_order so "
                + " INNER JOIN job j ON so.job_id = j.id "
                + " INNER JOIN client c ON j.client_id = c.user_id "
                + " INNER JOIN user u ON c.user_id = u.id "
                + " LEFT JOIN alliance al ON u.alliance_id = al.id "
                + "  LEFT JOIN ( SELECT DISTINCT job_id, MIN(client_register_datetime) AS client_register_datetime , MIN(cast_register_datetime) AS cast_register_datetime "
                + " FROM( "
                + " SELECT IFNULL(s.job_id, o.job_id) AS job_id, CASE r.reporter_type WHEN 1 THEN r.register_datetime ELSE null END AS client_register_datetime, CASE r.reporter_type WHEN 2 THEN r.register_datetime ELSE null END AS cast_register_datetime "
                + " FROM report r LEFT JOIN subscriber s ON r.subscriber_id = s.id LEFT JOIN offer o ON r.offer_id = o.id "
                + " ) oldest_reports GROUP BY job_id ) op ON j.id = op.job_id "
                + " LEFT JOIN agency a ON c.agency_id = a.id, "
                + " settlement_config sc ";

        //WHERE条件作成
        String where = " WHERE (so.credit_company_name IS NULL OR so.credit_company_name NOT LIKE 'dummy') AND sc.id = (SELECT max(sc.id) FROM settlement_config sc ) AND (so.status = 0 OR so.status = 1)";

        sql += where;

        String columnName = null;
        switch (periodColumn){
        case 0:
        	columnName = null;
        	break;
		case 1:
			columnName = "so.transaction_datetime";
			break;
		case 2:
			columnName = "j.work_start_datetime";
			break;
		default:
			columnName = "j.work_end_datetime";	
			break;
		}
        
        
        //期間指定
        String period = " AND DATE_FORMAT(" + columnName + ", '%Y%m%d') BETWEEN "+ periodStartDate + " AND " + periodEndDate + " ";
        

        if(columnName != null){
        	sql += period;
        };

		// プロフィールコード取得
		String joint_info = ") tmp "
				+ " LEFT JOIN ((select settlement_order_id, model_id, profile_code, subscriber_status AS status FROM subscriber where settlement_order_id IS NOT NULL) "
				+ " UNION ALL "
				+ " (select offer.settlement_order_id AS settlement_order_id, mo.user_id as model_id, mo.profile_code, offer.status AS status FROM offer INNER JOIN model mo ON offer.receiver_id = mo.user_id where offer.settlement_order_id IS NOT NULL) ORDER BY settlement_order_id) tmp1 "
				+ " ON tmp1.settlement_order_id = tmp.order_id "
				+ " LEFT JOIN ("
				+ " select zo.update_order_id update_order_id, model.profile_code profile_code, zo.model_id from ( "
				+ " select ir.update_order_id, IFNULL(subsc.model_id, offer.receiver_id) model_id FROM increase_remuneration ir LEFT JOIN subscriber subsc ON ir.subscriber_id = subsc.id LEFT JOIN offer offer ON ir.offer_id = offer.id WHERE update_order_id is not NULL) zo "
				+ " INNER JOIN model model on model.user_id = zo.model_id "
				+ " ) tmp2 ON tmp2.update_order_id = tmp.order_id ";

		// get the latest cancel record (job_cancel) of the order (settlement_order and increase_remuneration)
		String joinCancel = "LEFT JOIN (SELECT jc.job_id jobId, jc.model_id modelId, jc.order_id orderId, jc.status status_cancel, jc.order_type, jc.remarks remarkCancel, jc.type typeCancel, jc.updated_at updatedAtCancel\n" +
				"                    FROM job_cancel jc\n" +
				"                             JOIN (SELECT MAX(jc.id) id, order_id\n" +
				"                                   FROM job_cancel jc\n" +
				"                                   GROUP BY jc.job_id, jc.model_id, jc.order_id, jc.order_type) jc2\n" +
				"                                  ON jc.id = jc2.id) jcs ON jcs.jobId = tmp.job_id AND jcs.orderId = tmp.order_id \n" +
				"                                  AND case when jcs.order_type = 0 AND jcs.modelId = tmp1.model_id THEN 1\n" +
				"                                  \t\t   when jcs.order_type = 1 AND jcs.modelId = tmp2.model_id THEN 1 END";

		String positionValue = " LIMIT "+ limit + " OFFSET " + offset;
		if (outputFlag) {
			sql = sql_head + sql + joint_info + joinCancel + positionValue;
		}

		return sql;
    }

	/**
	 * Create sql that count record
	 * @param periodColumn
	 * @param periodStartDate
	 * @param periodEndDate
	 * @param outputFlag
	 * @return
	 */
	private String createCountSql(
			Byte periodColumn,
			int periodStartDate,
			int periodEndDate,
			boolean outputFlag
	) {
		String sql_head =  "select count(1) FROM ( ";

		String sql =  " SELECT so.order_id, "
				+ "j.job_token, "
				+ "so.job_id, "
				+ "j.job_type, "
				+ "so.transaction_datetime, "
				+ "IFNULL(a.code, c.agency_code) AS agency_code, "
				+ "c.user_id, "
				+ "c.usage_corporate_abbreviation, "
				+ "c.corporate_abbreviation, "
				+ "j.client_name, "
				+ "u.kana, "
				+ "u.alliance_indification_code, "
				+ "al.name AS alliance_name, "
				+ "al.subdomain AS alliance_subdomain, "
				+ "c.tel, "
				+ "c.zip, "
				+ "c.prefecture_id, "
				+ "c.address1, "
				+ "c.address2, "
				+ "c.staff_division, "
				+ "c.staff_position, "
				+ "c.staff_name, "
				+ "c.staff_name_kana, "
				+ "u.email,"
				+ "u.created, "
				+ "u.type_id, "
				+ "c.url, "
				+ "j.job_name, "
				+ "so.payment_type, "
				+ "so.credit_company_name, "
				+ "so.count, "
				+ "so.remuneration, "
				+ "so.matching_commission_cost, "
				+ "so.matching_commission_free_count, "
				+ "so.consumption_tax_cost, "
				+ "so.invoice_amount, "
				+ "j.work_start_datetime, "
				+ "j.work_end_datetime, "
				+ "op.client_register_datetime, "
				+ "op.cast_register_datetime, "
				+ "so.add_fee_total, "
				+ "so.over_matching_commission_cost, "
				+ "sc.consumption_tax, "
				+ "so.remarks, "
				+ "so.add_settlement_flag ";

		//必要なテーブルをjoin
		sql += "FROM settlement_order so "
				+ " INNER JOIN job j ON so.job_id = j.id "
				+ " INNER JOIN client c ON j.client_id = c.user_id "
				+ " INNER JOIN user u ON c.user_id = u.id "
				+ " LEFT JOIN alliance al ON u.alliance_id = al.id "
				+ "  LEFT JOIN ( SELECT DISTINCT job_id, MIN(client_register_datetime) AS client_register_datetime , MIN(cast_register_datetime) AS cast_register_datetime "
				+ " FROM( "
				+ " SELECT IFNULL(s.job_id, o.job_id) AS job_id, CASE r.reporter_type WHEN 1 THEN r.register_datetime ELSE null END AS client_register_datetime, CASE r.reporter_type WHEN 2 THEN r.register_datetime ELSE null END AS cast_register_datetime "
				+ " FROM report r LEFT JOIN subscriber s ON r.subscriber_id = s.id LEFT JOIN offer o ON r.offer_id = o.id "
				+ " ) oldest_reports GROUP BY job_id ) op ON j.id = op.job_id "
				+ " LEFT JOIN agency a ON c.agency_id = a.id, "
				+ " settlement_config sc ";

		//WHERE条件作成
		String where = " WHERE (so.credit_company_name IS NULL OR so.credit_company_name NOT LIKE 'dummy') AND sc.id = (SELECT max(sc.id) FROM settlement_config sc ) AND (so.status = 0 OR so.status = 1)";

		sql += where;

		String columnName = null;
		switch (periodColumn){
			case 0:
				columnName = null;
				break;
			case 1:
				columnName = "so.transaction_datetime";
				break;
			case 2:
				columnName = "j.work_start_datetime";
				break;
			default:
				columnName = "j.work_end_datetime";
				break;
		}


		//期間指定
		String period = " AND DATE_FORMAT(" + columnName + ", '%Y%m%d') BETWEEN "+ periodStartDate + " AND " + periodEndDate + " ";


		if(columnName != null){
			sql += period;
		};

		// プロフィールコード取得
		String joint_info = ") tmp "
				+ " LEFT JOIN ((select settlement_order_id, profile_code, subscriber_status AS status FROM subscriber where settlement_order_id IS NOT NULL) "
				+ " UNION ALL "
				+ " (select offer.settlement_order_id AS settlement_order_id, mo.profile_code, offer.status AS status FROM offer INNER JOIN model mo ON offer.receiver_id = mo.user_id where offer.settlement_order_id IS NOT NULL) ORDER BY settlement_order_id) tmp1 "
				+ " ON tmp1.settlement_order_id = tmp.order_id "
				+ " LEFT JOIN ("
				+ " select zo.update_order_id update_order_id, model.profile_code profile_code from ( "
				+ " select ir.update_order_id, IFNULL(subsc.model_id, offer.receiver_id) model_id FROM increase_remuneration ir LEFT JOIN subscriber subsc ON ir.subscriber_id = subsc.id LEFT JOIN offer offer ON ir.offer_id = offer.id WHERE update_order_id is not NULL) zo "
				+ " INNER JOIN model model on model.user_id = zo.model_id "
				+ " ) tmp2 ON tmp2.update_order_id = tmp.order_id ";

		if (outputFlag) {
			sql = sql_head + sql + joint_info;
		}

		return sql;
	}


    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchMfSql(
            Byte periodColumn,
            int periodStartDate,
            int periodEndDate,
            boolean outputFlag
    ) {

        // 条件設定の有無
        String columnName = null;
        String numberingColumn = null;
        switch (periodColumn){
            case 0:
                columnName = null;
                numberingColumn = null;
                break;
            case 1:
                columnName = "so.transaction_datetime";
                numberingColumn = "sto.transaction_datetime";
                break;
            case 2:
                columnName = "j.work_start_datetime";
                numberingColumn = "job.work_start_datetime";
                break;
            default:
                columnName = "j.work_end_datetime";
                numberingColumn = "job.work_end_datetime";
                break;
        }

        // SQL
        String sql = "SELECT so.order_id, "
                + "so.job_id, "
                + "j.job_type, "
                + "A.rz, "
                + "so.transaction_datetime, "
                + "c.user_id, "
                + "c.usage_corporate_abbreviation, "
                + "c.corporate_abbreviation, "
                + "j.client_name, "
                + "u.kana, "
                + "c.tel, "
                + "c.zip, "
                + "c.address1, "
                + "c.address2, "
                + "c.staff_division, "
                + "c.staff_position, "
                + "c.staff_name, "
                + "c.staff_name_kana, "
                + "u.email, "
                + "u.alliance_indification_code, "
                + "al.name AS alliance_name, "
                + "al.subdomain AS alliance_subdomain, "
                + "j.job_name, "
                + "so.count, "
                + "so.remuneration, "
                + "so.matching_commission_cost, "
                + "so.matching_commission_free_count, "
                + "so.consumption_tax_cost, "
                + "so.over_matching_commission_cost, "
                + "sc.consumption_tax, "
                + "so.remarks, "
                + "so.add_settlement_flag, "
                + "so.payment_type as payment_type, "
                + "c.prefecture_id as prefectureId, "
                + "so.invoice_amount as invoiceAmount, "
                + "so.increase_type as increaseType "
                + "FROM settlement_order so "
                + " INNER JOIN job j ON so.job_id = j.id "
                + " INNER JOIN ( "
                + " select sto.job_id, @row_num := IF(@prev=concat_ws('',sto.job_id),@row_num+1,1) as rz, @prev := concat_ws('',sto.job_id) as prev, sto.order_id "
                + " from settlement_order sto inner join job job ON job.id = sto.job_id, (select @row_num := 1) x, (select @prev := '') y ";

        if(numberingColumn != null) {
            sql += " where date_format(" + numberingColumn + ",'%Y%m%d') BETWEEN " + periodStartDate + " AND " + periodEndDate;
        }
        sql += " order by sto.job_id, sto.transaction_datetime) A ON so.order_id = A.order_id "
            + " INNER JOIN client c ON j.client_id = c.user_id "
            + " INNER JOIN user u ON c.user_id = u.id "
            + " LEFT JOIN alliance al ON u.alliance_id = al.id , settlement_config sc ";

        //WHERE条件
        String where = " WHERE (so.credit_company_name IS NULL OR so.credit_company_name NOT LIKE 'dummy') AND sc.id = (SELECT max(sc.id) FROM settlement_config sc ) AND (so.status = 0 OR so.status = 1)";
        sql += where;

        //期間指定
        String period = " AND DATE_FORMAT(" + columnName + ", '%Y%m%d') BETWEEN "+ periodStartDate + " AND " + periodEndDate + " ";
        if(columnName != null) sql += period;

        sql += " ORDER BY so.job_id ";

        return sql;
    }


        /**
         * 条件パラメータ取得
         * @return
         */
    private ImmutableMap<String, Object> getSearchParameter(
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }

    @Override
    public List<SettlementOrderCsvDto> getSettlementOrderCsvAlliance(int alliance_id) {
        List<SettlementOrderCsvDto> dtoList = jdbcTemplate.query(
                createSearchAllianceSql(alliance_id),
                getSearchParameter(),
                (rs, rowNum1) -> {
                    return new SettlementOrderCsvDto(
                            rs.getLong("order_id"),
                            rs.getLong("job_id"),
                            rs.getByte("job_type"),
                            rs.getInt("rz"),
                            rs.getTimestamp("transaction_datetime"),
                            rs.getLong("user_id"),
                            rs.getString("alliance_indification_code"),
                            rs.getString("alliance_name"),
                            rs.getByte("usage_corporate_abbreviation"),
                            rs.getString("corporate_abbreviation"),
                            rs.getString("client_name"),
                            rs.getString("u.kana"),
                            Crypto.decrypt(rs.getString("tel")),
                            rs.getString("zip"),
                            Crypto.decrypt(rs.getString("address1")),
                            Crypto.decrypt(rs.getString("address2")),
                            Crypto.decrypt(rs.getString("staff_division")),
                            Crypto.decrypt(rs.getString("staff_position")),
                            Crypto.decrypt(rs.getString("staff_name")),
                            Crypto.decrypt(rs.getString("staff_name_kana")),
                            Crypto.decrypt(rs.getString("email")),
                            rs.getString("job_name"),
                            rs.getInt("count"),
                            rs.getInt("remuneration"),
                            rs.getInt("matching_commission_cost"),
                            rs.getLong("matching_commission_free_count"),
                            rs.getInt("consumption_tax_cost"),
                            rs.getInt("over_matching_commission_cost"),
                            rs.getString("consumption_tax"),
                            rs.getString("remarks"),
                            rs.getByte("so.add_settlement_flag"),
                            Constants.ClientSettlement.PAYMENT_TYPE_LIST[rs.getByte("payment_type")],
                            rs.getString("alliance_subdomain"),
							null,
							null,
							null,
                            rs.getByte("so.increase_type")
                    );
                });
        return dtoList;
    }
     /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchAllianceSql( int alliance_id) {
        // SQL
        String sql = "SELECT so.order_id, "
                + "so.job_id, "
                + "j.job_type, "
                + "A.rz, "
                + "so.transaction_datetime, "
                + "c.user_id, "
                + "c.usage_corporate_abbreviation, "
                + "c.corporate_abbreviation, "
                + "j.client_name, "
                + "u.kana, "
                + "c.tel, "
                + "c.zip, "
                + "c.address1, "
                + "c.address2, "
                + "c.staff_division, "
                + "c.staff_position, "
                + "c.staff_name, "
                + "c.staff_name_kana, "
                + "u.email, "
                + "u.alliance_indification_code, "
                + "al.name AS alliance_name, "
                + "al.subdomain AS alliance_subdomain, "
                + "j.job_name, "
                + "so.count, "
                + "so.remuneration, "
                + "so.matching_commission_cost, "
                + "so.matching_commission_free_count, "
                + "so.consumption_tax_cost, "
                + "so.over_matching_commission_cost, "
                + "sc.consumption_tax, "
                + "so.remarks, "
                + "so.add_settlement_flag, "
                + "so.increase_type "
                + "FROM settlement_order so "
                + " INNER JOIN job j ON so.job_id = j.id "
                + " INNER JOIN ( "
                + " select sto.job_id, @row_num := IF(@prev=concat_ws('',sto.job_id),@row_num+1,1) as rz, @prev := concat_ws('',sto.job_id) as prev, sto.order_id "
                + " from settlement_order sto inner join job job ON job.id = sto.job_id, (select @row_num := 1) x, (select @prev := '') y "
                + " order by sto.job_id, sto.transaction_datetime) A ON so.order_id = A.order_id "
                + " INNER JOIN client c ON j.client_id = c.user_id "
                + " INNER JOIN user u ON c.user_id = u.id "
                + " LEFT JOIN alliance al ON u.alliance_id = al.id , settlement_config sc ";

        //WHERE条件
        String where = " WHERE u.alliance_id =" + alliance_id + " and (so.credit_company_name IS NULL OR so.credit_company_name NOT LIKE 'dummy') AND sc.id = (SELECT max(sc.id) FROM settlement_config sc ) AND (so.status = 0 OR so.status = 1)";
        sql += where;

        //ソート
        sql += " ORDER BY so.transaction_datetime, so.job_id ";

        return sql;
    }

}
