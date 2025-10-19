package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OperationDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface OperationDetailRepository extends JpaRepository<OperationDetail, Long>, JpaSpecificationExecutor<OperationDetail> {

    OperationDetail findByJobIdAndCastId(Long jobId, Long castId);
}
