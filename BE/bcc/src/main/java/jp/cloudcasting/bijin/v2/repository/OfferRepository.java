package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.common.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository("OfferRepository")
public interface OfferRepository extends JpaRepository<Job, Long> {
    @Modifying
    @Query(
        value = "update offer o set o.service_cast_fee = :serviceCastFee where o.job_id = :jobId ",
        nativeQuery = true
    )
    Integer updateServiceCastFeeById(@Param("serviceCastFee") Float serviceCastFee, @Param("jobId") Long jobId);
}
