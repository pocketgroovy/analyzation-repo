package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.JobSearchPagingRepository;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseClientJobListDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by k-kato on 2017/02/10.
 */
@Repository
public class JobSearchPagingRepositoryImpl implements JobSearchPagingRepository{

	@Autowired
	CciProperties cciProperties;


    //ベースSQL（選択句）
    private static final String SQL_SELECT_BASE =
            "SELECT DISTINCT " +
                    "j.* ";

    private static final String SQL_SETTLEMENT_ORDER_BASE =
            "SELECT so.status FROM settlement_order so " +
                    "WHERE so.job_id = :jobId ";

    private static final String SQL_OFFER_ITEM_BASE =
            "SELECT oi.* FROM offer_item oi " +
                    "WHERE oi.job_id = :jobId ";

    //ベースSQL（カウント選択句）
    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT j.id) ";

    //検索ベースＳＱＬ（結合句）
    private static final String SQL_FROM_BASE =
            "FROM job j " ;

    //検索ベースＳＱＬ（条件句）
    private static final String SQL_WHERE_BASE =
            "WHERE j.recruitment_start_datetime < NOW() AND j.recruitment_end_datetime > NOW() AND j.approval_status = 2 ";

    private static final String SQL_JOIN_AGENCYCODE_BASE = "INNER JOIN user u ON j.client_id = u.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id ";

    private static final String SQL_JOIN_NOT_AGENCYCODE_BASE = "INNER JOIN user u ON j.client_id = u.id ";
    
    private static final String SQL_JOIN_ALLIANCE_TAG = " LEFT OUTER JOIN alliance_genre_tag agt ON u.alliance_id = agt.alliance_id LEFT OUTER JOIN (SELECT tag_id FROM user_genre_tag ugt INNER JOIN model m ON m.user_id = ugt.user_id WHERE m.profile_code = :profileCode AND ugt.status = 1 ) ut ON ut.tag_id = agt.tag_id ";

    private static final String SQL_ADMIN_SELECT_COUNT_BASE_START = "SELECT COUNT(DISTINCT j.id) ";

    private static final String SQL_ADMIN_SELECT_BASE =
            "SELECT Distinct " +
            		"j.id, " +
            		"j.job_name, " +
            		"j.job_type, " +
            		"j.approval_status, " +
            		"j.client_name, " +
            		"j.applicant_count, " +
            		"j.recruitment_start_datetime, " +
            		"j.recruitment_end_datetime, " +
            		"j.work_start_datetime, " +
            		"j.pass_level, " +
            		"j.client_id, " +
            		"u.type_id, " +
            		"a.name as agency_name, " +
            		"c.agency_id, " +
    				"c.corporate_abbreviation, " +
                    "c.usage_corporate_abbreviation, " +
                    "al.name AS alliance_name, " +                    
                    "u.alliance_indification_code AS alliance_indification_code, " +
                    "u.alliance_id AS alliance_id, " +
            		"a.code as agency_code, " +
					"j.service_cast_fee, " +
					"CASE " +
					"WHEN cps.id IS NOT NULL THEN 1 " +
					"WHEN pps.id IS NOT NULL THEN 1 " +
					"ELSE 0 " +
					"END AS is_paid_job, " +
					"j.recommend_level "
    				;


    private static final String SQL_ADMIN_FROM_BASE =
            "FROM job j " +
            		"LEFT JOIN client c on j.client_id = c.user_id " +
            		"LEFT JOIN user u on c.user_id = u.id " +
            		"LEFT JOIN settlement_order s on j.id = s.job_id " +
            		"LEFT JOIN alliance al on u.alliance_id = al.id " +
            		"LEFT JOIN agency a ON c.agency_id = a.id " +
					"LEFT JOIN cast_payment_statement cps ON cps.settlement_id = s.order_id " +
					"LEFT JOIN prod_payment_statement pps ON pps.payment_id = s.order_id  "
            		;

    private static final String SQL_ADMIN_WHERE_BASE =
            "WHERE j.job_type = 0 ";


    /*
     * クライアント画面用定数
     * */
    private static final String SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_BASE =
            "(SELECT " +
            		" DISTINCT s.job_id AS job_id, " +
            		" (CASE WHEN MIN(m.read_flg)=0 THEN 1 ELSE 0 END) AS unread_flg " +
            		" FROM subscriber s LEFT JOIN message m ON s.id = m.subscriber_id " +
            		"WHERE s.job_id IN (SELECT DISTINCT id FROM job WHERE client_id =  "
            		;

    private static final String SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_END =
    		") AND (m.receiver_type = 1 OR (m.sender_type = 3 AND m.receiver_type IN (2, 4, 5, 6, 7))) GROUP BY s.job_id) as s_message ";

    // 決済ステータス:settlement_order_idの合計がNULLでなければ決済済みと判定
    private static final String SQL_SUB_SUBSCRIBER_CLIENT_SELECT_BASE =
            "(SELECT " +
            		" DISTINCT s.job_id AS job_id, " +
            		" IF(count(s.settlement_order_id IS null),1,0) AS unrated, " +
            		" IF(SUM(s.settlement_order_id) IS NULL,0,1) AS settlement_order_status " +
            		" FROM subscriber s " +
            		"WHERE s.job_id IN (SELECT DISTINCT id FROM job WHERE client_id =  "
            		;

    private static final String SQL_SUB_SUBSCRIBER_CLIENT_SELECT_END =
    		") AND s.subscriber_status != 1 GROUP BY s.job_id) as ss ";

    private static final String SQL_SUB_OFFER_MESSAGE_SELECT_BASE =
    		"(SELECT " +
    				"DISTINCT o.job_id AS job_id, "
    				+ "(CASE WHEN MIN(m.read_flg)=0 THEN 1 ELSE 0 END) AS unread_flg "
    				+ "FROM offer o LEFT JOIN message m on o.id = m.offer_id "
    				+ "WHERE o.job_id in (SELECT DISTINCT id FROM job WHERE client_id = "
    		;

    private static final String SQL_SUB_OFFER_MESSAGE_SELECT_END =
    		") AND (m.receiver_type = 1 OR (m.sender_type = 3 AND m.receiver_type IN (2, 4, 5, 6, 7))) GROUP BY o.job_id) as o_message ";

    private static final String SQL_SUB_OFFER_MESSAGE_ENTERPRISE_SELECT_END =
    		") AND (m.receiver_type = 1 OR (m.sender_type = 3 AND m.receiver_type IN (2, 4, 5, 6, 7)) OR (m.sender_type = 2 AND m.receiver_type IN (3, 8))) GROUP BY o.job_id) as o_message ";

    // 決済ステータス:settlement_order_idの合計がNULLでなければ決済済みと判定
    private static final String SQL_SUB_OFFER_CLIENT_SELECT_BASE =
    		"(SELECT " +
    				"DISTINCT o.job_id AS job_id, "
    				+ "IF(count(o.settlement_order_id IS null),1,0) AS unrated, "
    				+ "IF(SUM(o.settlement_order_id) IS NULL,0,1) AS settlement_order_status "
    				+ "FROM offer o "
    				+ "WHERE o.job_id in (SELECT DISTINCT id FROM job WHERE client_id = "
    		;

    private static final String SQL_SUB_OFFER_CLIENT_SELECT_END =
    		") GROUP BY o.job_id) as oo ";

    private static final String SQL_CLIENT_SELECT_BASE =
    		"SELECT " +
    				"DISTINCT j.id,  " +
                    "j.version, " +
                    "j.client_id, " +
    				"j.job_name, " +
    				"j.job_token, " +
    				"j.approval_status, " +
//                    "j.approval_notes, " +
    				"j.job_type, " +
//    				"j.client_name, " +
    				"j.register_datetime, " +
    				"j.recruitment_start_datetime, " +
    				"j.recruitment_end_datetime, " +
//                    "j.selection_method, " +
    				"j.selection_announcement, " +
    				"j.work_start_datetime, " +
                    "j.work_end_datetime, " +
//                    "j.work_meeting_datetime, " +
    				"j.report_flag, " +
                    "j.main_img, " +
                    "j.delete_flg," +
    				"cs.account_type AS client_account_type, " +
    				"cs.payment_type AS client_payment_type, " +
    				"CASE job_type " +
    				"WHEN 0 THEN IF(s_message.unread_flg,1,0) " +
    				"ELSE IF(o_message.unread_flg,1,0) " +
    				"END AS has_unread_message, " +
//    				"CASE job_type " +
//    				"WHEN 0 THEN IF(ss.unrated ,0,1) " +
//    				"ELSE IF(oo.unrated ,0,1) " +
//    				"END AS unrated_flag, " +
    				"CASE job_type " +
    				"WHEN 0 THEN IFNULL(s_number.number,0) " +
    				"ELSE IFNULL(o_number.number,0) " +
    				"END AS subscriber_number, " +
    				"CASE job_type " +
    				"WHEN 0 THEN IFNULL(ss.settlement_order_status,0) " +
    				"ELSE IFNULL(oo.settlement_order_status,0) " +
    				"END AS settlement_order_status, " +
