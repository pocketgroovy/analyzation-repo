package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobCsv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * service テーブルリポジトリ
 */
public interface JobCsvRepository extends JpaRepository<JobCsv, Long>, JpaSpecificationExecutor<JobCsv> {

	/* すべての案件リスト取得(CSV出力用) */
	@Query(value="SELECT id, appearance_fee FROM job WHERE approval_status >= 1 AND job_type = 0", nativeQuery = true)
	List<JobCsv> findByJobList();

}