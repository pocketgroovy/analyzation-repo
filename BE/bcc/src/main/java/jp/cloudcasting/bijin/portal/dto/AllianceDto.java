package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Data
@AllArgsConstructor
@ToString
public class AllianceDto {
    private Long id;
    private String name;
    private String subdomain;
    private Byte status;
    private Date created;
    public AllianceDto(Alliance alliance) {
        this(
                alliance.getId(), 
                alliance.getName(), 
                alliance.getSubdomain(),
                alliance.getStatus(), 
                alliance.getCreated()
            );
    }
}
