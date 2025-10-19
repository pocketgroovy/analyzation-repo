package jp.cloudcasting.bijin.common.repository.impl;

import java.text.SimpleDateFormat;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import jp.cloudcasting.bijin.common.repository.ClientToDoRepository;
import jp.cloudcasting.bijin.portal.dto.client.ClientToDoDto;

@Repository
public class ClientToDoRepositoryImpl implements ClientToDoRepository {

    // 承認されたオファー
    private static final String SQL_APPROVED_SUBSCRIBERS = "SELECT COUNT(*) FROM job j LEFT JOIN subscriber s ON j.id = s.job_id WHERE j.client_id = :clientId AND j.job_type = 0 AND j.approval_status = 2 AND s.id IS NULL AND :current < j.recruitment_end_datetime";
    private static final String SQL_APPROVED_OFFERS = "SELECT COUNT(*) FROM job j INNER JOIN offer o ON j.id = o.job_id WHERE j.client_id = :clientId AND j.job_type = 1 AND j.approval_status = 2 AND o.status IN (6, 7) AND :current < j.recruitment_end_datetime";

    // 未読メッセージ
    private static final String SQL_UNREAD_MESSAGES = "SELECT COUNT(*) FROM message m WHERE m.receiver_id = :clientId AND m.receiver_type = 1 AND m.read_flg = 0";

    // 選考可能なオファー
    private static final String SQL_UNSELECT_SUBSCRIBERS = "SELECT COUNT(*) FROM job j INNER JOIN subscriber s ON j.id = s.job_id WHERE j.client_id = :clientId AND j.job_type = 0 AND j.approval_status = 2 AND s.subscriber_status IN (0, 3)";
    //private static final String SQL_UNSELECT_OFFERS = "SELECT COUNT(*) FROM job j INNER JOIN offer o ON j.id = o.job_id WHERE j.client_id = :clientId AND j.job_type = 1 AND j.approval_status = 2 AND o.status IN (7, 8, 9)";

    // 未決済のオファー
    private static final String SQL_UNSETTLE_SUBSCRIBERS = "SELECT COUNT(*) FROM job j INNER JOIN subscriber s ON j.id = s.job_id LEFT JOIN settlement_order so ON j.id = so.job_id WHERE j.client_id = :clientId AND j.job_type = 0 AND j.approval_status = 2 AND s.settlement_status = 0 AND s.subscriber_status = 2 AND so.order_id IS NULL";
    private static final String SQL_UNSETTLE_OFFERS = "SELECT COUNT(*) FROM job j INNER JOIN offer o ON j.id = o.job_id LEFT JOIN settlement_order s ON o.id = s.offer_id WHERE j.client_id = :clientId AND j.job_type = 1 AND j.approval_status = 2 AND s.order_id IS NULL AND o.status = 8";

    // 稼働開始間近のオファー
    private static final String SQL_LIMIT_NEARLY_SUBSCRIBERS = "SELECT COUNT(*) FROM job j INNER JOIN subscriber s ON j.id = s.job_id WHERE j.client_id = :clientId AND :current >= DATE_SUB(j.work_start_datetime, INTERVAL 3 DAY) AND :current < j.work_start_datetime AND j.approval_status = 2 AND s.settlement_status = 1";
    private static final String SQL_LIMIT_NEARLY_OFFERS = "SELECT COUNT(*) FROM job j INNER JOIN offer o ON j.id = o.job_id WHERE j.client_id = :clientId AND :current >= DATE_SUB(j.work_start_datetime, INTERVAL 3 DAY) AND :current < j.work_start_datetime AND j.approval_status = 2 AND o.status = 10";

