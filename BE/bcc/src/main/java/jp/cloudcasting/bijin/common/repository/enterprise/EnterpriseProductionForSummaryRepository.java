package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseSummaryDto;

/**
 * エンタープライズエージェンシー
 */
public interface EnterpriseProductionForSummaryRepository {

    /**
     * プロダクション取得
     *
     * @param pageable
     * @return
     */
    List<EnterpriseSummaryDto> findProductionSummary();

}
