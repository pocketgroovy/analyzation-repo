package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.CastPaymentStatementDetailRepository;
import jp.cloudcasting.bijin.portal.dto.CastPaymentStatementDetailPageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class CastPaymentStatementDetailPageRepositoryImpl implements CastPaymentStatementDetailRepository {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String QUERY = "SELECT\n" +
            "    j.job_name\n" +
            "    , cpm.payment_amount\n" +
            "    , cpm.withholding_tax_amount\n" +
            "    , cpm.cc_service_usage_fee\n" +
            "    , so.job_id\n" +
            "    , j.job_type \n" +
            "    , cpm.version \n" +
            "FROM\n" +
            "    cast_payment_statement cpm \n" +
            "    INNER JOIN settlement_order so \n" +
            "        ON so.order_id = cpm.settlement_id \n" +
            "    INNER JOIN job j \n" +
            "        ON j.id = so.job_id \n" +
            "WHERE\n" +
            "    cpm.profile_code = :profileCode \n" +
            "    AND cpm.payment_date = :paymentDate\n" +
            "    AND cpm.version = :version";

    @Override
    public List<CastPaymentStatementDetailPageDto> findPaymentDetailByProfileCodeAndPaymentMonth(String profileCode, Date paymentDate, Byte version) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("profileCode", profileCode);
        builder.put("paymentDate", paymentDate);
        builder.put("version", version);

        try {
            List<CastPaymentStatementDetailPageDto> dto = jdbcTemplate.query(QUERY, builder.build(), (r, n) -> {
                return new CastPaymentStatementDetailPageDto(
                    r.getString("job_name"),
                        r.getLong("payment_amount"),
                        r.getLong("withholding_tax_amount"),
                        r.getLong("cc_service_usage_fee"),
                        r.getLong("job_id"),
                        r.getByte("job_type"),
                        r.getByte("version")

                );
            });

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
