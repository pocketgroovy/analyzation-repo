package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryTarget;

/**
 * エンタープライズ
 * 集計対象テーブル
 */
public interface EnterpriseSummaryTargetRepository extends JpaRepository<EnterpriseSummaryTarget, Integer>, JpaSpecificationExecutor<EnterpriseSummaryTarget>  {

    /**
     * 全ての対象を取得
     *
     * @param pageable
     * @return
     */
    @Query("SELECT e FROM EnterpriseSummaryTarget e ORDER BY e.id ASC")
    List<EnterpriseSummaryTarget> findAll();

}
