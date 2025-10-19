package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentStatementEpDto;
import jp.cloudcasting.bijin.v2.model.query.GetPaymentStatementByEpQuery;
import jp.cloudcasting.bijin.v2.service.PaymentStatementEpService;
import jp.cloudcasting.bijin.v2.util.PageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.Tuple;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentStatementEpServiceImpl implements PaymentStatementEpService {

    private final EntityManager entityManager;

    private static final String SELECT_PAYMENT_STATEMENT_PAGE_SQL =
            "select p.production_code as productionCode, " +
            "       p.payment_date as paymentDate, " +
            "       p.id as paymentId ";
    private static final String COUNT_SQL = "select count(1) ";
    private static final String FROM_PAYMENT_STATEMENT_EP_PAGE_SQL =
            "from prod_payment_statement_month p " +
            "where p.production_code = :agencyCode";
    private static final String GET_PAYMENT_STATEMENT_PAGE_SQL = SELECT_PAYMENT_STATEMENT_PAGE_SQL + FROM_PAYMENT_STATEMENT_EP_PAGE_SQL;
    private static final String COUNT_PAYMENT_STATEMENT_PAGE_SQL = COUNT_SQL + FROM_PAYMENT_STATEMENT_EP_PAGE_SQL;

    @Override
    public PageDto<PaymentStatementEpDto> getPaymentStatementPage(GetPaymentStatementByEpQuery searchQuery, String agencyCode) {
        Pageable pageable = PageUtils.toDataPageable(searchQuery);
        Query countQuery = entityManager
                .createNativeQuery(COUNT_PAYMENT_STATEMENT_PAGE_SQL)
                .setParameter("agencyCode", agencyCode);
        BigInteger countResult = (BigInteger) countQuery.getSingleResult();

        Query query = entityManager
                .createNativeQuery(GET_PAYMENT_STATEMENT_PAGE_SQL, Tuple.class)
                .setParameter("agencyCode", agencyCode);
        List<Tuple> tuples = query
                .setFirstResult(pageable.getPageSize() * pageable.getPageNumber())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
        List<PaymentStatementEpDto> list = tuples
                .stream()
                .map(PaymentStatementEpServiceImpl::toPaymentStatementEpDto)
                .collect(Collectors.toList());
        Page<PaymentStatementEpDto> page = new PageImpl<>(list, pageable, countResult.intValue());
        return PageUtils.toPageDto(page);
    }

    private static PaymentStatementEpDto toPaymentStatementEpDto(Tuple tuple) {
        PaymentStatementEpDto dto = new PaymentStatementEpDto();
        dto.setProductionCode(tuple.get("productionCode", String.class));
        dto.setPaymentDate(tuple.get("paymentDate", Date.class));
        dto.setObfuscatedPaymentId(BigIntObfuscator.obfuscate(tuple.get("paymentId", BigInteger.class).longValue()));
        return dto;
    }
}
