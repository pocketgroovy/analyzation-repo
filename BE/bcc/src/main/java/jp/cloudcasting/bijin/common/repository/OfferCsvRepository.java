package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferCsv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.util.List;

/**
 * offer テーブルリポジトリ
 */
public interface OfferCsvRepository extends JpaRepository<OfferCsv, Long>, JpaSpecificationExecutor<OfferCsv> {

	/* すべてのオファーリスト取得(CSV出力用) */
	@Query(value="select o.id id, m.profile_code profile_code, o.status status, j.appearance_fee appearance_fee from offer o "
			+ "inner join model m on o.receiver_id=m.user_id inner join job j on o.job_id=j.id where o.status >=0", nativeQuery = true)
	List<OfferCsv> findByOfferList();
	
}
