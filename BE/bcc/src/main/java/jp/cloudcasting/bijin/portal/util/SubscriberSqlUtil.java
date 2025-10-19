package jp.cloudcasting.bijin.portal.util;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableMap;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.domain.Pageable;

import jp.cloudcasting.bijin.portal.Constants;


/**
 * 応募者一覧を取得する軽量化バージョン
 */
public class SubscriberSqlUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(SubscriberSqlUtil.class);

    private static final String COUNT_SQL = "select count(*) from subscriber s inner join model m on s.profile_code = m.profile_code inner join user u on s.model_id = u.id inner join job j on s.job_id = j.id ";
    private static final String SQL = "select s.id, s.profile_code, u.name, m.last_name, m.first_name, m.average_evaluation, s.job_id, j.job_token, j.job_name, j.job_type, case mes.unread is null when 1 then 0 else 1 end as unread, s.settlement_status, s.subscriber_status, s.subscriber_status_text, s.register_datetime from subscriber s inner join model m on s.profile_code = m.profile_code inner join user u on s.model_id = u.id inner join job j on s.job_id = j.id left join (select subscriber_id, count(*) as unread from message where read_flg = 0 and sender_type = 1 group by subscriber_id) mes on s.id = mes.subscriber_id ";

    private Integer subscriberStatus;
    private Byte messageFlg;
    private String jobName;
    private String castName;
    private String sortColumn;
    private String order;
    private int offset;
    private int size;
    private Pageable pageable;

    public SubscriberSqlUtil(Pageable pageable) {
        this.pageable = pageable;
    }

    public Integer getSubscriberStatus() {
        return subscriberStatus;
    }

    public void setSubscriberStatus(Integer subscriberStatus) {
        this.subscriberStatus = subscriberStatus;
    }

    public Byte getMessageFlg() {
        return messageFlg;
    }

    public void setMessageFlg(Byte messageFlg) {
        this.messageFlg = messageFlg;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getCastName() {
        return castName;
    }

    public void setCastName(String castName) {
        this.castName = castName;
    }

    public String getSortColumn() {
        return sortColumn;
    }

    public void setSortColumn(String sortColumn) {
        this.sortColumn = sortColumn;
    }

    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String createCountSql() {
        String sql = COUNT_SQL;

        // where
        if (hasWhere()) {
            sql += " where " + makeWhere();
        }

        return sql;
    }

    public String createSelectSql() {
        String sql = SQL;

        // where
        if (hasWhere()) {
            sql += " where " + makeWhere();
        }

        // order
        sql += makeOrder();

        // limit
        sql += " limit :offset, :size ";

        LOGGER.debug(sql);

        return sql;
    }

    private boolean hasWhere() {
        if (Objects.nonNull(subscriberStatus) || Objects.nonNull(messageFlg) || Objects.nonNull(jobName) && jobName.length() > 0 || Objects.nonNull(castName) && castName.length() > 0) {
            return true;
        } else {
            return false;
        }
    }

    private String makeWhere() {

        String where = "";

        // ステータス設定
        if (Objects.nonNull(this.subscriberStatus)) {
            String status = " s.subscriber_status = :subscriberStatus ";
            if (where.length() > 0) {
                where += " and " + status;
            } else {
                where += status;
            }
        }

        // メッセージフラグ
        if (Objects.nonNull(messageFlg)) {
            String message = "";
            if (messageFlg == 0) {
                message += " (";
                message += " s.subscriber_status <= " + Constants.Subscriber.SubscriberStatus.REFUSAL;
                message += " or s.subscriber_status >= " + Constants.Subscriber.SubscriberStatus.NOT_PASS;
                message += ") ";
            } else if (messageFlg == 1) {
                message += " (";
                message += " s.subscriber_status = " + Constants.Subscriber.SubscriberStatus.PASS;
                message += " or s.subscriber_status = " + Constants.Subscriber.SubscriberStatus.SUBSTITUTE;
                message += ") ";
            }

            if (message.length() > 0) {
                if (where.length() > 0) {
                    where += " and " + message;
                } else {
                    where += message;
                }
            }
        }

        // 案件名検索
        if (Objects.nonNull(jobName) && jobName.length() > 0) {
            String jobNameSql = " j.job_name like :jobName ";
            if (where.length() > 0) {
                where += " and " + jobNameSql;
            } else {
                where += jobNameSql;
            }
        }

        // キャスト名検索
        if (Objects.nonNull(castName) && castName.length() > 0) {
            String castNameSql = " u.name like :castName ";
            if (where.length() > 0) {
                where += " and " + castNameSql;
            } else {
                where += castNameSql;
            }
        }

        return where;
    }

    private String makeOrder() {

        String sort = "s.job_id";
        if (Objects.nonNull(sortColumn)) {
            switch (sortColumn) {
                case "cast":
                    sort = "u.name";
                    break;
                case "jobname":
                    sort = "j.job_name";
                    break;
                case "registdate":
                    sort = "s.register_datetime";
                    break;
                default:
                    sort = "s.job_id";
                    break;
            }
        }

        String operation = "desc";
        if (Objects.nonNull(order)) {
            operation = order;
        }

        String orderSql = " order by " + sort + " " + operation;
        return orderSql;
    }

    public ImmutableMap<String, Object> setParameter(boolean select) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (hasWhere()) {

            if (Objects.nonNull(subscriberStatus)) {
                builder.put("subscriberStatus", subscriberStatus);
            }

            if (Objects.nonNull(jobName) && jobName.length() > 0) {
                builder.put("jobName", "%" + jobName + "%");
            }

            if (Objects.nonNull(castName) && castName.length() > 0) {
                builder.put("castName", "%" + castName + "%");
            }
        }

        if (select) {
            builder.put("offset", (int) pageable.getOffset());
            builder.put("size", pageable.getPageSize());
        }

        return builder.build();
    }
}