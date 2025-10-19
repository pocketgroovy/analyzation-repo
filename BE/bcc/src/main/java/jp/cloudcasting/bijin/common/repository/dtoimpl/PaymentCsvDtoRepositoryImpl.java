package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.repository.PaymentCsvDtoRepository;
import jp.cloudcasting.bijin.portal.dto.csv.PaymentCsvDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.portal.Constants;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
public class PaymentCsvDtoRepositoryImpl implements PaymentCsvDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcTemplate pjdbcTemplate;


    private static final String SQL_INCREASE_REMUNERATION_BASE = "select ir.update_order_id, ir.add_fee "
                                                            + "from increase_remuneration ir "
                                                            + "left join subscriber s on ir.subscriber_id=s.id "
                                                            + "left join offer o on ir.offer_id=o.id "
                                                            + "where update_order_id is not NULL "
                                                            + "  and (ir.subscriber_id = :subscriber_offer_id or ir.offer_id = :subscriber_offer_id);";


    @Override
    public List<PaymentCsvDto> getPaymentCsvList(Byte periodColumn, int periodStartDate, int periodEndDate, int startPosition) {
        List<PaymentCsvDto> dtoList = jdbcTemplate.query(
                createSearchSql(periodColumn,periodStartDate,periodEndDate,startPosition,false),
                getSearchParameter(),
                (rs, rowNum1) -> {
                    return new PaymentCsvDto(
                            rs.getLong("bd.order_id"),
                            jdbcTemplate.query(
                                    SQL_INCREASE_REMUNERATION_BASE,
                                    ImmutableMap.of("subscriber_offer_id", rs.getLong("subscriber_offer_id")),
                                    (rs2, rowNum2) -> {
                                        return new IncreaseRemuneration(
                                                rs2.getLong("update_order_id"),
                                                rs2.getInt("add_fee")
                                        );
                                    }
                            ),
                            rs.getTimestamp("bd.transaction_datetime"),
                            rs.getLong("bd.client_id"),
                            rs.getString("bd.client_name"),
                            rs.getByte("bd.type_id"),
                            rs.getString("bd.alliance_indification_code"),
                            rs.getString("bd.alliance_name"),
                            rs.getString("bd.agency_code"),
                            rs.getString("bd.agency_name"),
                            rs.getString("bd.job_name"),
                            BigIntObfuscator.obfuscateForJobId(rs.getLong("bd.job_id"), rs.getByte("bd.job_type")),
                            rs.getLong("bd.job_id"),
                            rs.getByte("bd.job_type"),
                            rs.getTimestamp("bd.work_end_datetime"),
                            rs.getTimestamp("bd.client_register_datetime"),
                            rs.getTimestamp("bd.cast_register_datetime"),
                            rs.getInt("bd.remuneration"),
                            rs.getString("m.profile_code"),
                            rs.getLong("p.production_id"),
                            rs.getString("p.production_name"),
                            rs.getString("uu.name"),
                            rs.getString("m.last_name"),
                            rs.getString("m.first_name"),
                            rs.getTimestamp("ba.register_datetime"),
                            rs.getString("uu.kana"),
                            rs.getString("m.last_name_kana"),
                            rs.getString("m.first_name_kana"),
                            rs.getTimestamp("uu.created"),
                            Crypto.decrypt(rs.getString("m.zip")),
                            rs.getString("m.address1") != null ? Crypto.decrypt(rs.getString("m.address1")) : "",
                            rs.getString("m.address2") != null ? Crypto.decrypt(rs.getString("m.address2")) : "",
                            rs.getString("ba.bank_name"),
                            rs.getString("ba.branch_name"),
                            Crypto.decrypt(rs.getString("ba.account_number"),rs.getString("ba.encryption_key")),
                            Crypto.decrypt(rs.getString("ba.account_holder_name"),rs.getString("ba.encryption_key")),
                            Crypto.decrypt(rs.getString("ba.account_holder_name_kana"),rs.getString("ba.encryption_key")),
                            rs.getTimestamp("uu.last_login"),
                            rs.getString("ba.remarks") != null ? Crypto.decrypt(rs.getString("ba.remarks"),rs.getString("ba.encryption_key")) : ""
                    );
                });
        return dtoList;
    }

    @Override
    public Integer numPaymentCsv(Byte periodColumn, int periodStartDate, int periodEndDate, int startPosition) {
        Integer count = jdbcTemplate.queryForObject(
                createSearchSql(periodColumn,periodStartDate,periodEndDate,startPosition,true),
                getSearchParameter(),
                Integer.class);
        return count;
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(
            Byte periodColumn,
            int periodStartDate,
            int periodEndDate,
            int startPosition,
            boolean isCount
    ) {
        String sql = "";

        if (isCount){
            sql = "SELECT count(*) ";
        } else {
            sql = "SELECT "
                    + "bd.order_id, bd.transaction_datetime, "
                    + "bd.client_id, bd.client_name, bd.type_id ,bd.agency_code, bd.agency_name, "
                    + "bd.job_name, bd.job_token, bd.job_type, bd.job_id, bd.work_end_datetime, "
                    + "bd.client_register_datetime, bd.cast_register_datetime, bd.remuneration, "
                    + "bd.alliance_indification_code, bd.alliance_name, "
                    + "IFNULL(bd.subscriber_id, bd.offer_id) subscriber_offer_id, "
                    + "m.user_id, m.profile_code, m.last_name, m.first_name, "
                    + "m.last_name_kana, m.first_name_kana, m.zip, m.address1, m.address2, "
                    + "uu.name, uu.kana, uu.last_login, uu.created, "
                    + "p.production_id, p.production_name, "
                    + "ba.encryption_key, ba.bank_name, ba.branch_name, ba.account_number, "
                    + "ba.account_holder_name, ba.account_holder_name_kana, "
                    + "ba.register_datetime, ba.remarks ";
        }

        sql += "from (SELECT so.order_id, so.transaction_datetime, c.user_id client_id, j.client_name, u.type_id, "
                + "IFNULL(a.code, c.agency_code) AS agency_code, "
                + "a.name agency_name, "
                + "u.alliance_indification_code, al.name as alliance_name, "
                + "j.job_name, j.job_token, j.job_type, so.job_id, "
                + "j.work_start_datetime, j.work_end_datetime, "
                + "op.client_register_datetime, op.cast_register_datetime, "
                + "so.remuneration, ss.id subscriber_id, oo.id offer_id, "
                + "IFNULL(ss.model_id, oo.receiver_id) user_id "
                + "FROM settlement_order so "
                + "INNER JOIN job j ON so.job_id = j.id "
                + "INNER JOIN client c ON j.client_id = c.user_id "
                + "INNER JOIN user u ON c.user_id = u.id "
                + "LEFT JOIN alliance al ON u.alliance_id = al.id "
                + "LEFT JOIN ( "
                + "SELECT DISTINCT job_id, MIN(client_register_datetime) AS client_register_datetime , MIN(cast_register_datetime) AS cast_register_datetime "
                + " FROM( "
                + " SELECT IFNULL(s.job_id, o.job_id) AS job_id, "
                + " CASE r.reporter_type WHEN 1 THEN r.register_datetime ELSE null END AS client_register_datetime, "
                + " CASE r.reporter_type WHEN 2 THEN r.register_datetime ELSE null END AS cast_register_datetime "
                + " FROM report r "
                + " LEFT JOIN subscriber s ON r.subscriber_id = s.id "
                + " LEFT JOIN offer o ON r.offer_id = o.id ) oldest_reports "
                + "GROUP BY job_id "
                + ") op ON j.id = op.job_id "
                + "LEFT JOIN agency a ON c.agency_id = a.id "
                + "LEFT JOIN subscriber ss ON ss.job_id = j.id "
                + "LEFT JOIN offer oo ON oo.job_id = j.id "
                + "WHERE (so.credit_company_name IS NULL OR so.credit_company_name NOT LIKE 'dummy') AND so.order_id not in(select update_order_id from increase_remuneration where update_order_id is not NULL) AND (so.status = 0 OR so.status = 1)) bd "
                + "INNER JOIN model m ON m.user_id = bd.user_id "
                + "INNER JOIN user uu ON uu.id = m.user_id "
                + "LEFT JOIN (select id production_id, name production_name from user where user.type_id=3 and user.user_status=1) p ON p.production_id = m.organizer_id "
                + "LEFT JOIN bank_account ba ON ba.model_id = bd.user_id ";

        String columnName = null;
        switch (periodColumn){
            case 0:
                columnName = null;
                break;
            case 1:
                columnName = "bd.transaction_datetime";
                break;
            case 2:
                columnName = "bd.work_start_datetime";
                break;
            default:
                columnName = "bd.work_end_datetime";
                break;
        }

        //期間指定
        String period = " WHERE DATE_FORMAT(" + columnName + ", '%Y%m%d') BETWEEN "+ periodStartDate + " AND " + periodEndDate + " ";

        //Offset
        String offset = " LIMIT 200 OFFSET " + startPosition;

        if(columnName != null){
            sql += period;
        };

        if (!isCount) {
            sql += offset;
        }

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

}
