package jp.cloudcasting.bijin.portal.dto.enterprise;

import javax.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.entity.CryptColumns;

/**
 * client as production
 */
@Converts({
        @Convert(attributeName = "email", converter = CryptoConverter.class),
})
@Data
@AllArgsConstructor
@ToString
public class EnterpriseSummaryDto implements java.io.Serializable, CryptColumns {

    public static java.util.List<String> CRYPT_COLUMNS = com.google.common.collect.ImmutableList.of("email");

    @Override
    public java.util.List<String> cryptColumns() { return CRYPT_COLUMNS; }

    private Long id;
    private String email;
    private String name;
    private String agencyCode;
    private Long clientId;

}