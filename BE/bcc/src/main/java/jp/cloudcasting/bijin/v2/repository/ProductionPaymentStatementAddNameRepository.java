package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonthAddName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.util.annotation.Nullable;

@Repository
public interface ProductionPaymentStatementAddNameRepository extends JpaRepository<ProdPaymentStatementMonthAddName, Long> {

    @Nullable
    @Query(value = "select\n" +
            "    p.* \n" +
            "    , u.name as production_name \n" +
            "from\n" +
            "    prod_payment_statement_month p \n" +
            "    inner join bijincloudcasting.client c \n" +
            "        on (LOWER(c.agency_code) = LOWER(p.production_code)) \n" +
            "    inner join bijincloudcasting.user u \n" +
            "        on (u.id = c.user_id) \n" +
            "where\n" +
            "    lower(u.name) like lower(concat('%', :name , '%')) ",
            countQuery = "SELECT COUNT(p.id) FROM prod_payment_statement_month p " +
                    "JOIN client c ON lower(p.production_code) = lower(c.agency_code) " +
                    "JOIN user u ON c.user_id = u.id " +
                    "where\n" +
                    "    lower(u.name) like lower(concat('%', :name , '%')) ", nativeQuery = true)
    Page<ProdPaymentStatementMonthAddName> findByProductionCodeContainingIgnoreCase(String name, Pageable pageable);

    @Query(value = "select\n" +
            "    p.*\n" +
            "    , u.name as production_name \n" +
            "from\n" +
            "    user u join client c \n" +
            "        on c.user_id = u.id join prod_payment_statement_month p \n" +
            "        on LOWER(p.production_code) = LOWER(c.agency_code)\n order by p.create_at desc ",
            countQuery = "SELECT COUNT(p.id) FROM prod_payment_statement_month p " +
                    "JOIN client c ON LOWER(p.production_code) = LOWER(c.agency_code) " +
                    "JOIN user u ON c.user_id = u.id", nativeQuery = true)
    Page<ProdPaymentStatementMonthAddName> getAll(Pageable pageable);


    @Nullable
    @Query(value = "select\n" +
            "    p.*\n" +
            "    , u.name as production_name \n" +
            "from\n" +
            "    prod_payment_statement_month p join client c \n" +
            "        on LOWER(c.agency_code) = LOWER(p.production_code) join user u \n" +
            "        on u.id = c.user_id \n" +
            "where\n" +
            "    p.production_code = :productionCode \n" +
            "    and p.payment_date = :localDate", nativeQuery = true)
    ProdPaymentStatementMonthAddName findByProductionCodeAndPaymentDate(String productionCode, String localDate);

    @Nullable
    @Query(value = "select p.id from prod_payment_statement_month p where  " +
            "    p.production_code = :productionCode \n" +
            "    and p.payment_date = :localDate", nativeQuery = true)
    Long getIdByProductionCodeAndPaymentDateUpdate(String productionCode, String localDate);

    @Query(value = "select\n" +
            "    p.*\n" +
            "    , u.name as production_name \n" +
            "from\n" +
            "    prod_payment_statement_month p join client c \n" +
            "        on LOWER(c.agency_code) = LOWER(p.production_code)join user u \n" +
            "        on u.id = c.user_id \n" +
            "where\n" +
            "    p.id = :id \n", nativeQuery = true)
    ProdPaymentStatementMonthAddName findPaymentById(long id);


}
