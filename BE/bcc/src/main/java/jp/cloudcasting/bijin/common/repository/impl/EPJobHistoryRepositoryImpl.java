package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.EPJobHistoryRepository;
import jp.cloudcasting.bijin.portal.dto.EPJobHistoryDto;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

/**
 * EPJobHistoryRepositoryImpl created by HoaDD
 */
@Repository
public class EPJobHistoryRepositoryImpl implements EPJobHistoryRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    CciProperties cciProperties;

    private static final String JOBTYPE_ALL = "-1";
    private static final String TYPE_SUBSCRIBER = "0";
    private static final String TYPE_OFFER = "1";
    private static final Integer LIMITLESS = -1;
    private static final Byte SEARCH_ALL = (byte) 10;
    private static final Byte UNSETTLED = (byte) 1;
    private static final Byte SETTLED = (byte) 2;
    private static final Byte CONSIDER = (byte) 3;
    private static final Byte UNSUCCESS = (byte) 4;

    @Override
    public Page<EPJobHistoryDto> getEPJobHistory(Long epUserId, String jobType, String searchStatus, Pageable pageable) {
        if (Objects.isNull(jobType)) {
            jobType = JOBTYPE_ALL;
        }
        Objects.requireNonNull(pageable);
        String sql_subscriber;
        String sql_offer;
        StringBuilder sql = new StringBuilder();
        int count;
        sql_subscriber = createSubscriberSearchSql(searchStatus, false);
        sql_offer = createOfferSearchSql(searchStatus, false);
        if (jobType.equals(TYPE_SUBSCRIBER)) {
            sql.append(sql_subscriber);
            count = jdbcTemplate.queryForObject(createSubscriberSearchSql(searchStatus, true), getSearchParameter(epUserId, LIMITLESS, LIMITLESS), Integer.class);
        } else if (jobType.equals(TYPE_OFFER)) {
            sql.append(sql_offer);
            count = jdbcTemplate.queryForObject(createOfferSearchSql(searchStatus, true), getSearchParameter(epUserId, LIMITLESS, LIMITLESS), Integer.class);
        } else {
            sql.append(sql_subscriber).append(" UNION ").append(sql_offer);
            count = jdbcTemplate.queryForObject(createSubscriberSearchSql(searchStatus, true), getSearchParameter(epUserId, LIMITLESS, LIMITLESS), Integer.class)
                    + jdbcTemplate.queryForObject(createOfferSearchSql(searchStatus, true), getSearchParameter(epUserId, LIMITLESS, LIMITLESS), Integer.class);
        }
        sql.append(" ORDER BY sortDate DESC");

        //表示行数
        if ((int) pageable.getOffset() > LIMITLESS && pageable.getPageSize() > LIMITLESS) {
            sql.append(" LIMIT :startLimit,:endLimit");
        }

        List<EPJobHistoryDto> dtoList = jdbcTemplate.query(
                sql.toString()
                , getSearchParameter(epUserId, (int) pageable.getOffset(), pageable.getPageSize())
                , (rs, rowNum) -> {
                    return new EPJobHistoryDto(
                            rs.getLong("job_id"),
                            rs.getLong("offer_id"),
                            rs.getString("job_name"),
                            rs.getByte("job_type"),
                            rs.getInt("offer_type"),
                            rs.getString("main_img"),
                            rs.getString("client_name"),
                            rs.getString("work_prefecture_id"),
                            rs.getTimestamp("work_start_datetime"),
                            rs.getTimestamp("recruitment_end_datetime"),
                            rs.getByte("subscriber_status"),
                            rs.getByte("status"),
                            rs.getString("model_name"),
                            rs.getLong("model_id"),
                            rs.getByte("reported_flag"),
                            rs.getLong("settlement_order_id"),
                            rs.getLong("report_id"),
                            rs.getByte("settlementOrderStatus"),
                            cciProperties.isStartCCInvoice(rs.getTimestamp("work_start_datetime")),
                            rs.getObject("add_settlement_flag", Boolean.class),
                            rs.getObject("typeCancel") != null ? rs.getByte("typeCancel") : null,
                            rs.getObject("statusCancel") != null ? rs.getInt("statusCancel") : null,
                            rs.getLong("clientId")
                    );
                }
        );

        return new PageImpl<>(dtoList, pageable, count);
    }

    /**
     * Create subscriber search sql
     *
     * @param searchStatus subscriber status
     * @param isCount      is count or not
     * @return string sql
     */
    private String createSubscriberSearchSql(String searchStatus, boolean isCount) {

        StringBuilder sqlSelect = new StringBuilder();
        if (isCount) {
            sqlSelect.append("SELECT COUNT(1)");
        } else {
            sqlSelect.append("SELECT \n" +
                    "    r.id AS report_id,\n" +
                    "    u.name AS model_name,\n" +
                    "    u.id AS model_id,\n" +
                    "    j.id AS job_id,\n" +
                    "    j.job_name AS job_name,\n" +
                    "    j.offer_type AS offer_type,\n" +
                    "    j.job_type AS job_type,\n" +
                    "    j.main_img AS main_img,\n" +
                    "    j.client_name AS client_name,\n" +
                    "    j.work_prefecture_id AS work_prefecture_id,\n" +
                    "    j.work_start_datetime AS work_start_datetime,\n" +
                    "    j.recruitment_end_datetime AS recruitment_end_datetime,\n" +
                    "    s.increase_flag AS increase_flag,\n" +
                    "    s.subscriber_status AS subscriber_status,\n" +
                    "    0 AS status,\n" +
                    "    j.approval_status AS approval_status,\n" +
                    "    COALESCE(r.reporter_type, 0) AS reporter_type,\n" +
                    "    NULL AS offer_id,\n" +
                    "    s.register_datetime AS sortDate,\n" +
                    "    s.settlement_order_id AS settlement_order_id,\n" +
                    "    ir.admin_approval_flag AS admin_approval_flag,\n" +
                    "    ir.cast_acknowledgment_flag AS cast_acknowledgment_flag,\n" +
                    "    (CASE\n" +
                    "        WHEN\n" +
                    "            r.reporter_type = 2\n" +
                    "                AND s.settlement_order_id IS NOT NULL\n" +
                    "        THEN\n" +
                    "            1\n" +
                    "        ELSE 0\n" +
                    "    END) AS reported_flag," +
                    "    so.status as settlementOrderStatus," +
                    "    r.register_datetime as registerDateTime " +
                    "    , so.add_settlement_flag " +
                    "    , jc_temp.type as typeCancel" +
                    "    , jc_temp.status as statusCancel " +
                    "    , j.client_id as clientId ");
        }

        StringBuilder sqlFrom = new StringBuilder(" FROM subscriber s\n" +
                "INNER JOIN job j ON s.job_id = j.id\n" +
                "LEFT OUTER JOIN\n" +
                "  (SELECT *\n" +
                "   FROM report\n" +
                "   WHERE reporter_type<>1 ) r ON s.id = r.subscriber_id\n" +
                "LEFT JOIN\n" +
                "  (SELECT DISTINCT subscriber_id,\n" +
                "                   1 AS admin_approval_flag,\n" +
                "                   0 AS cast_acknowledgment_flag\n" +
                "   FROM increase_remuneration\n" +
                "   WHERE admin_approval_flag = 1\n" +
                "     AND cast_acknowledgment_flag = 0 ) ir ON s.id = ir.subscriber_id\n" +
                "INNER JOIN model m ON m.user_id = s.model_id\n" +
                "INNER JOIN user u ON u.id = s.model_id " +
                "left JOIN settlement_order so ON so.order_id = s.settlement_order_id " +
                "left join (SELECT jc.id, jc.job_id, jc.model_id, jc.status, jc.order_type, jc.type\n" +
                "                    FROM job_cancel jc\n" +
                "                             join (select MAX(jc2.id) as id, jc2.status as status\n" +
                "                                   from job_cancel jc2\n" +
                "                                   group by jc2.job_id, jc2.model_id, jc2.order_type\n" +
                "                                   HAVING jc2.order_type = 0) as tmp on jc.id = tmp.id)\n" +
                "    as jc_temp on jc_temp.job_id = s.job_id and jc_temp.model_id = m.user_id ");

        StringBuilder sqlWhere = new StringBuilder(" WHERE m.organizer_id = :epUserId AND approval_status NOT IN(3,4) ");

        byte status;
        if ((searchStatus == null || searchStatus.isEmpty())) {
            //10=ステータス未選択
            status = SEARCH_ALL;
        } else {
            status = Byte.parseByte(searchStatus);
        }
        if (status == UNSETTLED) {
            // ステータス:成立 決済待ち
            sqlWhere.append(" AND s.subscriber_status = 2 AND settlement_order_id is null ");
        } else if (status == SETTLED) {
            // ステータス:成立 決済済み
            sqlWhere.append(" AND s.subscriber_status = 2 AND settlement_order_id is not null ");
        } else if (status == CONSIDER) {
            // ステータス:検討中
            sqlWhere.append(" AND s.subscriber_status = 3 ");
        } else if (status == UNSUCCESS) {
            // ステータス:不合格
            sqlWhere.append(" AND s.subscriber_status IN (1,4) ");
        } else {
            sqlWhere.append("AND s.subscriber_status IN (1,2,3,4)");
        }
        return sqlSelect.toString() + sqlFrom.toString() + sqlWhere.toString();
    }

    /**
     * Create offer search sql
     *
     * @param searchStatus offer status
     * @param isCount      is count or not
     * @return string sql
     */
    private String createOfferSearchSql(String searchStatus, boolean isCount) {
        StringBuilder sqlSelect = new StringBuilder();
        if (isCount) {
            sqlSelect.append("SELECT COUNT(1) ");
        } else {
            sqlSelect.append("SELECT\n" +
                    "    r.id as report_id\n" +
                    "    , u.name as model_name\n" +
                    "    , u.id as model_id\n" +
                    "    , j.id as job_id\n" +
                    "    , j.job_name as job_name\n" +
                    "    , j.offer_type as offer_type\n" +
                    "    , j.job_type as job_type\n" +
                    "    , j.main_img as main_img\n" +
                    "    , j.client_name as client_name\n" +
                    "    , j.work_prefecture_id as work_prefecture_id\n" +
                    "    , j.work_start_datetime as work_start_datetime\n" +
                    "    , j.recruitment_end_datetime as recruitment_end_datetime\n" +
                    "    , o.increase_flag as increase_flag\n" +
                    "    , 0 as subscriber_status\n" +
                    "    , o.status as status\n" +
                    "    , j.approval_status as approval_status\n" +
                    "    , COALESCE(r.reporter_type, 0) as reporter_type\n" +
                    "    , o.id as offer_id\n" +
                    "    , o.request_date as sortDate\n" +
                    "    , o.settlement_order_id as settlement_order_id\n" +
                    "    , ir.admin_approval_flag as admin_approval_flag\n" +
                    "    , ir.cast_acknowledgment_flag as cast_acknowledgment_flag\n" +
                    "    , ( \n" +
                    "        case \n" +
                    "            when r.reporter_type = 2 \n" +
                    "            AND o.settlement_order_id is not null \n" +
                    "                then 1 \n" +
                    "            ELSE 0 \n" +
                    "            END\n" +
                    "    ) as reported_flag\n" +
                    "    , so.status as settlementOrderStatus\n" +
                    "    , r.register_datetime as registerDateTime\n" +
                    "    , so.add_settlement_flag " +
                    "    , jc_temp.type as typeCancel " +
                    "    , jc_temp.status as statusCancel " +
                    "    , j.client_id as clientId ");
        }
        StringBuilder sqlFrom = new StringBuilder("FROM\n" +
                "    offer o \n" +
                "    inner join job j \n" +
                "        ON o.job_id = j.id \n" +
                "    LEFT OUTER JOIN (SELECT * FROM report WHERE reporter_type <> 1) r \n" +
                "        ON o.id = r.offer_id \n" +
                "    LEFT JOIN ( \n" +
                "        SELECT DISTINCT\n" +
                "            offer_id\n" +
                "            , 1 as admin_approval_flag\n" +
                "            , 0 as cast_acknowledgment_flag \n" +
                "        FROM\n" +
                "            increase_remuneration \n" +
                "        WHERE\n" +
                "            admin_approval_flag = 1 \n" +
                "            AND cast_acknowledgment_flag = 0\n" +
                "    ) ir \n" +
                "        ON o.id = ir.offer_id \n" +
                "    INNER JOIN model m \n" +
                "        on m.user_id = o.receiver_id \n" +
                "    inner join user u \n" +
                "        on u.id = o.receiver_id\n" +
                "    left join settlement_order so ON so.order_id = o.settlement_order_id \n" +
                "    left join (SELECT jc.id, jc.job_id, jc.model_id, jc.status, jc.order_type, jc.type\n" +
                "                    FROM job_cancel jc\n" +
                "                             join (select MAX(jc2.id) as id, jc2.status as status\n" +
                "                                   from job_cancel jc2\n" +
                "                                   group by jc2.job_id, jc2.model_id, jc2.order_type\n" +
                "                                   having jc2.order_type = 0) as tmp on jc.id = tmp.id) as jc_temp\n" +
                "                   on jc_temp.job_id = o.job_id and jc_temp.model_id = m.user_id ");

        StringBuilder sqlWhere = new StringBuilder(" WHERE m.organizer_id = :epUserId ");

        byte status;
        if ((searchStatus == null || searchStatus.isEmpty())) {
            //10=ステータス未選択
            status = SEARCH_ALL;
        } else {
            status = Byte.parseByte(searchStatus);
        }
        if (status == UNSETTLED) {
            // ステータス:成立 決済待ち
            sqlWhere.append(" AND o.status = 8 ");
        } else if (status == SETTLED) {
            // ステータス:成立 決済済み
            sqlWhere.append(" AND o.status = 10 AND settlement_order_id is not null ");
        } else if (status == CONSIDER) {
            // ステータス:検討中
            sqlWhere.append(" AND o.status IN (6,7,9) ");
        } else if (status == UNSUCCESS) {
            // ステータス:不合格
            sqlWhere.append(" AND o.status IN (2,3,4) ");
        } else {
            sqlWhere.append(" AND (o.status IN(2,3,4,8,10) OR ( o.status NOT IN(0,1,2,3,4,5,8,10) " + "))");
        }
        return sqlSelect.toString() + sqlFrom.toString() + sqlWhere.toString();
    }

    /**
     * Get search params
     *
     * @param epUserId   enterprise user id
     * @param startLimit start limit
     * @param endLimit   end limit
     * @return map of string and data
     */
    private ImmutableMap<String, Object> getSearchParameter(Long epUserId, int startLimit, int endLimit) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        if (epUserId != null) {
            builder.put("epUserId", epUserId);
        }
        if (startLimit > -1 && endLimit > -1) {
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }
        return builder.build();
    }
}