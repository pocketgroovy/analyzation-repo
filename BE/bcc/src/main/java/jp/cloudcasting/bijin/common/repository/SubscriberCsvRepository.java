package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberCsv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.util.List;

/**
 * subscriber テーブルリポジトリ
 */
public interface SubscriberCsvRepository extends JpaRepository<SubscriberCsv, Long>, JpaSpecificationExecutor<SubscriberCsv>{
	
	@Query(value="SELECT id, job_id, profile_code, subscriber_status FROM subscriber", nativeQuery = true)
	List<SubscriberCsv> findBySubscriberList();

}