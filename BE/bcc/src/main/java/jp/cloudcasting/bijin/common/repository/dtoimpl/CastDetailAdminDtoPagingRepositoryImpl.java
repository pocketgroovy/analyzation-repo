package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.enums.dateSearchType.DateSearchType;
import jp.cloudcasting.bijin.common.repository.CastDetailAdminDtoRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.portal.dto.CastDetailAdminDto;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastDetailSearchForm;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.repository.JobCancelRepository;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class CastDetailAdminDtoPagingRepositoryImpl implements CastDetailAdminDtoRepository {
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

    private final StringBuilder sqlSelectSettlementOrderListBase = new StringBuilder("(SELECT " +
            "m.user_id," +
            "u.name," +
            "m.last_name," +
            "m.first_name," +
            "m.profile_code, " +
            "op.operation_start_datetime," +
            "op.operation_end_datetime," +
            "j.work_start_datetime," +
            "j.work_end_datetime," +
            "so.order_id," +
            "so.job_id," +
            "j.job_name," +
            "j.job_type," +
            "u2.type_id," +
            "(select count(1)" +
            "from job_cancel jc " +
            "where jc.order_id = so.order_id " +
            " and jc.status = 1 " +
            " and jc.model_id = o.receiver_id " +
            " and (jc.type = 0 || jc.type = 1)) as count_cancel, " +
            "so.invoice_amount, " +
            "so.remuneration, " +
            "so.consumption_tax_cost, " +
            "so.matching_commission_cost,  " +
            "so.count, " +
            "so.register_datetime, " +
            "so.status, " +
            "so.status_text, " +
            "so.credit_company_name, " +
            "so.account_type, " +
            "so.payment_type, " +
            "so.transaction_datetime, " +
            "so.matching_commission_free_count, " +
            "so.add_fee_total, " +
            "so.over_matching_commission_cost, " +
            "so.add_settlement_flag " +
            "FROM settlement_order so " +
            "JOIN job j ON so.job_id = j.id " +
            "JOIN offer o ON o.settlement_order_id = so.order_id " +
            "LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = o.receiver_id) " +
            "JOIN model m ON m.user_id = o.receiver_id " +
            "JOIN user u ON u.id = o.receiver_id " +
            "JOIN user u2 ON j.client_id = u2.id " +
            "%s) " +
            "UNION ALL " +
            "(SELECT  " +
            "m.user_id, " +
            "u.name, " +
            "m.last_name, " +
            "m.first_name, " +
            "m.profile_code, " +
            "op.operation_start_datetime," +
            "op.operation_end_datetime," +
            "j.work_start_datetime," +
            "j.work_end_datetime," +
            "so.order_id, " +
            "so.job_id, " +
            "j.job_name, " +
            "j.job_type, " +
            "u2.type_id," +
            "(select count(1) " +
            "from job_cancel jc " +
            "where jc.order_id = so.order_id " +
            " and jc.status = 1 " +
            " and jc.model_id = s.model_id " +
            " and (jc.type = 0 || jc.type = 1)) as count_cancel, " +
            "so.invoice_amount, " +
            "so.remuneration, " +
            "so.consumption_tax_cost, " +
            "so.matching_commission_cost, " +
            "so.count, " +
            "so.register_datetime, " +
            "so.status, " +
            "so.status_text, " +
            "so.credit_company_name, " +
            "so.account_type, " +
            "so.payment_type, " +
            "so.transaction_datetime, " +
            "so.matching_commission_free_count, " +
            "so.add_fee_total, " +
            "so.over_matching_commission_cost, " +
            "so.add_settlement_flag " +
            "FROM settlement_order so " +
            "JOIN job j ON so.job_id = j.id " +
            "JOIN subscriber s ON s.settlement_order_id = so.order_id " +
            "LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = s.model_id) " +
            "JOIN model m ON m.user_id = s.model_id " +
            "JOIN user u ON u.id = s.model_id " +
            "JOIN user u2 ON j.client_id = u2.id " +
            "%s)" +
            "UNION ALL " +
            "(SELECT  " +
            "m.user_id, " +
            "u.name, " +
            "m.last_name, " +
            "m.first_name, " +
            "m.profile_code, " +
            "op.operation_start_datetime," +
            "op.operation_end_datetime," +
            "j.work_start_datetime," +
            "j.work_end_datetime," +
            "so.order_id, " +
            "so.job_id, " +
            "j.job_name, " +
            "j.job_type, " +
            "u2.type_id," +
            "(select count(1) " +
            "from job_cancel jc " +
            "where jc.order_id = so.order_id " +
            " and jc.status = 1 " +
            " and jc.model_id = s.model_id " +
            " and (jc.type = 0 || jc.type = 1)) as count_cancel, " +
            "so.invoice_amount, " +
            "so.remuneration, " +
            "so.consumption_tax_cost, " +
            "so.matching_commission_cost, " +
            "so.count, " +
            "so.register_datetime, " +
            "so.status, " +
            "so.status_text, " +
            "so.credit_company_name, " +
            "so.account_type, " +
            "so.payment_type, " +
            "so.transaction_datetime, " +
            "so.matching_commission_free_count, " +
            "so.add_fee_total, " +
            "so.over_matching_commission_cost, " +
            "so.add_settlement_flag " +
            "FROM settlement_order so " +
            "JOIN job j ON so.job_id = j.id " +
            "JOIN increase_remuneration ic ON ic.update_order_id = so.order_id " +
            "JOIN subscriber s ON ic.subscriber_id = s.id " +
            "LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = s.model_id) " +
            "JOIN model m ON m.user_id = s.model_id " +
            "JOIN user u ON u.id = s.model_id " +
            "JOIN user u2 ON j.client_id = u2.id " +
            "%s)" +
            "UNION ALL " +
            "(SELECT  " +
            "m.user_id, " +
            "u.name, " +
            "m.last_name, " +
            "m.first_name, " +
            "m.profile_code, " +
            "op.operation_start_datetime," +
            "op.operation_end_datetime," +
            "j.work_start_datetime," +
            "j.work_end_datetime," +
            "so.order_id, " +
            "so.job_id, " +
            "j.job_name, " +
            "j.job_type, " +
            "u2.type_id," +
            "(select count(1) " +
            "from job_cancel jc " +
            "where jc.order_id = so.order_id " +
            " and jc.status = 1 " +
            " and jc.model_id = o.receiver_id " +
            " and (jc.type = 0 || jc.type = 1)) as count_cancel, " +
            "so.invoice_amount, " +
            "so.remuneration, " +
            "so.consumption_tax_cost, " +
            "so.matching_commission_cost, " +
            "so.count, " +
            "so.register_datetime, " +
            "so.status, " +
            "so.status_text, " +
            "so.credit_company_name, " +
            "so.account_type, " +
            "so.payment_type, " +
            "so.transaction_datetime, " +
            "so.matching_commission_free_count, " +
            "so.add_fee_total, " +
            "so.over_matching_commission_cost, " +
            "so.add_settlement_flag " +
            "FROM settlement_order so " +
            "INNER JOIN job j ON so.job_id = j.id " +
            "INNER JOIN increase_remuneration ic ON ic.update_order_id = so.order_id " +
            "INNER JOIN offer o ON ic.offer_id = o.id " +
            "LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = o.receiver_id) " +
            "INNER JOIN model m ON m.user_id = o.receiver_id " +
            "INNER JOIN user u ON u.id = o.receiver_id " +
            "INNER JOIN user u2 ON j.client_id = u2.id " +
            "%s)");

    private final StringBuilder sqlSelectBySubscriberCountBase = new StringBuilder("select count(1) FROM subscriber s "
            + " INNER JOIN settlement_order so ON s.settlement_order_id = so.order_id"
            + " INNER JOIN job j ON so.job_id = j.id "
            + " LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = s.model_id) "
            + " INNER JOIN model m ON m.user_id = s.model_id "
            + " INNER JOIN user u ON u.id = s.model_id "
            + "%s");

    private final StringBuilder sqlSelectByOfferCountBase = new StringBuilder("select count(1) FROM offer o "
            + " INNER JOIN settlement_order so ON o.settlement_order_id = so.order_id"
            + " INNER JOIN job j ON so.job_id = j.id "
            + " LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = o.receiver_id) "
            + " INNER JOIN model m ON m.user_id = o.receiver_id "
            + " INNER JOIN user u ON u.id = o.receiver_id "
            + "%s");

    private final StringBuilder sqlSelectBySubscriberIncreaseCountBase = new StringBuilder("select count(1) FROM settlement_order so "
            + " INNER JOIN job j ON so.job_id = j.id "
            + " INNER JOIN increase_remuneration ic ON ic.update_order_id = so.order_id "
            + " INNER JOIN subscriber s ON s.id = ic.subscriber_id "
            + " LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = s.model_id) "
            + " INNER JOIN model m ON m.user_id = s.model_id "
            + " INNER JOIN user u ON u.id = s.model_id "
            + "%s");

    private final StringBuilder sqlSelectByOfferIncreaseCountBase = new StringBuilder("select count(1) FROM settlement_order so "
            + " INNER JOIN job j ON so.job_id = j.id "
            + " INNER JOIN increase_remuneration ic ON ic.update_order_id = so.order_id"
            + " INNER JOIN offer o ON o.id = ic.offer_id "
            + " LEFT JOIN operation_detail op ON (op.job_id = so.job_id AND op.cast_id = o.receiver_id) "
            + " INNER JOIN model m ON m.user_id = o.receiver_id "
            + " INNER JOIN user u ON u.id = o.receiver_id "
            + "%s");

    private static final String SQL_ADMIN_WHERE_BASE = " WHERE so.job_id IS NOT NULL AND (so.status = 0 OR so.status = 1) ";


    @Override
    public Page<CastDetailAdminDto> findByList(int pageNumber, int pageSize, AdminCastDetailSearchForm form) {
        List<CastDetailAdminDto> dtoList;
        Pageable pageable = new PageRequest(pageNumber, pageSize);
        dtoList = jdbcTemplate.query(
                createSql(form, false, false, false),
                makeSelectParameter(pageSize, (int) pageable.getOffset(), form, false),
                (rs, rowNum1) -> new CastDetailAdminDto(
                        rs.getLong("user_id"),
                        rs.getString("name"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        rs.getString("profile_code"),
                        rs.getTimestamp("operation_start_datetime"),
                        rs.getTimestamp("operation_end_datetime"),
                        rs.getTimestamp("work_start_datetime"),
                        rs.getTimestamp("work_end_datetime"),
                        rs.getLong("order_id"),
                        rs.getLong("job_id"),
                        rs.getString("job_name"),
                        rs.getByte("job_type"),
                        BigIntObfuscator.obfuscateForJobId(rs.getLong("job_id"), rs.getByte("job_type")),
                        rs.getByte("type_id"),
                        rs.getInt("count_cancel"),
                        rs.getTimestamp("transaction_datetime"),
                        rs.getInt("invoice_amount"),
                        rs.getInt("remuneration"),
                        rs.getInt("consumption_tax_cost"),
                        rs.getInt("matching_commission_cost"),
                        rs.getInt("count"),
                        rs.getInt("matching_commission_free_count"),
                        rs.getLong("add_fee_total"),
                        rs.getInt("over_matching_commission_cost"),
                        rs.getByte("add_settlement_flag"),
                        Objects.isNull(rs.getTimestamp("operation_start_datetime")) ? cciProperties.isStartCCInvoice(rs.getTimestamp("work_start_datetime")) : cciProperties.isStartCCInvoice(rs.getTimestamp("operation_start_datetime")),
                        rs.getInt("count_cancel") > 0
                ));

        Integer countBySubscriber = jdbcTemplate.queryForObject(
                createSql(form, true, true, false),
                makeSelectParameter(0, 0, form, true),
                Integer.class);
        Integer countByOffer = jdbcTemplate.queryForObject(
                createSql(form, true, false, false),
                makeSelectParameter(0, 0, form, true),
                Integer.class);
        Integer countBySubscriberIncrease = jdbcTemplate.queryForObject(
                createSql(form, true, true, true),
                makeSelectParameter(0, 0, form, true),
                Integer.class);
        Integer countByOfferIncrease = jdbcTemplate.queryForObject(
                createSql(form, true, false, true),
                makeSelectParameter(0, 0, form, true),
                Integer.class);

        return new PageImpl<>(dtoList, pageable, (countBySubscriber + countByOffer + countBySubscriberIncrease + countByOfferIncrease));
    }

    /**
     * 検索SQL作成
     *
     * @return SQL
     */
    private String createSql(AdminCastDetailSearchForm form, boolean isCount, boolean isCountBySubscriber, boolean isIncrease) {
        StringBuilder sql;
        String result = "";
        StringBuilder whereCondition = new StringBuilder(SQL_ADMIN_WHERE_BASE);
        StringBuilder additionalCondition = new StringBuilder();
        if (!isCount) {
            sql = sqlSelectSettlementOrderListBase;
        } else {
            if (isCountBySubscriber) {
                if (isIncrease) {
                    sql = sqlSelectBySubscriberIncreaseCountBase;
                } else {
                    sql = sqlSelectBySubscriberCountBase;
                }
            } else {
                if (isIncrease) {
                    sql = sqlSelectByOfferIncreaseCountBase;
                } else {
                    sql = sqlSelectByOfferCountBase;
                }
            }
        }

        whereCondition.append(" AND (so.credit_company_name IS NULL OR so.credit_company_name != 'dummy') ");

        if (form.getProfileCode()) {
            additionalCondition.append("OR m.profile_code LIKE :profileCode ");
        }

        if (form.getModelName()) {
            additionalCondition.append("OR u.name LIKE :modelName ");
        }

        if (form.getOrderId()) {
            additionalCondition.append("OR so.order_id LIKE :orderId ");
        }

        if (form.getJobId()) {
            additionalCondition.append("OR so.job_id LIKE :jobId ");
        }

        if (form.getJobName()) {
            additionalCondition.append("OR j.job_name LIKE :jobName ");
        }

        if (form.getFirstName()) {
            additionalCondition.append("OR m.first_name LIKE :firstName ");
        }

        if (form.getLastName()) {
            additionalCondition.append("OR m.last_name LIKE :lastName ");
        }

        if (StringUtils.isNotBlank(additionalCondition)) {
            additionalCondition = new StringBuilder(" AND (" + additionalCondition.toString().replaceFirst("OR", "") + ")");
            whereCondition.append(additionalCondition);
        }

        if (form.getSearchDateType() == DateSearchType.BY_TRANSACTION_DATETIME.getTypeNumber()) {
            if (StringUtils.isNotBlank(form.getStartDate())) {
                whereCondition.append("AND so.transaction_datetime >= :startDate ");
            }
            if (StringUtils.isNotBlank(form.getEndDate())) {
                whereCondition.append("AND so.transaction_datetime <= :endDate ");
            }
        } else if (form.getSearchDateType() == DateSearchType.BY_WORK_DATETIME.getTypeNumber()) {
            if (StringUtils.isNotBlank(form.getStartDate())) {
                whereCondition.append("AND (CASE WHEN (op.operation_end_datetime IS NOT NULL AND op.operation_end_datetime >= :startDate) THEN 1 " +
                        "WHEN (op.operation_end_datetime IS NULL AND j.work_end_datetime >= :startDate) THEN 1 ELSE 0 END = 1) ");
            }
            if (StringUtils.isNotBlank(form.getEndDate())) {
                whereCondition.append("AND (CASE WHEN (op.operation_end_datetime IS NOT NULL AND op.operation_end_datetime <= :endDate) THEN 1 " +
                        "WHEN (op.operation_end_datetime IS NULL AND j.work_end_datetime <= :endDate) THEN 1 ELSE 0 END = 1) ");
            }
        }

        if (Objects.nonNull(form.getStartAmount())) {
            whereCondition.append("AND so.remuneration >=:startAmount ");
        }

        if (Objects.nonNull(form.getEndAmount())) {
            whereCondition.append("AND so.remuneration <=:endAmount ");
        }

        if (!isCount) {
            result = String.format(sql.toString(), whereCondition, whereCondition, whereCondition, whereCondition);
        } else {
            result = String.format(sql.toString(), whereCondition);
        }

        if (!isCount) {
            result += " ORDER BY order_id desc ";
            result += "LIMIT :offset, :size";
        }

        return result;
    }

    private ImmutableMap<String, Object> makeSelectParameter(int pageSize, int offset, AdminCastDetailSearchForm form, boolean isCount) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        String searchValue = form.getSearchValue();
        if (form.getProfileCode()) {
            builder.put("profileCode", "%" + searchValue + "%");
        }
        if (form.getModelName()) {
            builder.put("modelName", "%" + searchValue + "%");
        }
        if (form.getOrderId()) {
            builder.put("orderId", "%" + searchValue + "%");
        }
        if (form.getJobId()) {
            try {
                String stringJobId = getJobId(searchValue);
                if (stringJobId.matches("\\d*") && StringUtils.isNotBlank(stringJobId)) {
                    builder.put("jobId", "%" + Long.parseLong(stringJobId) + "%");
                } else {
                    builder.put("jobId", "%" + stringJobId + "%");
                }
            } catch (Exception e) {
                builder.put("jobId", "%" + searchValue + "%");
            }
        }
        if (form.getJobName()) {
            builder.put("jobName", "%" + searchValue + "%");
        }
        if (form.getFirstName()) {
            builder.put("firstName", "%" + searchValue + "%");
        }
        if (form.getLastName()) {
            builder.put("lastName", "%" + searchValue + "%");
        }
        if (form.getSearchDateType() == DateSearchType.BY_TRANSACTION_DATETIME.getTypeNumber() || form.getSearchDateType() == DateSearchType.BY_WORK_DATETIME.getTypeNumber()) {
            if (StringUtils.isNotBlank(form.getStartDate())) {
                builder.put("startDate", form.getStartDate() + " 00:00");
            }
            if (StringUtils.isNotBlank(form.getEndDate())) {
                builder.put("endDate", form.getEndDate() + " 23:59");
            }
        }
        if (Objects.nonNull(form.getStartAmount())) {
            builder.put("startAmount", form.getStartAmount());
        }
        if (Objects.nonNull(form.getEndAmount())) {
            builder.put("endAmount", form.getEndAmount());
        }

        if (!isCount) {
            builder.put("offset", offset);
            builder.put("size", pageSize);
        }

        return builder.build();
    }

    private String getJobId(String input) {
        if (input == null) {
            return "";
        }
        String temp = input.trim();
        String regex = "^(JB|PJ|AJ|OF|PO|AO)(\\d{13})$";
        if (input.matches(regex)) {
            String remaining = temp.substring(2);
            return String.valueOf(Long.parseLong(remaining));
        } else if (input.matches("\\d+")) {
            return String.valueOf(Long.parseLong(temp));
        }else if (input.matches("^(JB|PJ|AJ|OF|PO|AO)(\\S*)")) {
            return String.valueOf(BigIntObfuscator.deobfuscate(temp));
        } else {
            return input;
        }
    }

}
