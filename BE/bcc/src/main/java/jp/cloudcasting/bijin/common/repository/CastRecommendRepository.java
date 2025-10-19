package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastRecommend;
import jp.cloudcasting.bijin.common.entity.CastRegisterAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;

public interface CastRecommendRepository extends JpaRepository<CastRecommend, Long>, JpaSpecificationExecutor<CastRegisterAgent> {

    @Query(value = "SELECT a FROM CastRecommend a WHERE a.jobId = :jobId and a.modelId = :modelId")
    CastRecommend findbyJobIdAndModelId(@Param("jobId") long jobId, @Param("modelId") long modelId);

    @Query(value = "SELECT 1 FROM cast_recommend a WHERE a.job_id = :jobId and a.model_id = :modelId", nativeQuery = true)
    BigInteger checkExist(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

    @Modifying
    @Query(value = "update cast_recommend set status = 1 where job_id = :jobId and model_id = :modelId", nativeQuery = true)
    void updateStatus(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

    @Query(value = "SELECT count(1) FROM cast_recommend WHERE job_id = :jobId ", nativeQuery = true)
    Integer countCastRecommendByJobId(@Param("jobId") Long jobId);

    @Modifying
    @Query(value = "update cast_recommend set status = 1 where id = :id", nativeQuery = true)
    void updateStatusById(Long id);

    @Query(value = "SELECT a.id FROM cast_recommend a WHERE a.job_id = :jobId and a.model_id = :modelId", nativeQuery = true)
    Long findRecommendIdByJobIdAndModelId(long jobId, long modelId);

    @Query(value = "SELECT a.status FROM cast_recommend a WHERE id = :id", nativeQuery = true)
    Integer findStatusById(Long id);

    @Modifying
    @Query(value = "update cast_recommend set reason_sending_proposal = null, detailed_reason = null where id = :id", nativeQuery = true)
    void updateSendingProposal(Long id);

}