    // 完了 ^ レポート未記述
    private static final String SQL_FINISH_SUBSCRIBERS = "SELECT COUNT(*) FROM job j INNER JOIN subscriber s ON j.id = s.job_id LEFT JOIN report r ON s.id = r.subscriber_id WHERE j.client_id = :clientId AND j.job_type = 0 AND :current > j.work_end_datetime AND j.report_flag = 0 AND s.settlement_status = 1 AND r.id IS NULL";
    private static final String SQL_FINISH_OFFERS = "SELECT COUNT(*) FROM job j INNER JOIN offer o ON j.id = o.job_id LEFT JOIN report r ON o.id = r.offer_id WHERE j.client_id = :clientId AND j.job_type = 1 AND :current > j.work_end_datetime AND j.report_flag = 0 AND o.status = 10 AND r.id IS NULL";
    //HBLAB 20210527 Add count unread cast recommend query
    private static final String SQL_UNREAD_CAST_RECOMMENDS = "SELECT count(1) FROM cast_recommend cr INNER JOIN job j ON cr.job_id = j.id WHERE j.client_id = :clientId AND seen_flag = 0";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public ClientToDoDto findById(long id) {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String current = sdf.format(new Date());

        /***********************************************************************
         * 承認済み案件
         ***********************************************************************/

        /**
         * 承認済み募集案件数
         * ただし、clientがアクションをしていない案件数
         *  s.id is null 誰も応募していない
         */
        Integer approvedSubscribers = jdbcTemplate.queryForObject(
                SQL_APPROVED_SUBSCRIBERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );

        /**
         * 承認済みの指名案件
         * ただし、オファー中のみ（ステータスが変更されればTODOとして知らせる必要がない為）
         */
        Integer approvedOffers = jdbcTemplate.queryForObject(
                SQL_APPROVED_OFFERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );
        int approvedJobs = approvedSubscribers + approvedOffers;

        /***********************************************************************
         * 未読メッセージ
         ***********************************************************************/

        /**
         * 未読メッセージ数
         */
        Integer unreadMessages = jdbcTemplate.queryForObject(
                SQL_UNREAD_MESSAGES,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );

        /***********************************************************************
         * 選考可能案件
         ***********************************************************************/

        /**
         * 選考可能な募集案件数
         * 応募者ステータスが応募中か検討中のみ
         *  s.subscriber_status = 0, 3
         */
        Integer unselectSubscribers = jdbcTemplate.queryForObject(
                SQL_UNSELECT_SUBSCRIBERS,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );

        /**
         * 選考可能な指名案件数
         */
        /*
        Integer unselectOffers = jdbcTemplate.queryForObject(
                SQL_UNSELECT_OFFERS,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );

         */

        /***********************************************************************
         * 未決済案件
         ***********************************************************************/

        /**
         * 未決済募集案件数
         */
        Integer unsettleSubscribers = jdbcTemplate.queryForObject(
                SQL_UNSETTLE_SUBSCRIBERS,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );

        /**
         * 未決済指名案件数
         */
        Integer unsettleOffers = jdbcTemplate.queryForObject(
                SQL_UNSETTLE_OFFERS,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );
        int unsettleJobs = unsettleSubscribers + unsettleOffers;

        /***********************************************************************
         * 稼働日が近い案件
         ***********************************************************************/

        /**
         * 稼働日が近い募集案件数
         */
        Integer startNearlySubscribers = jdbcTemplate.queryForObject(
                SQL_LIMIT_NEARLY_SUBSCRIBERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );

        /**
         * 稼働日が近い指名案件
         */
        Integer startNearlyOffers = jdbcTemplate.queryForObject(
                SQL_LIMIT_NEARLY_OFFERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );
        int startNearlyJobs = startNearlySubscribers + startNearlyOffers;

        /***********************************************************************
         * キャスト
         ***********************************************************************/

        /**
         * 完了していて評価未入力の案件数
         */
        Integer finishSubscribers = jdbcTemplate.queryForObject(
                SQL_FINISH_SUBSCRIBERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );

        /**
         * 完了していて評価未入力の案件数
         */
        Integer finishOffers = jdbcTemplate.queryForObject(
                SQL_FINISH_OFFERS,
                new MapSqlParameterSource().addValue("clientId", id).addValue("current", current),
                Integer.class
        );
        int finishJobs = finishSubscribers + finishOffers;

        Integer unreadCastRecommend = jdbcTemplate.queryForObject(
                SQL_UNREAD_CAST_RECOMMENDS,
                new MapSqlParameterSource().addValue("clientId", id),
                Integer.class
        );

        ClientToDoDto todo = new ClientToDoDto(
                approvedJobs > 0,
                unreadMessages > 0,
                unselectSubscribers > 0,
                unsettleJobs > 0,
                startNearlyJobs > 0,
                finishJobs > 0,
                unreadCastRecommend > 0
        );

        return todo;
    }
}
