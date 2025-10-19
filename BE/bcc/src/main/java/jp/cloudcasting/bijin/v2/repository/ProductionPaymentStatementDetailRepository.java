package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.common.entity.ProdPaymentStatement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.util.annotation.Nullable;

import java.time.LocalDate;

@Repository
public interface ProductionPaymentStatementDetailRepository extends JpaRepository<ProdPaymentStatement, Long> {

    @Nullable
    @Query(value = "SELECT\n" +
            "    *                                           -- id\n" +
            "FROM\n" +
            "    bijincloudcasting.prod_payment_statement \n" +
            "WHERE\n" +
            "    production_code = :production_code \n" +
            "    and profile_code = :profile_code \n" +
            "    and payment_id = :payment_id \n" +
            "    and payment_date = :payment_date \n" +
            "limit\n" +
            "    1", nativeQuery = true)
    ProdPaymentStatement findByProductionCodeAndPaymentDateAndPaymentIdAndProfileCode(
            @Param(value = "production_code") String productionCode,
            @Param(value = "payment_date") String localDate,
            @Param(value = "payment_id") Long paymentId,
            @Param(value = "profile_code") String profileCode);

    @Nullable
    @Query(value = "SELECT\n" +
            "    *                                           -- id\n" +
            "FROM\n" +
            "    bijincloudcasting.prod_payment_statement \n" +
            "WHERE\n" +
            "    production_code = :production_code \n" +
            "    and payment_date = :payment_date \n" +
            "limit\n" +
            "    1", nativeQuery = true)
    ProdPaymentStatement findByProductionCodeAndPaymentDate(
            @Param(value = "production_code") String productionCode,
            @Param(value = "payment_date") String localDate);

    @Query(value = "DELETE \n" +
            "FROM\n" +
            "    bijincloudcasting.prod_payment_statement \n" +
            "WHERE\n" +
            "    production_code = :productionCode\n" +
            "    and payment_date = :paymentDate\n", nativeQuery = true)
    @Modifying(clearAutomatically = true)
    @Transactional
    void deleteAllByProductionCodeAndPaymentDate(String productionCode, String paymentDate);
}
