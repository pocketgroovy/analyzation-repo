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
public class AllianceListDto {
    private Long id;
    private String name;
    private String subdomain;
    private Byte status;
    private Date created;
    private int clientCount;
    private int offerCount;
    public AllianceListDto(Alliance alliance) {
        this(
                alliance.getId(), 
                alliance.getName(), 
                alliance.getSubdomain(),
                alliance.getStatus(), 
                alliance.getCreated()
            );
    }

    public AllianceListDto(Long id, String name, String subdomain, Byte status, Date created) {
        this.id = id;
        this.name = name;
        this.subdomain = subdomain;
        this.status = status;
        this.created = created;
    }
}
