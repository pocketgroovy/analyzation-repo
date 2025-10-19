package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.portal.util.SubscriberSqlUtil;
import jp.cloudcasting.bijin.portal.dto.SubscriberForListDto;
import jp.cloudcasting.bijin.common.repository.SubscriberForListRepository;

@Repository
public class SubscriberForListRepositoryImpl implements SubscriberForListRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * admin 応募者一覧用
     *
     * @return
     */
    @Override
    public Page<SubscriberForListDto> findSubscribers(final Integer subscriberStatus,final Byte messageFlg
            ,final String jobName,final String castName,final String sortColumn, String order
            ,final int pageNumber, final int pageSize) {


        Pageable pageable = new PageRequest(pageNumber, pageSize);

        SubscriberSqlUtil util = new SubscriberSqlUtil(pageable);
        util.setSubscriberStatus(subscriberStatus);
        util.setMessageFlg(messageFlg);
        util.setJobName(jobName);
        util.setCastName(castName);
        util.setOrder(order);
        util.setOffset(pageNumber);
        util.setSize(pageSize);


        Integer count = jdbcTemplate.queryForObject(
                util.createCountSql(),
                util.setParameter(false),
                Integer.class);

        List<SubscriberForListDto> subscribers = jdbcTemplate.query(
                util.createSelectSql(),
                util.setParameter(true),
                (rs, rowNum) -> {
                    return new SubscriberForListDto(
                            rs.getLong("s.id"),
                            rs.getString("s.profile_code"),
                            rs.getString("u.name"),
                            rs.getString("m.last_name"),
                            rs.getString("m.first_name"),
                            rs.getString("m.average_evaluation"),
                            rs.getLong("s.job_id"),
                            rs.getString("j.job_token"),
                            rs.getString("j.job_name"),
                            rs.getByte("j.job_type"),
                            rs.getByte("unread") == 1 ? true : false,
                            rs.getByte("s.settlement_status"),
                            rs.getByte("s.subscriber_status"),
                            rs.getString("s.subscriber_status_text"),
                            rs.getTimestamp("s.register_datetime")
                    );
                });

        return new PageImpl<>(subscribers, pageable, count);
    }

}
