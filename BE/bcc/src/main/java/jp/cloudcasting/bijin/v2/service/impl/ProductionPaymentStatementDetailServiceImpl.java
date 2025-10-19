package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonthAddName;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.entity.OrganizerBankAccountEntity;
import jp.cloudcasting.bijin.v2.model.dto.ProductionPaymentStatementDto;
import jp.cloudcasting.bijin.v2.repository.OrganizerBankAccountRepository;
import jp.cloudcasting.bijin.v2.repository.ProductionPaymentStatementAddNameRepository;
import jp.cloudcasting.bijin.v2.repository.ProductionPaymentStatementDetailRepository;
import jp.cloudcasting.bijin.v2.service.ProductionPaymentStatementDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.Tuple;
import java.math.BigInteger;
import java.sql.Date;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionPaymentStatementDetailServiceImpl implements ProductionPaymentStatementDetailService {

    @Autowired
    ProductionPaymentStatementDetailRepository productionPaymentStatementDetailRepository;

    @Autowired
    ProductionPaymentStatementAddNameRepository productionPaymentStatementAddNameRepository;

    @Autowired
    ClientRepository clientRepository;

    private final EntityManager entityManager;

    private final OrganizerBankAccountRepository organizerBankAccountRepository;

    private final String GET_PAYMENT_LIST = "SELECT\n" +
            "    p.*\n" +
            "    , so.job_id \n" +
            "    , j.job_name\n" +
            "    , j.job_type\n" +
            "    , u.name\n" +
            "FROM\n" +
            "    prod_payment_statement p JOIN settlement_order so \n" +
            "        ON so.order_id = p.payment_id \n" +
            "        join job j on j.id = so.job_id \n" +
            "        join model m on m.profile_code = p.profile_code\n" +
            "        join user u on u.id = m.user_id \n" +
            "where\n" +
            "    p.production_code = :productionCode \n" +
            "    and p.payment_date = :paymentDate";


    @Override
    public Map<String, Object> findById(Long id) {
        Map<String, Object> data = new HashMap<>();

        if (id != null) {
            ProdPaymentStatementMonthAddName statementMonthAddName = productionPaymentStatementAddNameRepository.findPaymentById(id);

            data.put("paymentMonth", statementMonthAddName);

            if (Objects.nonNull(statementMonthAddName)) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
                String formattedString = statementMonthAddName.getPaymentDate().format(formatter);
                data.put("paymentDetail", getListDetail(statementMonthAddName.getProductionCode(), formattedString));

                Optional<Client> client = clientRepository.findByAgencyCode(statementMonthAddName.getProductionCode());

                if (client.isPresent()) {
                    ClientDto clientDto = new ClientDto(client.get());
                    data.put("client", clientDto);
                } else {
                    data.put("client", null);
                }
                Optional<OrganizerBankAccountEntity> organizerBankAccountEntity = organizerBankAccountRepository.findById(client.get().getUserId());
                Map<String, Object> organizerBankMap = new HashMap<>();
                if (organizerBankAccountEntity.isPresent()) {
                    organizerBankMap.put("accountNameType", organizerBankAccountEntity.get().getAccountNameType());
                    organizerBankMap.put("taxCode", organizerBankAccountEntity.get().getTaxCode());
                    data.put("organizerBank", organizerBankMap);
                } else {
                    data.put("organizerBank", null);
                }
            } else {
                data.put("paymentDetail", null);
            }

        }
        return data;
    }


    public List<ProductionPaymentStatementDto> getListDetail(String productionCode, String paymentDate) {
        String sql = GET_PAYMENT_LIST;
        Query query = entityManager.createNativeQuery(sql, Tuple.class)
                .setParameter("productionCode", productionCode)
                .setParameter("paymentDate", paymentDate);
        List<Tuple> tuples = query.getResultList();
        List<ProductionPaymentStatementDto> list = tuples.stream()
                .map(this::toProdPaymentStatement)
                .collect(Collectors.toList());
        return list;

    }

    private ProductionPaymentStatementDto toProdPaymentStatement(Tuple tuple) {
        return ProductionPaymentStatementDto
                .builder()
                .id(tuple.get("id", BigInteger.class).longValue())
                .profileCode(tuple.get("profile_code", String.class))
                .productionCode(tuple.get("production_code", String.class))
                .paymentDate(tuple.get("payment_date", Date.class))
                .paymentId(tuple.get("payment_id", BigInteger.class).longValue())
                .paymentAmount(tuple.get("payment_amount", BigInteger.class).longValue())
                .withholdingTaxAmount(tuple.get("withholding_tax_amount", BigInteger.class).longValue())
                .ccServiceUsageFee(tuple.get("cc_service_usage_fee", BigInteger.class).longValue())
                .jobToken(BigIntObfuscator.obfuscateForJobId(
                        tuple.get("job_id", BigInteger.class).longValue(),
                        tuple.get("job_type", Boolean.class) ? (byte) 1 : (byte) 0
                ))
                .userName(tuple.get("name", String.class))
                .jobName(tuple.get("job_name", String.class))
                .build();
    }
}
