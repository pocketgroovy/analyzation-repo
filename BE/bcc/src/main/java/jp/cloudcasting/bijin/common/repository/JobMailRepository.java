package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.JobMail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;


public interface JobMailRepository extends JpaRepository<JobMail, Long>, JpaSpecificationExecutor<JobMail> {

    /* 案件承認済みで応募中の案件 且つ 時間帯に該当する回答開始日を取得 */
    @Query(value = "select u.id id, u.name name, u.email email, j.job_name job_name, j.recruitment_start_datetime recruitment_start_datetime, j.recruitment_end_datetime recruitment_end_datetime from job j inner join offer o on j.id=o.job_id inner join user u on u.id = o.receiver_id "
            + "where j.approval_status=2 AND o.status>5 AND DATE_FORMAT(j.recruitment_start_datetime, '%Y-%m-%d %H:%i') >= :startPoint and DATE_FORMAT(j.recruitment_start_datetime, '%Y-%m-%d %H:%i') < :endPoint", nativeQuery = true)
    List<JobMail> getJobByRecruitmentStartTimeZone(@Param("startPoint") String startPointDate, @Param("endPoint") String endPointDate);

}