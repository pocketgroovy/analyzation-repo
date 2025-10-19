package jp.cloudcasting.bijin.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jp.cloudcasting.bijin.common.entity.EscottPayment;

@Repository
public interface EscottPaymentRepository extends JpaRepository<EscottPayment, Long> {

    @Query("SELECT e FROM EscottPayment e WHERE e.orderId = :orderId AND e.deleteFlag = 0")
    List<EscottPayment> findByOrderId(@Param("orderId") long orderId);

    default EscottPayment findOneByOrderId(long orderId) {
        List<EscottPayment> results = findByOrderId(orderId);
        return results.isEmpty() ? null : results.get(0);
    }
}