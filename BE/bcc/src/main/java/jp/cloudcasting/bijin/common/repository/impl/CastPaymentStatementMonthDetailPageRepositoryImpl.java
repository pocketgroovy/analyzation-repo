package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.CastPaymentStatementMonthDetailPageRepository;
import jp.cloudcasting.bijin.portal.dto.CastPaymentStatementMonthDetailPageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CastPaymentStatementMonthDetailPageRepositoryImpl implements CastPaymentStatementMonthDetailPageRepository {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String QUERY = "SELECT\n" +
            "    cpm.profile_code\n" +
            "    , m.first_name\n" +
            "    , m.last_name\n" +
            "    , m.zip\n" +
            "    , m.current_prefectures_id\n" +
            "    , m.address1\n" +
            "    , m.address2\n" +
            "    , cpm.payment_date\n" +
            "    , cpm.sum_payment_amount\n" +
            "    , cpm.sum_withholding_tax_amount\n" +
            "    , cpm.sum_cc_service_usage_fee\n" +
            "    , cpm.transfer_fee\n" +
            "    , cpm.bank_name\n" +
            "    , cpm.branch_name\n" +
            "    , cpm.deposit_item\n" +
            "    , cpm.account_number\n" +
            "    , cpm.account_holder_name_kana \n" +
            "    , cpm.tax_registration_number\n" +
            "    , cpm.transaction_date\n" +
            "    , cpm.payment_consumption_tax\n" +
            "    , cpm.offset_consumption_tax\n" +
            "    , cpm.version\n" +
            "FROM\n" +
            "    cast_payment_statement_month cpm \n" +
            "    INNER JOIN model m \n" +
            "        ON cpm.profile_code = m.profile_code \n" +
            "WHERE\n" +
            "    cpm.id = :id";

    @Override
    public CastPaymentStatementMonthDetailPageDto findPaymentMonthDetail(Long id) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("id", id);

        try {
            CastPaymentStatementMonthDetailPageDto dto = jdbcTemplate.queryForObject(QUERY, builder.build(), (r, n) -> {
                return new CastPaymentStatementMonthDetailPageDto(
                        r.getString("profile_code"),
                        r.getString("first_name"),
                        r.getString("last_name"),
                        r.getString("zip"),
                        r.getByte("current_prefectures_id"),
                        r.getString("address1"),
                        r.getString("address2"),
                        r.getDate("payment_date"),
                        r.getLong("sum_payment_amount"),
                        r.getLong("sum_withholding_tax_amount"),
                        r.getLong("sum_cc_service_usage_fee"),
                        r.getLong("transfer_fee"),
                        r.getString("bank_name"),
                        r.getString("branch_name"),
                        r.getString("deposit_item"),
                        Crypto.decrypt(r.getString("account_number")),
                        Crypto.decrypt(r.getString("account_holder_name_kana")),
                        r.getString("tax_registration_number"),
                        r.getString("transaction_date"),
                        r.getLong("payment_consumption_tax"),
                        r.getLong("offset_consumption_tax"),
                        r.getByte("version")
                );
            });

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
