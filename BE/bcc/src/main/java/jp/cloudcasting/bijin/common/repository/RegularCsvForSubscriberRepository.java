package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.RegularCsvSubscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 */
public interface RegularCsvForSubscriberRepository extends JpaRepository<RegularCsvSubscriber, Long>, JpaSpecificationExecutor<RegularCsvSubscriber> {

	@Query(value = "SELECT " +
			" s.id, " +
			" s.profile_code, " +
			" s.register_datetime, " +
			" s.subscriber_status, " +
			" s.job_id, " +
			" j.appearance_fee, " +
			" j.work_end_datetime " +
			" FROM subscriber s " +
			" INNER JOIN job j ON s.job_id = j.id " +
			" WHERE s.register_datetime >= :start " +
			" AND s.register_datetime <= :end " +
			" ORDER BY s.register_datetime ASC "
			, nativeQuery = true)
	List<RegularCsvSubscriber> getRegularCsvSubscriber(@Param("start") String start, @Param("end") String end);

}
