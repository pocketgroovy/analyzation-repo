package jp.cloudcasting.bijin.common.repository;

import java.util.List;

import jp.cloudcasting.bijin.common.entity.ApplicantListCsv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicantListCsvRepository extends JpaRepository<ApplicantListCsv, Long>, JpaSpecificationExecutor<ApplicantListCsv> {
    @Query(value="select o.id, j.id job_id, c.user_id client_id, 1000000+c.user_id cal_client_id, a.code agency_code, u.name, u.type_id, j.job_type, j.job_name, o.status, j.client_name, m.profile_code, j.url, "
            + "oi.image_usage_start, oi.image_usage_end, oi.image_usage_no_limit, oi.accepts_suggestions, oi.contention_start, oi.contention_end, "
            + "oi.information_place, j.applicant_count, j.appearance_fee, j.work_start_datetime, j.work_end_datetime, j.recruitment_start_datetime, "
            + "j.recruitment_end_datetime, j.selection_announcement, j.register_datetime, so.transaction_datetime, o.work_end_datetime definition_work_end_datetime, o.remarks, j.genre, "
            + "od.operation_start_datetime, od.operation_end_datetime "
            + "from offer o inner join model m on o.receiver_id=m.user_id "
            + "inner join job j on o.job_id=j.id "
            + "inner join client c on j.client_id=c.user_id "
            + "inner join user u on c.user_id=u.id "
            + "left join agency a on c.agency_id=a.id "
            + "left join settlement_order so on o.settlement_order_id=so.order_id "
            + "left join operation_detail od on (od.job_id = o.job_id and o.receiver_id = od.cast_id) "
            + "left join offer_item oi on o.job_id=oi.job_id where o.status>=0 and o.job_id=:jobId", nativeQuery = true)
    List<ApplicantListCsv> getDataForApplicantListCsv(@Param("jobId") long jobId);
}
