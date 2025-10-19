package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryTargetType;

/**
 * エンタープライズ
 * 集計対象テーブル
 */
public interface EnterpriseSummaryTargetTypeRepository extends JpaRepository<EnterpriseSummaryTargetType, Integer>, JpaSpecificationExecutor<EnterpriseSummaryTargetType>  {

    /**
     * 全てのタグを取得
     *
     * @param pageable
     * @return
     */
    @Query("SELECT e FROM EnterpriseSummaryTarget e ORDER BY e.id ASC")
    List<EnterpriseSummaryTargetType> findAll();

}