//            		"j.img1, " +
//            		"j.img1_caption, " +
//            		"j.img2, " +
//            		"j.img2_caption, " +
//            		"j.img3, " +
//            		"j.img3_caption, " +
//            		"j.free_question1, " +
//            		"j.free_question2, " +
//            		"j.free_question3, " +
//            		"j.free_question4, " +
//            		"j.free_question5, " +
//            		"j.picture1_caption, " +
//            		"j.picture2_caption, " +
//            		"j.client_details, " +
            		"j.applicant_count, " +
//            		"j.url, " +
//            		"j.catch_copy, " +
//            		"j.job_details, " +
//            		"j.notes, " +
//            		"o.image_usage_no_limit, " +
//            		"o.image_usage_start, " +
//            		"o.image_usage_end, " +
//            		"o.accepts_suggestions, " +
//            		"o.contention_scope, " +
//            		"o.contention_start, " +
//            		"o.contention_end, " +
//            		"o.information_release, " +
//            		"o.information_place, " +
//            		"CASE o.sns_usage WHEN 0 THEN o.sns_usage WHEN 1 THEN o.sns_usage ELSE 3 END AS sns_usage, " +
//            		"o.sns_url, " +
//            		"j.work_details, " +
//            		"j.work_place, " +
//            		"j.work_address, " +
            		"j.work_prefecture_id, " +
//            		"j.appearance_fee, " +
//            		"j.recruitment_age_min, " +
//            		"j.recruitment_age_max, " +
//            		"j.recruitment_notes, " +
//            		"so.payment_type AS settlement_order_payment_type, " +
//            		"so.account_type AS settlement_order_account_type, " +
            		"j.open_flag, " +
//            		"j.genre, " +
            		"IF(s_unjudge_flag.subscriber_unjouge_flag = 1,1,0) AS subscriber_unjouge_flag, " +
            		"IF(s_unsettlement_flag.subscriber_unsettlement_flag = 1,1,0) AS subscriber_unsettlement_flag, " +
            		"IF(s_failure_flag.subscriber_failure_flag = 1,1,0) AS subscriber_failure_flag, " +
            		"IF(o_inoffer_flag.offer_inoffer_flag = 1,1,0) AS offer_inoffer_flag, " +
            		"IF(o_failure_flag.offer_failure_flag = 1,1,0) AS offer_failure_flag, " +
            		"IF(o_unsettlement_flag.offer_unsettlement_flag = 1,1,0) AS offer_unsettlement_flag, " +
            		"IF(o_paied_flag.offer_paied_flag = 1,1,0) AS offer_paied_flag, " + 
            		"j.main, " +
            		"j.offer_type " +
//            		"j.work_date_status, " +
//            		"j.candidate_work_start_date1, " +
//            		"j.candidate_work_end_date1, " +
//            		"j.candidate_work_start_date2, " +
//            		"j.candidate_work_end_date2, " +
//            		"j.candidate_work_start_date3, " +
//            		"j.candidate_work_end_date3, " +
//            		"j.weather_condition, " +
//            		"j.in_bad_condition, " +
//            		"j.client_preparation, " +
//            		"j.client_preparation_detail, " +
//            		"j.cast_preparation, " +
//            		"j.cast_preparation_detail, " +
//            		"j.gender, " +
//            		"j.movie_caption, " +
//            		"j.sns_account, " +
//            		"j.sns_account_name, " +
//            		"o.sns_post_count, " +
//            		"o.sns_post_condition, " +
//            		"o.sns_post_condition_detail, " +
//            		"o.competitive_exclusion_limit, " +
//            		"o.copyrighted_matterial_place_detail, " +
//                    "o.copyrighted_matterial_limit "
					", cr_number.number AS cast_recommend_number "
    				;

    private static final String SQL_CLIENT_FROM_BASE =
            "FROM job j LEFT JOIN "
            + "settlement_order so ON j.id = so.job_id LEFT JOIN "
