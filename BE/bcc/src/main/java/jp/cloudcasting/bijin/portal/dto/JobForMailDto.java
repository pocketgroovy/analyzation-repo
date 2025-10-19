package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class JobForMailDto implements java.io.Serializable{
    private Long id;
    private String jobName;
    private String clientName;
    private Long clientId;
}
