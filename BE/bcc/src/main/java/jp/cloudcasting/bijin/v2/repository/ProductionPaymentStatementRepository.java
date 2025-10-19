package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.util.annotation.Nullable;

@Repository
public interface ProductionPaymentStatementRepository extends JpaRepository<ProdPaymentStatementMonth, Long> {
    @Nullable
    @Query(value = "select\n" +
            "    p.id " +
            "from \n " +
            "    prod_payment_statement_month p " +
            "where\n" +
            "    p.production_code = :productionCode \n" +
            "    and p.payment_date = :localDate", nativeQuery = true)
    Long getIdByProductionCodeAndPaymentDateUpdate(String productionCode, String localDate);

}
