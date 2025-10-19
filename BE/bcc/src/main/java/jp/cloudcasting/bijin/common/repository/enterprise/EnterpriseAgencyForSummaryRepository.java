package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAgencyLight;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseSummaryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * エンタープライズエージェンシー
 */
public interface EnterpriseAgencyForSummaryRepository {

    /**
     * エージェンシー取得
     *
     * @param pageable
     * @return
     */
    List<EnterpriseSummaryDto> findAgencySummary();

}
