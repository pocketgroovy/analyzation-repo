package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.ClientRegisterAlertRepository;
import jp.cloudcasting.bijin.portal.dto.ClientRegisterAlertDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
public class ClientRegisterAlertRepositoryImp implements ClientRegisterAlertRepository {

    private static final String SQL_FIND_CLIENT_REGISTER_ALERT_BY_ID = new StringBuilder()
            .append("SELECT ")
                .append("c.user_id, ")
                .append("u.name, ")
                .append("c.staff_name, ")
                .append("u.email, ")
                .append("c.usage_corporate_abbreviation, ")
                .append("c.corporate_abbreviation ")
            .append("FROM ")
                .append("client c INNER JOIN user u on c.user_id = u.id ")
            .append("WHERE ")
                .append("c.user_id = :userId").toString();

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public ClientRegisterAlertDto findById(Long id) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("userId", id);

        try {
            ClientRegisterAlertDto dto = jdbcTemplate.queryForObject(
                    SQL_FIND_CLIENT_REGISTER_ALERT_BY_ID,
                    builder.build(),
                    (rs, rowNum) -> {
                        return new ClientRegisterAlertDto(
                                rs.getLong("c.user_id"),
                                rs.getString("u.name"),
                                Crypto.decrypt(rs.getString("c.staff_name")),
                                Crypto.decrypt(rs.getString("u.email")),
                                rs.getByte("c.usage_corporate_abbreviation"),
                                rs.getString("c.corporate_abbreviation")
                        );
                    }
            );

            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
