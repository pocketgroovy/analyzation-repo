package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.repository.MessageClientDetailDtoRepository;
import jp.cloudcasting.bijin.portal.dto.MessageClientDetailDto;
import jp.cloudcasting.bijin.portal.dto.MessageClientDto;
import jp.cloudcasting.bijin.portal.dto.MessageClientDesignatedOfferDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MessageClientDetailDtoRepositoryImpl implements MessageClientDetailDtoRepository {

    private static final StringBuffer SQL_SELECT_BASE = new StringBuffer(
            "SELECT m.id,\n" +
                    "       m.subscriber_id,\n" +
                    "       o.id,\n" +
                    "       o.name,\n" +
                    "       u.name,\n" +
                    "       o.status,\n" +
                    "       s.subscriber_status,\n" +
                    "       s.last_name,\n" +
                    "       s.first_name,\n" +
                    "       s.nickname,\n" +
                    "       j.id,\n" +
                    "       j.job_name,\n" +
                    "       j.client_name,\n" +
                    "       j.client_id,\n" +
                    "       u.token,\n" +
                    "       c.icon,\n" +
                    "       m.sender_id,\n" +
                    "       m.sender_type,\n" +
                    "       m.sender_datetime,\n" +
                    "       m.receiver_id,\n" +
                    "       m.receiver_type,\n" +
                    "       m.message,\n" +
                    "       m.img,\n" +
                    "       m.read_flg,\n" +
                    "       cs.payment_type,\n" +
                    "       cs.account_type,\n" +
                    "       so.status,\n" +
                    "       ir.add_fee,\n" +
                    "       ir.increase_condition,\n" +
                    "       ir.cast_acknowledgment_flag,\n" +
                    "       ir.admin_approval_flag,\n" +
                    "       ir.complete_settlement_flag,\n" +
                    "       ir.offer_type,\n" +
                    "       ir.payment_timing,\n" +
                    "       m.message_design_code,\n" +
                    "       ir.message_id,\n" +
                    "       m.display_flag,\n" +
                    "       ir.id, \n" +
                    "       m.file_name \n"  +
                    "FROM message m " );
    private static final StringBuffer SQL_BY_SUBSCRIBER_ID = new StringBuffer(" INNER JOIN subscriber s ON m.subscriber_id = s.id\n" +
            "INNER JOIN job j ON s.job_id = j.id\n" +
            "INNER JOIN client c ON c.user_id = j.client_id\n" +
            "INNER JOIN user u ON u.id = c.user_id\n" +
            "INNER JOIN client_settlement cs ON cs.client_id = c.user_id\n" +
            "LEFT JOIN offer o ON o.job_id = j.id\n" +
            "LEFT JOIN settlement_order so ON so.offer_id = o.id\n" +
            "LEFT JOIN increase_remuneration ir ON ir.message_id = m.id\n" +
            "WHERE m.subscriber_id = ");
    private static final StringBuffer SQL_BY_OFFER_ID = new StringBuffer(" INNER JOIN offer o ON m.offer_id = o.id\n" +
            "INNER JOIN job j ON o.job_id = j.id\n" +
            "INNER JOIN client c ON c.user_id = j.client_id\n" +
            "INNER JOIN user u ON u.id = c.user_id\n" +
            "INNER JOIN client_settlement cs ON cs.client_id = c.user_id\n" +
            "LEFT JOIN subscriber s ON m.subscriber_id = s.id\n" +
            "LEFT JOIN settlement_order so ON so.offer_id = o.id\n" +
            "LEFT JOIN increase_remuneration ir ON ir.message_id = m.id\n" +
            "WHERE m.offer_id = ");

    private static final StringBuilder SQL_SELECT_BASE_SEND_MESSAGE = new StringBuilder("SELECT ss.line_access_token,\n" +
            "       u.email,\n" +
            "       s.nickname\n" +
            "FROM subscriber s\n" +
            "LEFT JOIN model m ON s.model_id = m.user_id\n" +
            " JOIN user u ON u.id = m.user_id "+
            "LEFT JOIN sns ss ON ss.model_id = m.user_id\n" +
            "WHERE s.id = ");

    private static final StringBuilder SQL_SELECT_BASE_SEND_MESSAGE_TO_ASSIGN_CAST = new StringBuilder("SELECT s.line_access_token,\n" +
            "       u.email,\n" +
            "       u.name,\n" +
            "       u.type_id,\n" +
            "       u.id\n" +
            "FROM offer o\n" +
            "INNER JOIN user u ON o.receiver_id = u.id\n" +
            "LEFT JOIN model m ON m.user_id = u.id\n" +
            "LEFT JOIN sns s ON s.model_id = m.user_id\n" +
            "WHERE o.id =");

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;


    @Override
    public List<MessageClientDetailDto> listDetailMessageClient(Long subscriberId,Long offerId) {
        List<MessageClientDetailDto> detailDtos = jdbcTemplate.query(
            createOfferTypeSql(subscriberId , offerId).toString(),getParameter(),
                (rs, rowNum) ->
                    new MessageClientDetailDto(
                        rs.getLong("m.id"),
                        rs.getString("m.subscriber_id") != null ? rs.getLong("m.subscriber_id") : null,
                        rs.getString("o.id") != null ? rs.getLong("o.id") : null,
                        rs.getString("o.name"),
                        rs.getString("u.name"),
                        rs.getString("o.status") != null ? rs.getByte("o.status") : null,
                        rs.getString("s.subscriber_status") != null ? rs.getByte("s.subscriber_status") : null,
                        new CryptoConverter().convertToEntityAttribute(rs.getString("s.last_name")),
                        new CryptoConverter().convertToEntityAttribute(rs.getString("s.first_name")),
                        new CryptoConverter().convertToEntityAttribute(rs.getString("s.nickname")),
                        rs.getString("j.id") != null ? rs.getLong("j.id") : null,
                        rs.getString("j.job_name"),
                        rs.getString("j.client_name"),
                        rs.getString("j.client_id") != null ? rs.getLong("j.client_id") : null,
                        rs.getString("u.token"),
                        rs.getString("c.icon"),
                        rs.getString("m.sender_id") != null ? rs.getLong("m.sender_id") : null,
                        rs.getString("m.sender_type") != null ? rs.getByte("m.sender_type") : null,
                        rs.getTimestamp("m.sender_datetime"),
                        rs.getString("m.receiver_id") != null ? rs.getLong("m.receiver_id") : null,
                        rs.getString("m.receiver_type") != null ? rs.getByte("m.receiver_type") : null,
                        new CryptoConverter().convertToEntityAttribute(rs.getString("m.message")),
                        rs.getString("m.img"),
                        rs.getInt("m.read_flg") == 0 ? false : true,
                        rs.getString("cs.payment_type") != null ? rs.getByte("cs.payment_type") : null,
                        rs.getString("cs.account_type") != null ? rs.getByte("cs.account_type") : null,
                        rs.getString("so.status") != null ? rs.getByte("so.status") : null,
                        rs.getString("ir.add_fee") != null ? rs.getInt("ir.add_fee") : null,
                        rs.getString("ir.increase_condition"),
                        rs.getString("ir.cast_acknowledgment_flag") != null ? rs.getByte("ir.cast_acknowledgment_flag") : null,
                        rs.getString("ir.admin_approval_flag") != null ? rs.getByte("ir.admin_approval_flag") : null,
                        rs.getString("ir.complete_settlement_flag") != null ? rs.getByte("ir.complete_settlement_flag") : null,
                        rs.getString("ir.offer_type") != null ? rs.getByte("ir.offer_type") : null,
                        rs.getString("ir.payment_timing") != null ? rs.getByte("ir.payment_timing") : null,
                        rs.getString("m.message_design_code"),
                        rs.getString("ir.message_id") != null ? rs.getLong("ir.message_id") : null,
                        rs.getString("m.display_flag") != null ? rs.getByte("m.display_flag") : null,
                        rs.getString("ir.id") != null ? rs.getLong("ir.id") : null,
                        rs.getString("m.file_name")
                    )
            );

        return detailDtos;
    }

    private StringBuffer createOfferTypeSql(Long subscriberId , Long offerId) {
        StringBuffer sql = new StringBuffer(SQL_SELECT_BASE);
                if(subscriberId != null){
                    sql.append(SQL_BY_SUBSCRIBER_ID);
                    sql.append(subscriberId);
                }else {
                    sql.append(SQL_BY_OFFER_ID);
                    sql.append(offerId);
                }

        return sql;
    }

    private ImmutableMap<String, Object> getParameter() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }

    private StringBuilder createSendMessageSql(Long subscriberId) {
        StringBuilder sql = new StringBuilder(SQL_SELECT_BASE_SEND_MESSAGE);
        sql.append(subscriberId);

        return sql;
    }

    private ImmutableMap<String, Object> getParameterSendMessage() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }


    @Override
    public MessageClientDto sendMessageClientDetailDto(Long subscriberId) {
        List<MessageClientDto> detailDtos = jdbcTemplate.query(
                createSendMessageSql(subscriberId).toString(), getParameterSendMessage(),
                (rs, rowNum) ->
                        new MessageClientDto(
                                rs.getString("ss.line_access_token"),
                                new CryptoConverter().convertToEntityAttribute(rs.getString("u.email")),
                                new CryptoConverter().convertToEntityAttribute(rs.getString("s.nickname"))
                        )
        );
        return (detailDtos != null && detailDtos.size() > 0) ? detailDtos.get(0) : null;
    }

    private ImmutableMap<String, Object> getParameterSendMessageToAssignCast() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }

    private StringBuilder createSendMessageSqlToAssignCast(Long offerId) {
        StringBuilder sql = new StringBuilder(SQL_SELECT_BASE_SEND_MESSAGE_TO_ASSIGN_CAST);
        sql.append(offerId);

        return sql;
    }

    @Override
    public MessageClientDesignatedOfferDto sendMessageClientToAssignCastDetailDto(Long offerId) {
        List<MessageClientDesignatedOfferDto> detailDtos = jdbcTemplate.query(
                createSendMessageSqlToAssignCast(offerId).toString(), getParameterSendMessageToAssignCast(),
                (rs, rowNum) ->
                        new MessageClientDesignatedOfferDto(
                                rs.getString("s.line_access_token"),
                                new CryptoConverter().convertToEntityAttribute(rs.getString("u.email")),
                                rs.getString("u.name"),
                                rs.getByte("u.type_id"),
                                rs.getLong("u.id")
                        )
        );
        return (detailDtos != null && detailDtos.size() > 0) ? detailDtos.get(0) : null;
    }
}
