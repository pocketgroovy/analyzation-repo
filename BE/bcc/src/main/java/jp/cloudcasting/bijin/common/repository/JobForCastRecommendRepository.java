package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobForCastRecommend;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigInteger;

public interface JobForCastRecommendRepository extends JpaRepository<JobForCastRecommend, Long>, JpaSpecificationExecutor<JobForCastRecommend> {

	@Query(value = "select id,picture1_caption,picture2_caption,movie_caption,free_question1,free_question2,free_question3,free_question4,free_question5,offer_type,recruitment_end_datetime,work_prefecture_id,job_name from job where id = :jobId", nativeQuery = true)
	JobForCastRecommend findForCastRecommend(@Param("jobId") long jobId);
}