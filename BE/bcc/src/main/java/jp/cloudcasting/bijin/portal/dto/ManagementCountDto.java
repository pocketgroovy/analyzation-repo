package jp.cloudcasting.bijin.portal.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class ManagementCountDto {
    private int castCount;
    private int clientCount;
    private int monthlyApplicationCastCount;
    private int monthlyAppointmentJobCount;
    private int monthlyAppointmentCastCount;
    private long monthlyClientRegistrationJob;
    private long monthlyClientRegistrationOffer;
    private String agencyCode;
    private long monthlyApplicationDesignationEstabilishmentCount;
    private long monthlyApplicationDesignationCount;

    //オーガナイザーログイン時用
    public ManagementCountDto(
            int castCount,
            int clientCount,
            int monthlyApplicationCastCount,
            int monthlyAppointmentJobCount,
            int monthlyAppointmentCastCount,
            String agencyCode,
            int monthlyApplicationDesignationEstabilishmentCount,
            int monthlyApplicationDesignationCount
            ) {
        this.castCount = castCount;
        this.clientCount = clientCount;
        this.monthlyApplicationCastCount = monthlyApplicationCastCount;
        this.monthlyAppointmentJobCount = monthlyAppointmentJobCount;
        this.monthlyAppointmentCastCount = monthlyAppointmentCastCount;
        this.agencyCode = agencyCode;
        this.monthlyApplicationDesignationEstabilishmentCount = monthlyApplicationDesignationEstabilishmentCount;
        this.monthlyApplicationDesignationCount = monthlyApplicationDesignationCount;
    }

    //エージェントログイン時用
    public ManagementCountDto(
            int castCount,
            int clientCount,
            int monthlyApplicationCastCount,
            int monthlyAppointmentJobCount,
            int monthlyAppointmentCastCount,
            long monthlyClientRegistrationJob,
            long monthlyClientRegistrationOffer,
            String agencyCode,
            int monthlyApplicationDesignationEstabilishmentCount,
            int monthlyApplicationDesignationCount) {
        this.castCount = castCount;
        this.clientCount = clientCount;
        this.monthlyApplicationCastCount = monthlyApplicationCastCount;
        this.monthlyAppointmentJobCount = monthlyAppointmentJobCount;
        this.monthlyAppointmentCastCount = monthlyAppointmentCastCount;
        this.monthlyClientRegistrationJob = monthlyClientRegistrationJob;
        this.monthlyClientRegistrationOffer = monthlyClientRegistrationOffer;
        this.agencyCode = agencyCode;
        this.monthlyApplicationDesignationEstabilishmentCount = monthlyApplicationDesignationEstabilishmentCount;
        this.monthlyApplicationDesignationCount = monthlyApplicationDesignationCount;
    }
}
