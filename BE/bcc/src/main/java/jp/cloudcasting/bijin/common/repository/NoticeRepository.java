package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Created by k-kato on 2017/02/14.
 */
public interface NoticeRepository extends JpaRepository<Notice, Long>, JpaSpecificationExecutor<Notice> {

    @Query("SELECT n FROM Notice n WHERE n.status = 1 AND (targetPrefecturesBinarySwitchCsv = null OR SUBSTRING(targetPrefecturesBinarySwitchCsv, :currentPrefecturesId, 1) = '1') ORDER BY n.id DESC")
    Page<Notice> findActiveNotices(@Param("currentPrefecturesId") int currentPrefecturesId, Pageable pageRequest);

    @Query("SELECT n FROM Notice n WHERE n.status = 1 AND (n.targetUserType = 0 OR n.targetUserType = 1) AND (targetPrefecturesBinarySwitchCsv = null OR SUBSTRING(targetPrefecturesBinarySwitchCsv, :currentPrefecturesId, 1) = '1') ORDER BY n.id DESC")
    Page<Notice> findActiveAllNoticesForCast(@Param("currentPrefecturesId") int currentPrefecturesId, Pageable pageRequest);

    @Query("SELECT n FROM Notice n WHERE n.status = 1 AND n.genre = 0 AND (n.targetUserType = 0 OR n.targetUserType = 1) AND (targetPrefecturesBinarySwitchCsv = null OR SUBSTRING(targetPrefecturesBinarySwitchCsv, :currentPrefecturesId, 1) = '1') ORDER BY n.id DESC")
    Page<Notice> findActiveNomalNoticesForCast(@Param("currentPrefecturesId") int currentPrefecturesId, Pageable pageRequest);
    
    @Query(value = "SELECT * FROM notice WHERE status = 1 AND target_prefectures_binary_switch_csv IS NULL AND (target_user_type = 2 OR target_user_type = 0) ORDER BY id DESC LIMIT 3", nativeQuery = true)
    List<Notice> findActiveNoticesList();

    @Query(value = "SELECT * FROM notice WHERE status = 1 AND target_prefectures_binary_switch_csv IS NULL AND (target_user_type = 2 OR target_user_type = 0) AND genre = 2 ORDER BY id DESC LIMIT 3", nativeQuery = true)
    List<Notice> findActiveImportantNoticesList();

    @Query(value = "SELECT * FROM notice WHERE status = 1 AND target_prefectures_binary_switch_csv IS NULL AND (target_user_type = 2 OR target_user_type = 0) ORDER BY id DESC", nativeQuery = true)
    List<Notice> findAllActiveNoticesForClient();

    @Query(value = "SELECT * FROM notice WHERE status = 1 AND target_prefectures_binary_switch_csv IS NULL AND (target_user_type = 2 OR target_user_type = 0) AND genre = 2 ORDER BY id DESC", nativeQuery = true)
    List<Notice> findAllActiveImportantNoticesForClient();

    @Query(value = "SELECT * FROM notice WHERE status = 1 AND (genre = 1 OR genre = 2) AND (target_user_type = 0 OR target_user_type = 1) AND (target_prefectures_binary_switch_csv IS NULL OR SUBSTRING(target_prefectures_binary_switch_csv, :currentPrefecturesId, 1) = '1') ORDER BY id DESC LIMIT 1", nativeQuery = true)
    Optional<Notice> findActiveNoticeForCast(@Param("currentPrefecturesId") int currentPrefecturesId);

    /**
     * Enterprise宛のお知らせ（notice.target_user_type = 3）取得
     */
    @Query(value = "SELECT * From notice WHERE status = 1 AND target_user_type = 3 ORDER BY id DESC LIMIT :size", nativeQuery = true)
    List<Notice> findNoticesForEnterprise(@Param("size") int size);

    /**
     * Enterprise宛のお知らせ（notice.target_user_type = 3）取得
     * Pageで返却
     */
    @Query("SELECT n From Notice n WHERE n.status = 1 AND n.targetUserType IN (3, 0) ORDER BY id DESC")
    Page<Notice> findNoticesForEnterpriseWithPage(Pageable pageable);

    /**
     * 指定IDのお知らせを取得
     *
     * @param notificationId
     * @return
     */
    @Query("SELECT n FROM Notice n WHERE n.status = 1 AND n.id = :notificationId")
    Notice findActiveNotificationById(@Param("notificationId") long notificationId);
}