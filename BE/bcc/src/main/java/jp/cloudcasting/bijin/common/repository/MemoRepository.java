package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CandidateMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface MemoRepository extends JpaRepository<CandidateMemo, Long>, JpaSpecificationExecutor<CandidateMemo> {

    @Query(value = "SELECT cm FROM CandidateMemo cm WHERE cm.subscriberId = :subscriberId ORDER BY cm.updateDatetime DESC")
    List<CandidateMemo> getListMemoBySubscriberId(@Param("subscriberId") long subscriberId);

    @Query(value = "SELECT cm FROM CandidateMemo cm WHERE cm.offerId = :offerId ORDER BY cm.updateDatetime DESC")
    List<CandidateMemo> getListMemoByOfferId(@Param("offerId") long offerId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM candidate_memo WHERE id = :id"
            , nativeQuery = true)
    void deleteMemo(@Param("id") long id);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE candidate_memo SET memo = :memo, update_datetime = :update_datetime WHERE id = :id", nativeQuery = true)
    void updateCandidateMemo(@Param("id") long id, @Param("memo") String memo, @Param("update_datetime") Date update_datetime);
}