//            + "offer_item o ON j.id = o.job_id LEFT JOIN "
            + "client_settlement cs ON j.client_id = cs.client_id LEFT JOIN ";

    private static final String SQL_CLIENT_FROM_USER = 
            " LEFT JOIN offer jo on jo.job_id = j.id  LEFT JOIN user ou on ou.id = jo.receiver_id LEFT JOIN subscriber js on js.job_id = j.id  LEFT JOIN user su on su.id = js.model_id ";

    private static final String SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_BASE =
    		"LEFT JOIN (SELECT job_id, COUNT(id) AS number FROM subscriber WHERE job_id IN (SELECT DISTINCT id FROM job WHERE client_id =  ";
    private static final String SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_END =
    		") GROUP BY job_id) AS s_number ON j.id = s_number.job_id ";

	//HBLAB 20210527 Add count unread cast recommend query
	private static final String SQL_CLIENT_FROM_CAST_RECOMMEND_NUMBER_BASE =
			" LEFT JOIN (SELECT job_id, COUNT(1) AS number FROM cast_recommend WHERE job_id IN (SELECT DISTINCT id FROM job WHERE client_id =  ";
	private static final String SQL_CLIENT_FROM_CAST_RECOMMEND_NUMBER_END =
			") GROUP BY job_id) AS cr_number ON j.id = cr_number.job_id ";

    private static final String SQL_CLIENT_FROM_OFFER_NUMBER_BASE =
    		"LEFT JOIN (SELECT job_id, COUNT(id) AS number, IF(status IN (6,7) = COUNT(id),1,0) AS offer_inoffer_flag, IF(status IN (3,4) = COUNT(id),1,0) AS offer_failure_flag, IF(status = 8,1,0) AS offer_unsettlement_flag, IF(status = 10,1,0) AS offer_paied_flag FROM offer WHERE job_id IN (SELECT DISTINCT id FROM job WHERE client_id =  ";
    private static final String SQL_CLIENT_FROM_OFFER_NUMBER_END =
    		") GROUP BY job_id) AS o_number ON j.id = o_number.job_id ";

    private static final String SQL_SUBSCRIBER_UNJUDGE_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS subscriber_unjouge_flag FROM subscriber WHERE (subscriber_status = 0 OR subscriber_status = 3) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_SUBSCRIBER_UNJUDGE_FLAG_END =
            ") GROUP BY job_id) AS s_unjudge_flag ON j.id = s_unjudge_flag.job_id ";

    private static final String SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS subscriber_unsettlement_flag FROM subscriber WHERE subscriber_status = 2 AND settlement_order_id IS NULL AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_END =
            ") GROUP BY job_id) AS s_unsettlement_flag ON j.id = s_unsettlement_flag.job_id ";

    private static final String SQL_SUBSCRIBER_FAILURE_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS subscriber_failure_flag FROM subscriber s1 WHERE subscriber_status = 4 AND NOT EXISTS(SELECT * FROM subscriber s2 WHERE subscriber_status<> 4 AND s2.job_id = s1.job_id) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_SUBSCRIBER_FAILURE_FLAG_END =
            ") GROUP BY job_id) AS s_failure_flag ON j.id = s_failure_flag.job_id ";

    private static final String SQL_SUBSCRIBER_GROUP_MESSAGE_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS subscriber_group_message_flag FROM subscriber WHERE subscriber_status IN (1, 2, 3) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_SUBSCRIBER_GROUP_MESSAGE_FLAG_END =
            ") GROUP BY job_id) AS s_group_message_flag ON j.id = s_group_message_flag.job_id ";

    private static final String SQL_OFFER_INOFFER_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS offer_inoffer_flag FROM offer o1 WHERE status IN(0,1,2,3,4,5,6,7) AND NOT EXISTS(SELECT * FROM offer o2 WHERE status IN (8,9,10) AND o2.job_id = o1.job_id) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_OFFER_INOFFER_FLAG_END =
            ") GROUP BY job_id) AS o_inoffer_flag ON j.id = o_inoffer_flag.job_id ";
    
    private static final String SQL_OFFER_FAILURE_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS offer_failure_flag FROM offer o1 WHERE (status = 2 OR status = 3 OR status = 4) AND NOT EXISTS(SELECT * FROM offer o2 WHERE status <> 2 AND status <> 3 AND status <> 4 AND o2.job_id = o1.job_id) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_OFFER_FAILURE_FLAG_END =
            ") GROUP BY job_id) AS o_failure_flag ON j.id = o_failure_flag.job_id ";
    
    private static final String SQL_OFFER_UNSETTLEMENT_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS offer_unsettlement_flag FROM offer WHERE status = 8 AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_OFFER_UNSETTLEMENT_FLAG_END =
            ") GROUP BY job_id) AS o_unsettlement_flag ON j.id = o_unsettlement_flag.job_id ";
    
    private static final String SQL_OFFER_PAIED_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS offer_paied_flag FROM offer WHERE status = 10 AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_OFFER_PAIED_FLAG_END =
            ") GROUP BY job_id) AS o_paied_flag ON j.id = o_paied_flag.job_id ";

    private static final String SQL_OFFER_GROUP_MESSAGE_FLAG_BASE =
            "LEFT JOIN (SELECT job_id, 1 AS offer_group_message_flag FROM offer WHERE status IN (7, 8, 9, 10) AND job_id IN (SELECT DISTINCT id FROM job WHERE client_id = ";
    private static final String SQL_OFFER_GROUP_MESSAGE_FLAG_END =
            ") GROUP BY job_id) AS o_group_message_flag ON j.id = o_group_message_flag.job_id ";

    private static final String SQL_CLIENT_WHERE_BASE =
            "WHERE j.delete_flg = false AND j.client_id = ";

    private static final String SQL_SELECT_CLIENT_COUNT_BASE_START = "SELECT COUNT(DISTINCT j.id) FROM job j WHERE j.delete_flg = false AND j.client_id = ";
    private static final String SQL_SELECT_CLIENT_COUNT_BASE_FOR_CLIENT = "SELECT COUNT(DISTINCT j.id) FROM job j LEFT JOIN offer jo on jo.job_id = j.id  LEFT JOIN user ou on ou.id = jo.receiver_id LEFT JOIN subscriber js on js.job_id = j.id  LEFT JOIN user su on su.id = js.model_id WHERE j.delete_flg = false AND j.client_id = ";

    private static final String SQL_OFFER_CASTS = "SELECT receiver_id FROM offer WHERE job_id = :jobId";

    private static final String SQL_ENTERPRISE_CLIENT_SELECT_BASE =
    "SELECT " +
            "DISTINCT j.id,  " +
            "j.version, " +
            "j.client_id, " +
            "j.job_name, " +
            "j.job_token, " +
            "j.approval_status, " +
            "j.job_type, " +
            "j.register_datetime, " +
            "j.recruitment_start_datetime, " +
            "j.recruitment_end_datetime, " +
            "j.selection_announcement, " +
            "j.work_start_datetime, " +
            "j.work_end_datetime, " +
            "j.report_flag, " +
            "j.main_img, " +
            "j.delete_flg, " +
            "cs.account_type AS client_account_type, " +
            "cs.payment_type AS client_payment_type, " +
            "CASE job_type " +
            "WHEN 0 THEN IF(s_message.unread_flg,1,0) " +
            "ELSE IF(o_message.unread_flg,1,0) " +
            "END AS has_unread_message, " +
            "CASE job_type " +
            "WHEN 0 THEN IFNULL(s_number.number,0) " +
            "ELSE IFNULL(o_number.number,0) " +
            "END AS subscriber_number, " +
            "CASE job_type " +
            "WHEN 0 THEN IFNULL(ss.settlement_order_status,0) " +
            "ELSE IFNULL(oo.settlement_order_status,0) " +
            "END AS settlement_order_status, " +
            "j.applicant_count, " +
            "j.work_prefecture_id, " +
            "j.open_flag, " +
            "IF(s_unjudge_flag.subscriber_unjouge_flag = 1,1,0) AS subscriber_unjouge_flag, " +
            "IF(s_unsettlement_flag.subscriber_unsettlement_flag = 1,1,0) AS subscriber_unsettlement_flag, " +
            "IF(s_failure_flag.subscriber_failure_flag = 1,1,0) AS subscriber_failure_flag, " +
            "IF(s_group_message_flag.subscriber_group_message_flag = 1,1,0) AS subscriber_group_message_flag, " +
            "IF(o_inoffer_flag.offer_inoffer_flag = 1,1,0) AS offer_inoffer_flag, " +
            "IF(o_failure_flag.offer_failure_flag = 1,1,0) AS offer_failure_flag, " +
            "IF(o_unsettlement_flag.offer_unsettlement_flag = 1,1,0) AS offer_unsettlement_flag, " +
            "IF(o_paied_flag.offer_paied_flag = 1,1,0) AS offer_paied_flag, " + 
            "IF(o_group_message_flag.offer_group_message_flag = 1,1,0) AS offer_group_message_flag, " + 
            "j.main, " +
            "j.offer_type "
            ;

	private static final String SQL_JOIN_OFFER_ITEM = "LEFT JOIN offer_item o on j.id = o.job_id ";

	private StringBuilder queryJob = new StringBuilder("SELECT j.*, c.user_id ,\n" +
			"       cs.payment_type,\n" +
			"       cs.account_type,\n" +
			"       so.account_type,\n" +
			"       so.payment_type,\n" +
			"       so.status,\n" +
			"       so.order_id, so.transaction_datetime ,\n" +
			"       oi.*\n" +
			"FROM job j\n" +
			"INNER JOIN client c ON j.client_id = c.user_id\n" +
			"LEFT JOIN client_settlement cs ON cs.client_id = c.user_id\n" +
			"LEFT JOIN\n" +
			"  (SELECT order_id,\n" +
			"          account_type,\n" +
			"          payment_type,\n" +
			"          status,\n" +
			"          transaction_datetime,\n" +
			"          job_id\n" +
			"   FROM settlement_order\n" +
			"   WHERE job_id = ");

	private StringBuilder queryJobById = new StringBuilder(" LIMIT 1) AS so ON so.job_id = j.id\n" +
			"LEFT JOIN offer_item oi ON oi.job_id = j.id\n" +
			"WHERE j.id = ");

	private StringBuilder querySubcriberByJobId = new StringBuilder("SELECT s.job_id, s.subscriber_status,\n" +
			"       s.settlement_order_id\n" +
			"FROM subscriber s\n" +
			"WHERE s.job_id = ");

	private StringBuilder queryOfferByJobId = new StringBuilder("SELECT u.id,\n" +
			"       u.name,\n" +
			"       m.profile_code,\n" +
			"       m.bms_image_hash1,\n" +
			"       o.status\n" +
			"FROM offer o\n" +
			"INNER JOIN user u ON o.receiver_id = u.id\n" +
			"INNER JOIN model m ON m.user_id = u.id\n" +
			"WHERE o.job_id = ");

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcTemplate pjdbcTemplate;

    private Connection conn = null;

    @Autowired
    ModelRepository modelRepository;

	@Override
	public Page<JobClientLightDto> getAdminJobsLightPage(
			String sortColumn,
			String order,
			Byte requestNum,
			Pageable pageable,
			String clientName,
			String kanaClientName,
			String agentCode,
			String jobName,
			String jobId,
			String clientTypeId) {
		Objects.requireNonNull(pageable);
		Integer count = jdbcTemplate.queryForObject(
				createJobSql(sortColumn,order,requestNum, -1, -1, true, clientName, kanaClientName, agentCode, jobName, jobId, clientTypeId),
				getJobPageParameter(sortColumn, -1, -1),
				Integer.class);

		List<JobClientLightDto> list = jdbcTemplate.query(
				createJobSql(sortColumn, order,requestNum, (int) pageable.getOffset(), pageable.getPageSize(), false, clientName, kanaClientName, agentCode, jobName, jobId, clientTypeId),
				getJobPageParameter(sortColumn, (int) pageable.getOffset(), pageable.getPageSize()),
				(rs, rowNum) -> {
					return new JobClientLightDto(
							new JobLightDto (
									rs.getLong("id"),
									rs.getString("job_name"),
									rs.getByte("job_type"),
									rs.getByte("approval_status"),
									rs.getLong("client_id"),
									rs.getString("client_name"),
									rs.getString("agency_name"),
									rs.getShort("applicant_count"),
									rs.getTimestamp("recruitment_start_datetime"),
									rs.getTimestamp("recruitment_end_datetime"),
									rs.getTimestamp("work_start_datetime"),
									rs.getShort("pass_level"),
									rs.getString("service_cast_fee") == null ? null : rs.getFloat("service_cast_fee"),
									rs.getByte("is_paid_job") != 0,
									rs.getByte("recommend_level")
							),new ClientLightDto(
							rs.getLong("client_id"),
							rs.getByte("type_id"),
							rs.getString("client_name"),
							rs.getString("alliance_name"),
							rs.getLong("agency_id"),
							rs.getString("agency_name"),
							rs.getByte("usage_corporate_abbreviation"),
							rs.getString("corporate_abbreviation")
					));
				});
		return new PageImpl(list, pageable, count);
	}

    /**
     * 条件検索SQL作成
     * @param prefectureId
     * @param sortColumn
     * @return SQL
     */
    private String createJobSql(
            String sortColumn,
            String order,
            Byte requestNum,
            int startLimit,
            int endLimit,
            boolean isCount,
            String clientName,
            String kanaClientName,
            String agentCode,
            String jobName,
            String jobId,
            String clientTypeId
    ) {

    	if (jobId != null && jobId.equals("0")){
    		jobId = null;
    	}

        String sql = SQL_ADMIN_SELECT_BASE;

        if(isCount == true){
            sql = SQL_ADMIN_SELECT_COUNT_BASE_START;
        }

        sql += SQL_ADMIN_FROM_BASE;

        sql += SQL_ADMIN_WHERE_BASE;

        String sqlPlus ="";

        if(requestNum != null){
        	switch(requestNum){

                case (byte) 1:
                    sqlPlus = "AND j.approval_status = " + requestNum + " ";
                    sql += sqlPlus;
                    break;
                case (byte) 2:
                    sqlPlus = "AND j.approval_status = " + requestNum + " AND j.recruitment_start_datetime >= now() ";
                    sql += sqlPlus;
                    break;
                case (byte) 3:
                    sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() ";
                    sql += sqlPlus;
                    break;
                case (byte) 4:
                    sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_end_datetime <= now() ";
                    sql += sqlPlus;
                    break;
                case (byte) 5:
                    sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.DENIAL + " ";
                    sql += sqlPlus;
                    break;
                case (byte) 6:
                    sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.BLOCK + " ";
                    sql += sqlPlus;
                    break;

				// 下書き
				case (byte)7:
					sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.UNAPPROVED + " ";
					sql += sqlPlus;
					break;

                default:
                    sqlPlus = "AND j.approval_status >= " + Constants.Job.ApprovalStatus.APPLYING + " ";
                    sql += sqlPlus;
                    break;
        	}
        } else {
        	sql += "AND j.approval_status >= 1 ";
        }

        List<String> params = new ArrayList<String>();
        int param_null_check = 0;
        if(clientName != null || kanaClientName != null || agentCode != null || jobName != null || jobId != null){
        	param_null_check++;
        	sqlPlus = "AND ( ";
        	sql += sqlPlus;
        }

        if(clientName != null && clientName != ""){
        	sqlPlus = "j.client_name LIKE ? " ;
        	sql += sqlPlus;
        	params.add(clientName);
        	param_null_check++;
        }
        if(kanaClientName != null && kanaClientName != ""){
        	if(param_null_check > 1){
        		sql += "OR ";
        	}
        	sqlPlus = "u.kana LIKE ? " ;
        	sql += sqlPlus;
        	params.add(kanaClientName);
        	param_null_check++;
        }
        if(agentCode != null && agentCode != ""){
        	if(param_null_check > 1){
        		sql += "OR ";
        	}
        	sqlPlus = "a.code LIKE ? " ;
        	sql += sqlPlus;
        	params.add(agentCode);
        	param_null_check++;
        }
        if(jobName != null && jobName != ""){
        	if(param_null_check > 1){
        		sql += "OR ";
        	}
        	sqlPlus = "j.job_name LIKE ? " ;
        	sql += sqlPlus;
        	params.add(jobName);
        	param_null_check++;
        }
        if(jobId != null && jobId != ""){
        	if(param_null_check > 1){
        		sql += "OR ";
        	}
        	sqlPlus = "j.id LIKE ? " ;
        	sql += sqlPlus;
        	params.add(jobId);
        	param_null_check++;
        }
        if(clientTypeId != null){
            if(param_null_check > 1){
        		sql += "AND ";
        	}
        	sqlPlus = "u.type_id LIKE ? ";
            sql += sqlPlus;
            params.add(clientTypeId);
            param_null_check++;
        }

        if(param_null_check > 0){
    		sql += ") ";
    	}

        if (!isCount){
        	sql += "GROUP BY j.id ";
        }



        if (sortColumn != null) {
        	switch(sortColumn){
        	case "name":
        		sql += "ORDER BY j.job_name ";
        		break;
        	case "startdate":
        		sql += "ORDER BY j.recruitment_start_datetime ";
        		break;
        	case "enddate":
        		sql += "ORDER BY j.recruitment_end_datetime ";
        		break;
        	case "wstartdate":
        		sql += "ORDER BY j.work_start_datetime ";
        		break;
        	default:
        		sql += "ORDER BY j.id ";
        		break;
        	}
        } else{
        	sql += "ORDER BY j.id ";
        }

        if (order != null){
        	switch(order){
        	case "desc":
        		sql += "DESC ";
        		break;
        	case "DESC":
        		sql += "DESC ";
        		break;
        	default:
        		sql += "ASC ";
        		break;
        	}
        } else {
        	sql += "ASC ";
        }

        if (startLimit > -1 && endLimit > -1){

        	sqlPlus = " LIMIT " + startLimit + ", " + endLimit + " ";
        	sql += sqlPlus;
        }

        conn = DataSourceUtils.getConnection(pjdbcTemplate.getDataSource());

        try {
			PreparedStatement pstmt = conn.prepareStatement(sql);
			if(param_null_check > 0){
				String param = null;
				for(int i=0; i < params.size(); i++){
					param = params.get(i);
					if(param != null && !param.isEmpty()){
						param = "%" + param + "%";
						pstmt.setString((i+1), param);
					}
				}
				sql = getRegexSQL(pstmt.toString());
			}
		} catch (SQLException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}

        return sql;
    }

    /**
     * 条件検索パラメータ取得
     * @param prefectureId
     * @param sortColumn
     * @return
     */
    private ImmutableMap<String, Object> getJobPageParameter(
            String sortColumn,
            int startLimit,
            int endLimit
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (startLimit > -1 && endLimit > -1){
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }
        return builder.build();
    }



    /**
     *  クライアント：募集案件管理
     */
    @Override
    public Page<ClientJobListDto> getClientJobsPage(
            String sortColumn,
            String order,
            Byte requestNum,
            PageRequest pageable,
            Long clientId,
            Byte jobType,
            String searchValue,
            Byte searchType) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(
        		createClientJobSql(sortColumn,order,requestNum, -1, -1, true, clientId, jobType, searchValue, searchType),
        		getJobPageParameter(sortColumn, -1, -1),
                Integer.class);

            List<ClientJobListDto> list = jdbcTemplate.query(
            		createClientJobSql(sortColumn, order,requestNum, (int) pageable.getOffset(), pageable.getPageSize(), false, clientId, jobType, searchValue, searchType),
            		getJobPageParameter(sortColumn, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
                        return new ClientJobListDto(
                                rs.getLong("id"),
                                rs.getLong("version"),
                                rs.getLong("client_id"),
                                rs.getString("job_token"),
                                rs.getString("job_token"),
                                rs.getString("job_name"),
                                rs.getByte("job_type"),
                                rs.getByte("approval_status"),
//                                rs.getString("approval_notes"),
                                rs.getTimestamp("register_datetime"),
                                rs.getTimestamp("recruitment_start_datetime"),
                                rs.getTimestamp("recruitment_end_datetime"),
//                                rs.getString("selection_method"),
                                rs.getTimestamp("selection_announcement"),
                                rs.getTimestamp("work_start_datetime"),
                                rs.getTimestamp("work_end_datetime"),
//                                rs.getTimestamp("work_meeting_datetime"),
                                rs.getByte("client_account_type"),
                                rs.getString("main_img"),
//                                rs.getString("client_name"),
                                rs.getBoolean("has_unread_message"),
//                                rs.getBoolean("unrated_flag"),
                                rs.getByte("report_flag"),
                        		rs.getByte("settlement_order_status"),
                                rs.getInt("subscriber_number"),
//                                rs.getString("img1"),
//                                rs.getString("img1_caption"),
//                                rs.getString("img2"),
//                                rs.getString("img2_caption"),
//                                rs.getString("img3"),
//                                rs.getString("img3_caption"),
//                                rs.getString("free_question1"),
//                                rs.getString("free_question2"),
//                                rs.getString("free_question3"),
//                                rs.getString("free_question4"),
//                                rs.getString("free_question5"),
//                                rs.getString("picture1_caption"),
//                                rs.getString("picture2_caption"),
//                                rs.getString("client_details"),
                                rs.getShort("applicant_count"),
//                                rs.getString("url"),
//                                rs.getString("catch_copy"),
//                                rs.getString("job_details"),
//                                rs.getString("notes"),
//                                rs.getBoolean("image_usage_no_limit"),
//                                rs.getTimestamp("image_usage_start"),
//                                rs.getTimestamp("image_usage_end"),
//                                rs.getBoolean("accepts_suggestions"),
//                                rs.getString("contention_scope"),
//                                rs.getTimestamp("contention_start"),
//                                rs.getTimestamp("contention_end"),
//                                rs.getTimestamp("information_release"),
//                                rs.getString("information_place"),
//                                setSnsUsage(rs.getByte("sns_usage")),
//                                rs.getByte("sns_usage"),
//                                rs.getString("sns_url"),
//                                rs.getString("work_details"),
//                                rs.getString("work_place"),
//                                rs.getString("work_address"),
                                rs.getString("work_prefecture_id"),
//                                rs.getInt("appearance_fee"),
//                                rs.getByte("recruitment_age_min"),
//                                rs.getByte("recruitment_age_max"),
//                                rs.getString("recruitment_notes"),
                                rs.getByte("client_payment_type"),
//                                rs.getByte("settlement_order_account_type"),
//                                rs.getByte("settlement_order_payment_type"),
                                rs.getByte("open_flag"),
//                                rs.getString("genre"),
                                rs.getBoolean("subscriber_unjouge_flag"),
                                rs.getBoolean("subscriber_unsettlement_flag"),
                                rs.getBoolean("subscriber_failure_flag"),
                                rs.getBoolean("offer_inoffer_flag"),
                                rs.getBoolean("offer_failure_flag"),
                                rs.getBoolean("offer_unsettlement_flag"),
                                rs.getBoolean("offer_paied_flag"),
                                rs.getString("main"),
                                rs.getInt("offer_type"),
//                                rs.getByte("work_date_status"),
//                                rs.getTimestamp("candidate_work_start_date1"),
//                                rs.getTimestamp("candidate_work_end_date1"),
//                                rs.getTimestamp("candidate_work_start_date2"),
//                                rs.getTimestamp("candidate_work_end_date2"),
//                                rs.getTimestamp("candidate_work_start_date3"),
//                                rs.getTimestamp("candidate_work_end_date3"),
//                                rs.getByte("weather_condition"),
//                                rs.getString("in_bad_condition"),
//                                rs.getString("client_preparation"),
//                                rs.getString("client_preparation_detail"),
//                                rs.getByte("cast_preparation"),
//                                rs.getString("cast_preparation_detail"),
//                                rs.getByte("gender"),
//                                rs.getString("movie_caption"),
//                                rs.getByte("sns_account"),
//                                rs.getString("sns_account_name"),
//                                rs.getInt("sns_post_count"),
//                                rs.getByte("sns_post_condition"),
//                                rs.getString("sns_post_condition_detail"),
//                                rs.getByte("competitive_exclusion_limit"),
//                                rs.getString("copyrighted_matterial_place_detail"),
//								rs.getByte("copyrighted_matterial_limit"),
//								jdbcTemplate.query(
//		                                  SQL_OFFER_CASTS,
//		                                  ImmutableMap.of("jobId", rs.getLong("id")),
//		                                  (rs1, rowNum1) -> {
//		                                      return rs1.getLong("receiver_id");
//		                                  }
//		                        )
								rs.getInt("cast_recommend_number")
                        		);
                    });

            return new PageImpl(list, pageable, count);
    }

    /**
     * 条件検索SQL作成
     * @param prefectureId
     * @param sortColumn
     * @return SQL
     */
    private String createClientJobSql(
            String sortColumn,
            String order,
            Byte requestNum,
            int startLimit,
            int endLimit,
            boolean isCount,
            Long clientId,
            Byte jobType,
            String searchValue,
            Byte searchType
    ) {

        String sql = SQL_CLIENT_SELECT_BASE;
        String subScriberMsgSql = SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_BASE;
        subScriberMsgSql += clientId + SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_END;

        String subScriberSql = SQL_SUB_SUBSCRIBER_CLIENT_SELECT_BASE;
        subScriberSql += clientId + SQL_SUB_SUBSCRIBER_CLIENT_SELECT_END;

        String offerMsgSql = SQL_SUB_OFFER_MESSAGE_SELECT_BASE;
        offerMsgSql += clientId + SQL_SUB_OFFER_MESSAGE_SELECT_END;

        String offerSql = SQL_SUB_OFFER_CLIENT_SELECT_BASE;
        offerSql += clientId + SQL_SUB_OFFER_CLIENT_SELECT_END;

        if(isCount == true){
            sql = SQL_SELECT_CLIENT_COUNT_BASE_FOR_CLIENT;
        }

        if(isCount == false){
        	sql += SQL_CLIENT_FROM_BASE;
        	sql += subScriberMsgSql + " on j.id = s_message.job_id left join ";
        	sql += subScriberSql + " on j.id = ss.job_id left join ";
        	sql += offerMsgSql + " on j.id = o_message.job_id left join ";
            sql += offerSql + " on j.id = oo.job_id ";
            sql += SQL_CLIENT_FROM_USER;
        	sql += SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_BASE + clientId + SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_END ;
        	sql += SQL_CLIENT_FROM_OFFER_NUMBER_BASE + clientId + SQL_CLIENT_FROM_OFFER_NUMBER_END;
        	sql += SQL_SUBSCRIBER_UNJUDGE_FLAG_BASE + clientId + SQL_SUBSCRIBER_UNJUDGE_FLAG_END;
        	sql += SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_BASE + clientId + SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_END;
        	sql += SQL_SUBSCRIBER_FAILURE_FLAG_BASE + clientId + SQL_SUBSCRIBER_FAILURE_FLAG_END;
        	sql += SQL_OFFER_INOFFER_FLAG_BASE + clientId + SQL_OFFER_INOFFER_FLAG_END;
        	sql += SQL_OFFER_FAILURE_FLAG_BASE + clientId + SQL_OFFER_FAILURE_FLAG_END;
        	sql += SQL_OFFER_UNSETTLEMENT_FLAG_BASE + clientId + SQL_OFFER_UNSETTLEMENT_FLAG_END;
        	sql += SQL_OFFER_PAIED_FLAG_BASE + clientId + SQL_OFFER_PAIED_FLAG_END;
        	sql += SQL_CLIENT_FROM_CAST_RECOMMEND_NUMBER_BASE + clientId + SQL_CLIENT_FROM_CAST_RECOMMEND_NUMBER_END;
        	sql += SQL_CLIENT_WHERE_BASE;
        }

        sql += clientId + " ";

        String sqlPlus ="";

        if(requestNum != null){
            switch(requestNum){
            case (byte) 1: //審査
                sqlPlus = "AND (j.approval_status = " + Constants.Job.ApprovalStatus.APPLYING + " OR j.approval_status = " + Constants.Job.ApprovalStatus.DENIAL + ") ";
                sql += sqlPlus;
                break;
            case (byte) 2: //掲載中
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() ";
                sql += sqlPlus;
                break;
            case (byte) 3: //掲載終了
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_end_datetime < now() AND j.work_end_datetime >= now() ";
                sql += sqlPlus;
                break;
            case (byte) 4: //否認
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.work_end_datetime < now() ";
                sql += sqlPlus;
                break;
            default:
                break;
            }
        }

        if(jobType != null){
        	switch(jobType){
        	case (byte)0:
        		sqlPlus = "AND j.job_type = " + Constants.Job.Jobtype.SUBSCRIBE + " ";
    			sql += sqlPlus;
        		break;
        	case (byte)1:
        		sqlPlus = "AND j.job_type = " + Constants.Job.Jobtype.OFFER + " ";
				sql += sqlPlus;
        		break;
        	default:
        		break;
        	}
        }


        if(searchValue != null && searchValue != ""){
            if(searchType == (byte)1){
                //オファー名
                sql += " AND j.job_name like '%" + searchValue + "%'";
            } else if(searchType == (byte)2){
                //オファーID（乱数）
                String tmpJobid = null;
                tmpJobid = getJobId(searchValue);
                final String compareJobId = tmpJobid;
                sql += " AND j.id = " + compareJobId + " ";

            } else if(searchType == (byte)3){
                //キャスト名
                sql += " AND (ou.name like '%" + searchValue + "%'";
                sql += " OR su.name like '%" + searchValue + "%'";
                sql += " ) ";
            }
        }

        if(isCount == false){
        	sqlPlus = "GROUP BY j.id " ;
        	sql += sqlPlus;

            if (sortColumn != null) {
            	switch(sortColumn){
            	case "registerDatetime":
            		sql += "ORDER BY j.register_datetime ";
            		break;
            	case "recruitmentEndDatetime":
            		sql += "ORDER BY j.recruitment_end_datetime ";
            		break;
            	case "workStartDatetime":
            		sql += "ORDER BY j.work_start_datetime ";
            		break;
            	case "selectionAnnouncement":
            		sql += "ORDER BY j.selection_announcement ";
            		break;
            	default:
            		sql += "ORDER BY j.register_datetime ";
            		break;
            	}
            } else{
            	sql += "ORDER BY j.register_datetime ";
            }

            if (order != null){
            	switch(order){
            	case "desc":
            		sql += "DESC ";
            		break;
            	case "asc":
            		sql += "ASC ";
            		break;
            	default:
            		sql += "DESC ";
            		break;
            	}
            } else {
            	sql += "DESC ";
            }

        }

        if (startLimit > -1 && endLimit > -1){

        	sqlPlus = " LIMIT " + startLimit + ", " + endLimit + " ";
        	sql += sqlPlus;
        }

        conn = DataSourceUtils.getConnection(pjdbcTemplate.getDataSource());

        try {
			PreparedStatement pstmt = conn.prepareStatement(sql);
			if(searchValue != null && !searchValue.isEmpty()){
				searchValue = "%" + searchValue + "%";
				pstmt.setString(1, searchValue);
				sql = getRegexSQL(pstmt.toString());
			}
		} catch (SQLException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}

        return sql;
    }

    private String getJobId(final String target){
		String result = null;
		String of_check_o = "OF00";
		String of_check_j = "JB00";
		String regex = "[1-9](.+$)";

		if (target.startsWith(of_check_o)){
            // 「OF00」から開始する文字列か
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(target);
			if (matcher.find()){
				//前方から0以外の数値を確認したら行末まで取得
				result = matcher.group(0);
            }
        } else if (target.startsWith(of_check_j)){
            // 「JB00」から開始する文字列か
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(target);
			if (matcher.find()){
				//前方から0以外の数値を確認したら行末まで取得
				result = matcher.group(0);
			}
		} else{
			//数値化できるか
			if (BigIntObfuscator.listDeobfuscate(target) != null){
				result = BigIntObfuscator.listDeobfuscate(target).toString();
			}
		}
		return result;
    }

	/**
	 *  クライアント：過去オファー案件
	 */
	@Override
	public Page<ClientJobListDto> getClientJobsPastOfferPage(
			PageRequest pageable, Long clientId, Byte searchColumn, String searchValue) {

		Objects.requireNonNull(pageable);
		Integer count = jdbcTemplate.queryForObject(
				createClientJobsPastSql(searchColumn, searchValue,-1,-1, true),
				getClientJobsPastPageParameter(clientId,-1,-1),
				Integer.class);

		List<ClientJobListDto> list = jdbcTemplate.query(
			createClientJobsPastSql(searchColumn, searchValue, (int) pageable.getOffset(), pageable.getPageSize(), false),
			getClientJobsPastPageParameter(clientId, (int) pageable.getOffset(), pageable.getPageSize()),
			(rs, rowNum) -> {
				return new ClientJobListDto(
						rs.getLong("id"),
						rs.getString("job_name"),
						rs.getByte("job_type"),
						rs.getByte("approval_status"),
						rs.getTimestamp("recruitment_start_datetime"),
						rs.getInt("appearance_fee"),
						rs.getInt("offer_type"),
						rs.getString("job_details")
				);
			});

		return new PageImpl(list, pageable, count);
	}

	/**
	 * 条件検索SQL作成
	 * @param prefectureId
	 * @param searchColumn
	 * @return SQL
	 */
	private String createClientJobsPastSql(
			Byte searchColumn,
			String searchValue,
			int startLimit,
			int endLimit,
			boolean isCount
	) {

		String sql = null;
		if (isCount) {
			sql = "SELECT count(*) ";
		} else{
			sql = "SELECT id, job_name, job_type, approval_status, recruitment_start_datetime, appearance_fee, offer_type, job_details ";
		}
		sql += "FROM job "
			+ "WHERE client_id = :clientId "
			+ "AND (approval_status > 0 AND approval_status < 4) "
			+ "AND DATE_FORMAT(register_datetime, '%Y%m') > 201807 ";

		switch(searchColumn) {
			case (byte) 1:
				sql += "AND job_name like '%" + searchValue + "%'";
				break;
			case (byte) 2:
				sql += " AND DATE_FORMAT(recruitment_start_datetime, '%Y%m') = " + searchValue;
				break;
			default:
				break;
		}

		sql += " ORDER BY recruitment_start_datetime desc";
		if (startLimit > -1 && endLimit > -1){
			sql += " LIMIT :startLimit , :endLimit ";
		}

		return sql;
	}

	/**
	 * 条件検索パラメータ取得
	 * @param cientId
	 * @return
	 */
	private ImmutableMap<String, Object> getClientJobsPastPageParameter(
			Long clientId,
			int startLimit,
			int endLimit
	) {
		ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

		if (clientId != null) {
			builder.put("clientId", clientId);
		}
		if (startLimit > -1 && endLimit > -1){
			builder.put("startLimit", startLimit);
			builder.put("endLimit", endLimit);
		}

		return builder.build();
	}


	/**
     * モデル:募集案件条件検索ページャ取得
     */
    @Override
    public Page<CastJobListNewDto> searchApplicantsJob(
            String profileCode,
            String agencyCode,
            List<Integer> offerTypeList,
            List<Integer> prefectureId,
            Long userId,
            boolean isAuditionOnly,
            String sortColumn,
            Pageable pageable,
            Long organizerId,
			boolean hasTaxCode,
			int castFeeRatio,
			boolean inProduction) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(
                createJobSearchSql(profileCode, agencyCode, offerTypeList, prefectureId, sortColumn, -1, -1, isAuditionOnly, true, organizerId),
                getJobSearchParameter(profileCode, agencyCode, prefectureId, userId, sortColumn, -1, -1),
                Integer.class);

            List<CastJobListNewDto> list = jdbcTemplate.query(
                    createJobSearchSql(profileCode, agencyCode, offerTypeList, prefectureId, sortColumn, (int) pageable.getOffset(), pageable.getPageSize(), isAuditionOnly, false, organizerId),
                    getJobSearchParameter(profileCode, agencyCode, prefectureId, userId, sortColumn, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
                        return new CastJobListNewDto(
                                BigIntObfuscator.obfuscateForJobId(rs.getLong("id"), rs.getByte("job_type")),
                                rs.getString("job_name"),
                                rs.getByte("job_type"),
                                rs.getByte("approval_status"),
                                rs.getTimestamp("recruitment_end_datetime"),
                                rs.getString("main_img"),
                                rs.getString("work_prefecture_id"),
                                rs.getByte("open_flag"),
                                rs.getString("main"),
                                rs.getInt("offer_type"),
								rs.getByte("audition_flag"), // HBLab - AnHV 2021/02/25 - Get audition_flag
								rs.getString("job_catch_copy"),
								rs.getInt("appearance_fee"),
								hasTaxCode,
								cciProperties.isStartCCInvoice(rs.getTimestamp("work_start_datetime")),
								castFeeRatio,
								inProduction
                        );
                    });
            return new PageImpl<>(list, pageable, count);
    }

    //契約に関する詳細のデータ取得
    public OfferItemDto getOfferItem(final long jobId){
        try{
            OfferItem offerItem = jdbcTemplate.queryForObject(
                    SQL_OFFER_ITEM_BASE,
                    new MapSqlParameterSource().addValue("jobId", jobId),
                    new BeanPropertyRowMapper<OfferItem>(OfferItem.class));
            return new OfferItemDto(offerItem);
        }catch (EmptyResultDataAccessException ex){
            return null;
        }
    }

    @Override
    public int numJobsByRegion(
            String profileCode,
            Long userId,
            List<Integer> prefectureId) {
        int count = jdbcTemplate.queryForObject(
                createJobSearchSql(profileCode, null, null, prefectureId, null, -1, -1, false,true, (long)0),
                getJobSearchParameter(profileCode, null, prefectureId, userId, null, -1, -1),
                Integer.class);

        return count;
    }

    //queryForObject()は該当するレコードがないとEmptyResultDataAccessExceptionを起こす
    private Byte findSettlementStatus(Long jobId){
        try{
            return jdbcTemplate.queryForObject(
                SQL_SETTLEMENT_ORDER_BASE,
                ImmutableMap.of("jobId", jobId),
                Byte.class);
        }catch (EmptyResultDataAccessException e){
            return null;
        }
    }

    /**
     * 条件検索SQL作成
     * @param prefectureId
     * @param sortColumn
     * @return SQL
     */
    private String createJobSearchSql(
            String profileCode,
            String agencyCode,
            List<Integer> offerTypeList,
            List<Integer> prefectureId,
            String sortColumn,
            int startLimit,
            int endLimit,
			boolean isAuditionOnly,
            boolean isCount,
            Long organizerId
    ) {
        String sql = SQL_SELECT_BASE;

        sql += ", o.* ";

        if(isCount == true){
            sql = SQL_SELECT_COUNT_BASE_START;
        }

        sql += SQL_FROM_BASE;

        if (agencyCode != null && !"".equals(agencyCode)) {
            sql += SQL_JOIN_AGENCYCODE_BASE;
        } else {
            sql += SQL_JOIN_NOT_AGENCYCODE_BASE;
        }

        sql += SQL_JOIN_ALLIANCE_TAG;

		sql += SQL_JOIN_OFFER_ITEM;

        sql += SQL_WHERE_BASE;
        sql += "AND NOT EXISTS (SELECT * FROM subscriber WHERE profile_code LIKE :profileCode AND job_id = j.id) ";

        sql += "AND j.job_type = 0 ";

        sql += "AND j.id not in (select distinct jnpbt2.job_id from job_not_public_by_tag jnpbt2 where jnpbt2.tag_id in (select distinct t.tag_id from user_genre_tag t where t.user_id = :userId and t.status = 1)) ";

        if (agencyCode != null && !"".equals(agencyCode)) {
            //agencyCodeありの場合
            if (organizerId != 0) {
                sql += "AND ((j.set_limit = 0 AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :notLikeAgencyCode OR a.code = :notLikeAgencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE :agencyCode )) ";            
            }else{
                sql += "AND (((j.set_limit = 0 OR j.set_limit = 1 ) AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :notLikeAgencyCode OR a.code = :notLikeAgencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE :agencyCode )) ";            
            }
        } else {
        	//agencyCodeなしの場合
        	sql += "AND ((j.set_limit = 0 AND u.type_id = 1) OR j.set_limit = 1) ";
        }

        if (offerTypeList != null && offerTypeList.size() > 0) {
        	sql += "AND (";
        	for (int i = 0; i < offerTypeList.size(); i++) {
        		if (i == (offerTypeList.size() - 1)) {
        			sql += "j.offer_type = " + offerTypeList.get(i) + " ";
        		} else {
        			sql += "j.offer_type = " + offerTypeList.get(i) + " OR ";
        		}
        	}
        	sql += ") ";
        }

        if (prefectureId.size() > 0) {
            sql += "AND (";
            for(int i = 0;i < prefectureId.size();i++){
                if(i == (prefectureId.size() - 1)){
                    sql += ":prefectureId" + i + " = locate('1', j.work_prefecture_id, :prefectureId" + i + ") ";
                }else{
                    sql += ":prefectureId" + i + " = locate('1', j.work_prefecture_id, :prefectureId" + i + ") OR ";
                }
            }
            sql += ") ";
        }

		//アライアンスタグ
		sql += " AND (u.alliance_id IS NULL OR (u.alliance_id IS NOT NULL AND agt.tag_id IS NOT NULL AND ut.tag_id IS NOT NULL)) ";

		if (isAuditionOnly)
			sql += " AND o.audition_flag = 1 ";

        if (isCount == false) {
            sql += "GROUP BY j.id ";
        }

        if(sortColumn == null){
            sql += "ORDER BY j.id DESC";
        }else if ("recruitment_end_datetime".equals(sortColumn)){
            sql += "ORDER BY j.recruitment_end_datetime ASC";
        } else if ("reward_amount".equals(sortColumn)) {
        	sql += "ORDER BY j.appearance_fee DESC";
		}

        if (startLimit > -1 && endLimit > -1){
            sql += " LIMIT :startLimit, :endLimit ";
        }

        return sql;
    }

    /**
     * 条件検索パラメータ取得
     * @param prefectureId
     * @param sortColumn
     * @return
     */
    private ImmutableMap<String, Object> getJobSearchParameter(
            String profileCode,
            String agencyCode,
            List<Integer> prefectureId,
            Long userId,
            String sortColumn,
            int startLimit,
            int endLimit
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (prefectureId.size() > 0) {
            for(int i = 0;i < prefectureId.size();i++){
                builder.put("prefectureId" + i, prefectureId.get(i));
            }
        }

        if (profileCode != null) {
            builder.put("profileCode", profileCode);
        }

        if (agencyCode != null && !"".equals(agencyCode)) {
            builder.put("agencyCode", "%" + agencyCode + "%");
        }

        if (agencyCode != null && !"".equals(agencyCode)) {
            builder.put("notLikeAgencyCode",  agencyCode);
        }

        if (startLimit > -1 && endLimit > -1){
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }

        if (userId != null) {
        	builder.put("userId", userId);
		}
        return builder.build();
    }

    /**
     * select文抜き出し
     */
    private String getRegexSQL(String preSql){
    	String sql;
    	String regex = "SELECT(.*)$";
    	Pattern p = Pattern.compile(regex);
    	Matcher m = p.matcher(preSql);
    	if (m.find()){
    		sql = m.group();
    	} else{
    		sql = preSql;
    	}

    	return sql;
    }
    
    private Boolean setSnsUsage(byte snsUsage){
        if(snsUsage == 0){
            return false;
        }else if(snsUsage == 1){
            return true;
        }else{
            return null;
        }
    }



    /**
     *  EPクライアント：案件管理
     */
    @Override
    public Page<EnterpriseClientJobListDto> getEnterpriseClientJobsPage(
            String sortColumn,
            String order,
            Byte requestNum,
            PageRequest pageable,
            Long clientId,
            Byte jobType,
            String searchValue,
			Byte searchType) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(
        		createEnterpriseClientJobSql(sortColumn,order,requestNum, -1, -1, true, clientId, jobType, searchValue, searchType),
        		getJobPageParameter(sortColumn, -1, -1),
                Integer.class);

            List<EnterpriseClientJobListDto> list = jdbcTemplate.query(
                    createEnterpriseClientJobSql(sortColumn, order,requestNum, (int) pageable.getOffset(), pageable.getPageSize(), false, clientId, jobType, searchValue, searchType),
            		getJobPageParameter(sortColumn, (int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
                        return new EnterpriseClientJobListDto(
                                rs.getLong("id"),
                                rs.getLong("version"),
                                rs.getLong("client_id"),
                                rs.getString("job_token"),
                                rs.getString("job_token"),
                                rs.getString("job_name"),
                                rs.getByte("job_type"),
                                rs.getByte("approval_status"),
                                rs.getTimestamp("register_datetime"),
                                rs.getTimestamp("recruitment_start_datetime"),
                                rs.getTimestamp("recruitment_end_datetime"),
                                rs.getTimestamp("selection_announcement"),
                                rs.getTimestamp("work_start_datetime"),
                                rs.getTimestamp("work_end_datetime"),
                                rs.getByte("client_account_type"),
                                rs.getString("main_img"),
                                rs.getBoolean("has_unread_message"),
                                rs.getByte("report_flag"),
                        		rs.getByte("settlement_order_status"),
                                rs.getInt("subscriber_number"),
                                rs.getShort("applicant_count"),
                                rs.getString("work_prefecture_id"),
                                rs.getByte("client_payment_type"),
                                rs.getByte("open_flag"),
                                rs.getBoolean("subscriber_unjouge_flag"),
                                rs.getBoolean("subscriber_unsettlement_flag"),
                                rs.getBoolean("subscriber_failure_flag"),
                                rs.getBoolean("subscriber_group_message_flag"),
                                rs.getBoolean("offer_inoffer_flag"),
                                rs.getBoolean("offer_failure_flag"),
                                rs.getBoolean("offer_unsettlement_flag"),
                                rs.getBoolean("offer_paied_flag"),
                                rs.getBoolean("offer_group_message_flag"),
                                rs.getString("main"),
                                rs.getInt("offer_type")
                        		);
                    });

            return new PageImpl(list, pageable, count);
    }


    /**
     * 条件検索SQL作成
     * @param prefectureId
     * @param sortColumn
     * @return SQL
     */
    private String createEnterpriseClientJobSql(
            String sortColumn,
            String order,
            Byte requestNum,
            int startLimit,
            int endLimit,
            boolean isCount,
            Long clientId,
            Byte jobType,
            String searchValue,
			Byte searchType
    ) {

        String sql = SQL_ENTERPRISE_CLIENT_SELECT_BASE;
        String subScriberMsgSql = SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_BASE;
        subScriberMsgSql += clientId + SQL_SUB_SUBSCRIBER_MESSAGE_SELECT_END;

        String subScriberSql = SQL_SUB_SUBSCRIBER_CLIENT_SELECT_BASE;
        subScriberSql += clientId + SQL_SUB_SUBSCRIBER_CLIENT_SELECT_END;

        String offerMsgSql = SQL_SUB_OFFER_MESSAGE_SELECT_BASE;
        offerMsgSql += clientId + SQL_SUB_OFFER_MESSAGE_ENTERPRISE_SELECT_END;

        String offerSql = SQL_SUB_OFFER_CLIENT_SELECT_BASE;
        offerSql += clientId + SQL_SUB_OFFER_CLIENT_SELECT_END;

        if(isCount == true){
            sql = SQL_SELECT_CLIENT_COUNT_BASE_START;
        }

        if(isCount == false){
        	sql += SQL_CLIENT_FROM_BASE;
        	sql += subScriberMsgSql + " on j.id = s_message.job_id left join ";
        	sql += subScriberSql + " on j.id = ss.job_id left join ";
        	sql += offerMsgSql + " on j.id = o_message.job_id left join ";
        	sql += offerSql + " on j.id = oo.job_id ";
        	sql += SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_BASE + clientId + SQL_CLIENT_FROM_SUBSCRIBER_NUMBER_END ;
        	sql += SQL_CLIENT_FROM_OFFER_NUMBER_BASE + clientId + SQL_CLIENT_FROM_OFFER_NUMBER_END;
        	sql += SQL_SUBSCRIBER_UNJUDGE_FLAG_BASE + clientId + SQL_SUBSCRIBER_UNJUDGE_FLAG_END;
        	sql += SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_BASE + clientId + SQL_SUBSCRIBER_UNSETTLEMENT_FLAG_END;
        	sql += SQL_SUBSCRIBER_FAILURE_FLAG_BASE + clientId + SQL_SUBSCRIBER_FAILURE_FLAG_END;
        	sql += SQL_SUBSCRIBER_GROUP_MESSAGE_FLAG_BASE + clientId + SQL_SUBSCRIBER_GROUP_MESSAGE_FLAG_END;
        	sql += SQL_OFFER_INOFFER_FLAG_BASE + clientId + SQL_OFFER_INOFFER_FLAG_END;
        	sql += SQL_OFFER_FAILURE_FLAG_BASE + clientId + SQL_OFFER_FAILURE_FLAG_END;
        	sql += SQL_OFFER_UNSETTLEMENT_FLAG_BASE + clientId + SQL_OFFER_UNSETTLEMENT_FLAG_END;
        	sql += SQL_OFFER_PAIED_FLAG_BASE + clientId + SQL_OFFER_PAIED_FLAG_END;
        	sql += SQL_OFFER_GROUP_MESSAGE_FLAG_BASE + clientId + SQL_OFFER_GROUP_MESSAGE_FLAG_END;
        	sql += SQL_CLIENT_WHERE_BASE;
        }

        sql += clientId + " ";

        String sqlPlus ="";

        if(requestNum != null){
            switch(requestNum){
            case (byte) 1: //審査
                sqlPlus = "AND (j.approval_status = " + Constants.Job.ApprovalStatus.APPLYING + " OR j.approval_status = " + Constants.Job.ApprovalStatus.DENIAL + ") ";
                sql += sqlPlus;
                break;
            case (byte) 2: //掲載中
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() ";
                sql += sqlPlus;
                break;
            case (byte) 3: //掲載終了
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.recruitment_end_datetime < now() AND j.work_end_datetime >= now() ";
                sql += sqlPlus;
                break;
            case (byte) 4: //否認
                sqlPlus = "AND j.approval_status = " + Constants.Job.ApprovalStatus.APPROVEL + " AND j.work_end_datetime < now() ";
                sql += sqlPlus;
                break;
            default:
                break;
            }
        }

        if(jobType != null){
        	switch(jobType){
        	case (byte)0:
        		sqlPlus = "AND j.job_type = " + Constants.Job.Jobtype.SUBSCRIBE + " ";
    			sql += sqlPlus;
        		break;
        	case (byte)1:
        		sqlPlus = "AND j.job_type = " + Constants.Job.Jobtype.OFFER + " ";
				sql += sqlPlus;
        		break;
        	default:
        		break;
        	}
        }


		if (searchValue != null && searchValue != "" && searchType != null) {
			if (searchType == (byte) 1) {
				sqlPlus = "AND j.job_name LIKE ? ";
			} else if (searchType == (byte) 2) {
				//オファーID（乱数）
				String tmpJobid = null;
				tmpJobid = getJobId(searchValue);
				final String compareJobId = tmpJobid;
				sql += " AND j.id = " + compareJobId + " ";

			}

			sql += sqlPlus;
		}

        if(isCount == false){
        	sqlPlus = "GROUP BY j.id " ;
        	sql += sqlPlus;

            if (sortColumn != null) {
            	switch(sortColumn){
            	case "registerDatetime":
            		sql += "ORDER BY j.register_datetime ";
            		break;
            	case "recruitmentEndDatetime":
            		sql += "ORDER BY j.recruitment_end_datetime ";
            		break;
            	case "workStartDatetime":
            		sql += "ORDER BY j.work_start_datetime ";
            		break;
            	case "selectionAnnouncement":
            		sql += "ORDER BY j.selection_announcement ";
            		break;
            	default:
            		sql += "ORDER BY j.register_datetime ";
            		break;
            	}
            } else{
            	sql += "ORDER BY j.register_datetime ";
            }

            if (order != null){
            	switch(order){
            	case "desc":
            		sql += "DESC ";
            		break;
            	case "asc":
            		sql += "ASC ";
            		break;
            	default:
            		sql += "DESC ";
            		break;
            	}
            } else {
            	sql += "DESC ";
            }

        }

        if (startLimit > -1 && endLimit > -1){

        	sqlPlus = " LIMIT " + startLimit + ", " + endLimit + " ";
        	sql += sqlPlus;
        }

        conn = DataSourceUtils.getConnection(pjdbcTemplate.getDataSource());

        try {
			PreparedStatement pstmt = conn.prepareStatement(sql);
			if(searchValue != null && !searchValue.isEmpty()){
				searchValue = "%" + searchValue + "%";
				pstmt.setString(1, searchValue);
				sql = getRegexSQL(pstmt.toString());
			}
		} catch (SQLException e) {
			// TODO 自動生成された catch ブロック
			e.printStackTrace();
		}

        return sql;
    }

	@Override
	public Job getJobById(Long jobId) {
		List<SettlementOrder> settlementOrders = new ArrayList<>();
		List<Job> jobs = jdbcTemplate.query(
				getQueryJob(jobId).toString(),
				(rs, rowNum) -> {
					return new Job(
							rs.getLong("j.id"),
							rs.getLong("j.version"),
							rs.getLong("c.user_id"),
							rs.getByte("cs.payment_type"),
							rs.getByte("cs.account_type"),
							rs.getLong("j.client_id"),
							rs.getString("j.job_token"),
							rs.getString("j.job_name"),
							rs.getByte("j.job_type"),
							rs.getString("j.job_details"),
							rs.getString("j.url"),
							rs.getByte("j.approval_status"),
							rs.getString("j.approval_notes"),
							rs.getShort("j.applicant_count"),
							rs.getTimestamp("j.recruitment_start_datetime"),
							rs.getTimestamp("j.recruitment_end_datetime"),
							rs.getString("j.client_name"),
							rs.getString("j.client_details"),
							rs.getString("j.main_img"),
							rs.getString("j.catch_copy"),
							rs.getString("j.job_catch_copy"),
							rs.getTimestamp("j.work_start_datetime"),
							rs.getTimestamp("j.work_end_datetime"),
							rs.getTimestamp("j.work_meeting_datetime"),
							rs.getString("j.work_details"),
							rs.getString("j.work_place"),
							rs.getString("j.work_address"),
							rs.getString("j.work_prefecture_id"),
							rs.getInt("j.transportation_fee"),
							rs.getByte("j.transportation_fee_type"),
							rs.getInt("j.appearance_fee"),
							rs.getByte("j.recruitment_age_min"),
							rs.getByte("j.recruitment_age_max"),
							rs.getString("j.recruitment_notes"),
							rs.getShort("j.pass_level"),
							rs.getString("j.notes"),
							rs.getString("j.selection_method"),
							rs.getTimestamp("j.selection_announcement"),
							rs.getString("j.img1"),
							rs.getString("j.img1_caption"),
							rs.getString("j.img2"),
							rs.getString("j.img2_caption"),
							rs.getString("j.img3"),
							rs.getString("j.img3_caption"),
							rs.getString("j.free_question1"),
							rs.getString("j.free_question2"),
							rs.getString("j.free_question3"),
							rs.getString("j.free_question4"),
							rs.getString("j.free_question5"),
							rs.getString("j.picture1_caption"),
							rs.getString("j.picture2_caption"),
							rs.getString("j.notes2"),
							rs.getString("j.mail_text"),
							rs.getLong("j.register_account_id"),
							rs.getTimestamp("j.register_datetime"),
							rs.getByte("j.report_flag"),
							rs.getByte("j.delete_flg"),
							listSubcriberByJobId(jobId),
							new SettlementOrder(rs.getByte("so.account_type"),
									rs.getByte("so.payment_type"),
									rs.getByte("so.status"),
									rs.getString("so.order_id")!= null ? rs.getLong("so.order_id") : null,
									rs.getTimestamp("so.transaction_datetime")),
							listOfferByJobId(jobId),
							new OfferItem(rs.getByte("oi.copyrighted_matterial_limit"), rs.getByte("oi.image_usage_no_limit"),
									rs.getTimestamp("oi.image_usage_start"), rs.getByte("oi.sns_usage"), rs.getString("oi.sns_url"), rs.getString("oi.sns_post_count") != null ? rs.getInt("oi.sns_post_count") : null,
									rs.getByte("oi.sns_post_condition"), rs.getString("oi.sns_post_condition_detail"), rs.getBoolean("oi.accepts_suggestions"), rs.getString("oi.contention_scope"), rs.getByte("oi.competitive_exclusion_limit")
									, rs.getTimestamp("oi.contention_start"), rs.getTimestamp("oi.contention_end"), rs.getTimestamp("oi.information_release"),
									rs.getString("oi.information_place"), rs.getString("oi.copyrighted_matterial_place_detail"), rs.getTimestamp("oi.image_usage_end"), rs.getByte("oi.audition_flag"), rs.getByte("oi.audition_external_link_flag")),
							rs.getByte("j.recommend_level"),
							rs.getString("j.recommend_img"),
							rs.getTimestamp("j.recommend_register_datetime"),
							rs.getByte("j.open_flag"),
							rs.getString("j.genre"),
							rs.getByte("j.set_limit"),
							rs.getString("j.show_agencies"),
							rs.getString("j.main"),
							rs.getInt("j.offer_type"),
							rs.getByte("j.weather_condition"),
							rs.getString("j.in_bad_condition"),
							rs.getString("j.client_preparation"),
							rs.getString("j.client_preparation_detail"),
							rs.getByte("j.cast_preparation"),
							rs.getString("j.cast_preparation_detail"),
							rs.getByte("j.gender"),
							rs.getString("j.movie_caption") != null ? rs.getString("j.movie_caption") : null,
							rs.getByte("j.sns_check_option_before_posting"),
							rs.getBoolean("j.open_for_recommend")
					);
				}
		);

		return jobs.get(0);
	}

	public List<Subscriber> listSubcriberByJobId(Long jobId) {
		List<Subscriber> subscribers = null;
		subscribers = jdbcTemplate.query(
				getQuerySubcriberByJobId(jobId).toString(),
				(rs, rowNum) -> {
					return new Subscriber(
							rs.getByte("s.subscriber_status"),
							rs.getString("s.settlement_order_id") != null ? rs.getLong("s.settlement_order_id") : null,
							rs.getString("s.job_id") != null ? rs.getLong("s.job_id") : null
					);
				}
		);
		return subscribers;
	}

	public List<Offer> listOfferByJobId(Long jobId) {
		List<Offer> offers = null;
		offers = jdbcTemplate.query(
				getQueryOfferByJobId(jobId).toString(),
				(rs, rowNum) -> {
					return new Offer(
							rs.getByte("o.status"),
							rs.getString("u.name"),
							rs.getString("m.profile_code"),
							rs.getString("m.bms_image_hash1"),
							rs.getLong("u.id")
					);
				}
		);
		return offers;
	}

	private StringBuilder getQueryJob(Long jobId) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(queryJob);
		stringBuilder.append(jobId);
		stringBuilder.append(queryJobById);
		stringBuilder.append(jobId);
		return stringBuilder;
	}

	private StringBuilder getQuerySubcriberByJobId(Long jobId) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(querySubcriberByJobId);
		stringBuilder.append(jobId);
		return stringBuilder;
	}

	private StringBuilder getQueryOfferByJobId(Long jobId) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(queryOfferByJobId);
		stringBuilder.append(jobId);
		return stringBuilder;
	}

}
