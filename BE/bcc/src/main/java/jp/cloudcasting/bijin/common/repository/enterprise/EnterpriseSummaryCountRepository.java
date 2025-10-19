package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import java.sql.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryCountPK;


/**
 * エンタープライズ
 * 集計対象テーブル
 */
public interface EnterpriseSummaryCountRepository extends JpaRepository<EnterpriseSummaryCount, EnterpriseSummaryCountPK>, JpaSpecificationExecutor<EnterpriseSummaryCountPK>  {

    /**
     * 指定ユーザーの「キャスト」のサマリーを全て取得
     * 取得する日時は指定
     *
     * @param userId
     * @param beginDate
     * @param endDate
     * @return
     */
    @Query(value = "SELECT * FROM enterprise_summary_count e WHERE e.user_id = :userId AND e.type_id = 1 AND e.date >= :beginDate AND e.date < :endDate" , nativeQuery = true)
    List<EnterpriseSummaryCount> findCastByDate(@Param("userId") long userId, @Param("beginDate") String beginDate, @Param("endDate") String endDate);

    /**
     * 指定ユーザーの「クライアント」のサマリーを全て取得
     * 取得する日時は指定
     *
     * @param userId
     * @param beginDate
     * @param endDate
     * @return
     */
    @Query(value = "SELECT * FROM enterprise_summary_count e WHERE e.user_id = :userId AND e.type_id = 2 AND e.date >= :beginDate AND e.date < :endDate" , nativeQuery = true)
    List<EnterpriseSummaryCount> findClientByDate(@Param("userId") long userId, @Param("beginDate") String beginDate, @Param("endDate") String endDate);

    /**
     * 指定のサマリーを取得
     *
     * @param userId
     * @param typeId
     * @param targetId
     * @param beginDate
     * @param endDate
     * @return
     */
    @Query("SELECT e FROM EnterpriseSummaryCount e WHERE e.userId = :userId AND e.targetId = :targetId AND e.typeId = :typeId AND e.date >= :beginDate AND e.date < :endDate")
    List<EnterpriseSummaryCount> findByTarget(@Param("userId") long userId, @Param("typeId") int typeId, @Param("targetId") int targetId, @Param("beginDate") Date beginDate, @Param("endDate") Date endDate);

}
