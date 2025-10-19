package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferShallow;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;


/**
 * offer テーブルリポジトリ
 */
public interface OfferShallowRepository extends JpaRepository<OfferShallow, Long>, JpaSpecificationExecutor<OfferShallow> {
	@Query(value = "SELECT * FROM offer o WHERE o.job_id = :jobId", nativeQuery = true)
	List<OfferShallow> updateOfferStatus(@Param("jobId") long jobId);
}
