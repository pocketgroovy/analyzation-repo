package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobForNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created 2020.07.29
 */
public interface JobForNotificationRepository extends JpaRepository<JobForNotification, Long>, JpaSpecificationExecutor<JobForNotification> {

}