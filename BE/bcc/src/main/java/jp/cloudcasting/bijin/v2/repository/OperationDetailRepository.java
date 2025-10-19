package jp.cloudcasting.bijin.v2.repository;

import java.util.Optional;
import jp.cloudcasting.bijin.v2.entity.OperationDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("OperationDetailRepository")
public interface OperationDetailRepository extends JpaRepository<OperationDetailEntity, Long> {
    Optional<OperationDetailEntity> findByJobIdAndCastId(long jobId, long modelId);
}
