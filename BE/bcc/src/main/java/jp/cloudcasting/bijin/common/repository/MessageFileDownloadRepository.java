package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.MessageFileDownload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MessageFileDownloadRepository extends JpaRepository<MessageFileDownload, Long>, JpaSpecificationExecutor<MessageFileDownload> {
}
