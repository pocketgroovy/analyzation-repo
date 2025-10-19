package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CandidateDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface CandidateDetailRepository extends JpaRepository<CandidateDetail, Long>, JpaSpecificationExecutor<CandidateDetail> {

    @Query(value = "SELECT cd FROM CandidateDetail cd WHERE cd.subscriberId = :subscriberId")
    CandidateDetail getCandidateDetailBySubscriberId(@Param("subscriberId") long subscriberId);

    @Query(value = "SELECT cd FROM CandidateDetail cd WHERE cd.offerId = :offerId")
    CandidateDetail getCandidateDetailByOfferId(@Param("offerId") long offerId);
}
