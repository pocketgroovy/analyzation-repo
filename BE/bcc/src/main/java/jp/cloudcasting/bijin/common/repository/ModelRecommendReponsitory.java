package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelRecommend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;
import java.util.List;

public interface ModelRecommendReponsitory extends JpaRepository<ModelRecommend, Long>, JpaSpecificationExecutor<ModelRecommend> {

    @Query(value = "select m.user_id, u.name, m.profile_code, bms_image_hash1, catch_copy, m.my_appeal ,usl.name as production_name " +
            "from model m LEFT JOIN user u on m.user_id = u.id " +
            "join user usl on  m.organizer_id = usl.id" +
            "         where u.id = :userId  AND u.user_status = 1 order by m.user_id asc", nativeQuery = true)
    ModelRecommend findModelRecommend(@Param("userId") long userId);

    @Query(value = "SELECT m.user_id FROM model m LEFT JOIN user u ON m.user_id = u.id  LEFT JOIN model_sub_profile s ON m.user_id = s.model_id  LEFT JOIN sns ON m.user_id = sns.model_id  WHERE m.user_id > 0 AND u.user_status = 1 AND m.agency_code = :agencyCode", nativeQuery = true)
    List<BigInteger> getAllUserbyAgencyCode(@Param("agencyCode") String agencyCope);

    @Query(value = "SELECT m.user_id, u.name, m.profile_code, m.bms_image_hash1, catch_copy, m.my_appeal, m.production_name, cr.status, cr.seen_flag  FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN cast_recommend cr ON cr.model_id = m.user_id WHERE cr.job_id =:jobId", nativeQuery = true)
    List<ModelRecommend> getCastRecommendListByJobId(@Param("jobId") long jobId);

    @Query(value = "select usl.id " +
            "from model m LEFT JOIN user u on m.user_id = u.id " +
            "join  user usl on  m.organizer_id = usl.id" +
            "         where u.id = :userId  AND u.user_status = 1 order by m.user_id asc", nativeQuery = true)
    Long getOrganizerIdbyAgencyCodeFromUserId(@Param("userId") long userId);

    @Modifying
    @Query(value = "update cast_recommend set seen_flag = 1 where job_id = :jobId and model_id = :userId", nativeQuery = true)
    void setSeenFlag(@Param("userId") long userId, @Param("jobId") long jobId);
}