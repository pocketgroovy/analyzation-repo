package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ModelForMultipleMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ModelForMultipleMessageRepository extends JpaRepository<ModelForMultipleMessage, Long>, JpaSpecificationExecutor<ModelForMultipleMessage> {
}