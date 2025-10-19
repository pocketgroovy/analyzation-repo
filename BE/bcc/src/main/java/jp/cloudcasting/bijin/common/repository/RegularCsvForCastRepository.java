package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.RegularCsvCast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 */
public interface RegularCsvForCastRepository extends JpaRepository<RegularCsvCast, Long>, JpaSpecificationExecutor<RegularCsvCast> {

	// 有効なキャストジャンルのリストを取得する
	@Query(value = "SELECT " +
			"m.user_id, " +
			"m.profile_code, " +
			"u.created, " +
			"u.name, " +
			"m.agency_code, " +
			"m.is_open_profile, " +
			"u.last_login, " +
			"cn.application_count as application_count, " +
			"cn.application_establishment_count as application_establishment_count, " +
			"cn.designation_count as designation_count, " +
			"cn.designation_establishment_count as designation_establishment_count " +
			"FROM model m " +
			"INNER JOIN user u ON m.user_id = u.id " +
			"LEFT JOIN cast_use_count cn ON m.user_id=cn.model_id " +
			"WHERE u.user_status = 1 " +
			" AND u.created >= :start " +
			" AND u.created <= :end " +
			" ORDER BY u.created ASC ",
			nativeQuery = true)
	List<RegularCsvCast> getRegularCsvCast(@Param("start") String start, @Param("end") String end);

}
