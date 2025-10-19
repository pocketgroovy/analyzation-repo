package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.dao.DataAccessException;
import com.google.common.collect.ImmutableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jp.cloudcasting.bijin.common.repository.CommonMessagesPagingRepository;
import jp.cloudcasting.bijin.portal.dto.CastWithMessageDto;

/**
 * common message
 */
@Repository
public class CommonMessagesPagingRepositoryImpl implements CommonMessagesPagingRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(CommonMessagesPagingRepositoryImpl.class);

    private static final String BASE_SELECT =
                "SELECT " +
                    "m.user_id, " +
                    "m.profile_code, " +
                    "m.bms_image_hash1, " +
                    "u.name, " +
                    "latest.latest_sent_at " +
                "FROM " +
                    "model m " +
                "INNER JOIN " +
                    "user u " +
                "ON " +
                    "m.user_id = u.id " +
                "LEFT JOIN " +
                    "( " +
                        "SELECT " +
                            "l.cast_id AS cast_id, " +
                            "MAX(l.latest_sent_at) AS latest_sent_at " +
                        "FROM " +
                        "( " +
                            "SELECT " +
                                "sender_user_id AS cast_id, " +
                                "MAX(created_at) AS latest_sent_at " +
                            "FROM " +
                                "common_messages " +
                            "WHERE " +
                                "receiver_user_id = :senderUserId " +
                            "GROUP BY " +
                                "sender_user_id " +
                            "UNION " +
                            "SELECT " +
                                "receiver_user_id AS cast_id, " +
                                "MAX(created_at) AS latest_sent_at " +
                            "FROM " +
                                "common_messages " +
                            "WHERE " +
                                "sender_user_id = :senderUserId " +
                            "GROUP BY " +
                                "receiver_user_id " +

                        ") l " +
                        "GROUP BY " +
                            "cast_id " +
                    ") latest " +
                "ON " +
                    "m.user_id = latest.cast_id ";

    private static final String BASE_COUNT = "SELECT COUNT(*) FROM model m INNER JOIN user u ON m.user_id = u.id ";

    // 【相手】から送られたメッセージの未読件数
    private static final String GET_NO_READ_COUNT = "SELECT COUNT(*) not_read_num FROM common_messages WHERE sender_user_id = :receiverUserId AND receiver_user_id = :senderUserId AND has_read = 0";

    // 指定キャストの最新送信日時と最新メッセージ
    private static final String GET_LATEST_MESSAGE_AND_DATE = "SELECT message, created_at FROM common_messages WHERE (sender_user_id = :senderUserId AND receiver_user_id = :receiverUserId) OR (sender_user_id = :receiverUserId AND receiver_user_id = :senderUserId) ORDER BY created_at DESC LIMIT 1;";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * 指定user_idのタグを取得
     *
     * @param userId
     * @param query
     * @param pageable
     * @return
     */
    @Override
    public Page<CastWithMessageDto> findCastsWithMessage(
            long senderUserId,
            String agencyCode,
            int offset,
            int size,
            String query,
            String order
    ) {
        PageRequest pageRequest = new PageRequest(offset, size);

        LOGGER.info("Fetch casts with message");
        LOGGER.info("sender user ID: " + senderUserId);
        LOGGER.info("agency code: " + agencyCode);
        LOGGER.info("offset: " + offset);
        LOGGER.info("size: " + size);
        LOGGER.info("query: " + query);
        LOGGER.info("order: " + order);

        // get count
        Integer count = jdbcTemplate.queryForObject(
                BASE_COUNT + makeCountWhere(query),
                makeCountParameter(senderUserId, agencyCode, query),
                Integer.class
        );

        // get contents
        List<CastWithMessageDto> contents = jdbcTemplate.query(
                BASE_SELECT + makeWhere(query) + makeOrder(order) + makeLimit((int) pageRequest.getOffset(), pageRequest.getPageSize()),
                makeSelectParameter(senderUserId, agencyCode, (int) pageRequest.getOffset(), pageRequest.getPageSize(), query),
                (rs, rowNum) -> {

                    CastWithMessageDto latestMessageAndDate;
                    try {
                        latestMessageAndDate = jdbcTemplate.queryForObject(
                                GET_LATEST_MESSAGE_AND_DATE,
                                ImmutableMap.of("senderUserId", senderUserId, "receiverUserId", rs.getLong("user_id")),
                                (latestRs, latestNum) -> {
                                    CastWithMessageDto tmp = new CastWithMessageDto();
                                    tmp.setLatestMessage(latestRs.getString("message"));
                                    tmp.setLatestSentAt(latestRs.getTimestamp("created_at"));
                                    return tmp;
                                }
                        );
                    } catch(DataAccessException e) {
                        latestMessageAndDate = null;
                    }

                    return new CastWithMessageDto(
                            rs.getLong("user_id"),
                            rs.getString("profile_code"),
                            rs.getLong("user_id"),
                            rs.getString("bms_image_hash1"),
                            rs.getString("name"),
                            jdbcTemplate.queryForObject(
                                    GET_NO_READ_COUNT,
                                    ImmutableMap.of("senderUserId", senderUserId, "receiverUserId", rs.getLong("user_id")),
                                    Integer.class
                            ),
                            Objects.nonNull(latestMessageAndDate) ? latestMessageAndDate.getLatestMessage() : null,
                            Objects.nonNull(latestMessageAndDate) ? latestMessageAndDate.getLatestSentAt() : null
                    );

                }
        );

        return new PageImpl<>(contents, pageRequest, count);
    }

    private String makeCountWhere(String query) {

        String where = "WHERE u.user_status = 1 AND m.agency_code = :agencyCode ";
        if (Objects.nonNull(query) && !query.equals("")) {
            where += "AND u.name LIKE :query ";
        }

        return where;
    }

    private String makeWhere(String query) {

        String where = "WHERE u.user_status = 1 AND m.agency_code = :agencyCode ";
        if (Objects.nonNull(query) && !query.equals("")) {
            where += "AND u.name like :query ";
        }

        return where;
    }

    private String makeOrder(String order) {

        String orderBy = null;
        if (Objects.nonNull(order)) {
            orderBy = "ORDER BY " + order + " DESC ";
        }

        return orderBy;
    }

    private String makeLimit(int offset, int size) {
        String limit = "LIMIT :offset, :size ";
        return limit;
    }

    private ImmutableMap<String, Object> makeCountParameter(long senderUserId, String agencyCode, String query) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        builder.put("senderUserId", senderUserId);
        builder.put("agencyCode", agencyCode);

        if (Objects.nonNull(query) && !query.equals("")) {
            builder.put("query", "%" + query + "%");
        }

        return builder.build();
    }

    private ImmutableMap<String, Object> makeSelectParameter(long senderUserId, String agencyCode, int offset, int size, String query) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        builder.put("senderUserId", senderUserId);
        builder.put("agencyCode", agencyCode);

        if (Objects.nonNull(query) && !query.equals("")) {
            builder.put("query", "%" + query + "%");
        }

        builder.put("offset", offset);
        builder.put("size", size);

        return builder.build();
    }

}
