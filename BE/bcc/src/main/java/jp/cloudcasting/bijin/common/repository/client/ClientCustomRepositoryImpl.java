package jp.cloudcasting.bijin.common.repository.client;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClientCustomRepositoryImpl implements ClientCustomRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private final static String GET_NAME_AND_EMAIL_CLIENT_QUERY =
            "select u.name, u.email\n" +
                    "from job j\n" +
                    "         join client c on c.user_id = j.client_id\n" +
                    "         join user u on c.user_id = u.id\n" +
                    "where j.id = :jobId";

    @Override
    public ClientDto getNameAndEmail(Long jobId) {

        ImmutableMap.Builder<String, Object> BUILDER = new ImmutableMap.Builder<>();
        BUILDER.put("jobId", jobId);

        try {
            return jdbcTemplate.queryForObject(
                    GET_NAME_AND_EMAIL_CLIENT_QUERY,
                    BUILDER.build(),
                    (rs, rowNum) -> {
                        return new ClientDto(
                                rs.getString("u.name"),
                                rs.getString("u.email")
                        );
                    }
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}