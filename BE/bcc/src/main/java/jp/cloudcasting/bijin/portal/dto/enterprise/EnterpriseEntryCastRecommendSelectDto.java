package jp.cloudcasting.bijin.portal.dto.enterprise;

import java.util.Date;
import java.util.List;

import jp.cloudcasting.bijin.portal.util.ProfileUtil;
import lombok.Data;
import lombok.ToString;

/**
 * DTO
 */
@Data
// @AllArgsConstructor
@ToString
public class EnterpriseEntryCastRecommendSelectDto {

    private long userId;
    private String profileCode;
    private String email;
    private String name;
    private String bmsImageHash1;
    private String image2;
    private Date birthdate;
    private String gender;
    private byte currentPrefecturesId;
    private byte prefectureId;
    private String occupation;
    private short height;
    private String myAppeal;
    private List<Long> castGenreIdList;
    private String wishWorkPrefectureId;
    private String experience;
    private String performance;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String tel;
    private String zip;
    private String address1;
    private String twitterAccountName;
    private int twitterFollowerCount;
    private String instagramAccount;
    private int instagramFollowerCount;
    private boolean entryFlg;
    private boolean entryAbleProfileFlg;
    private Byte castRecommendStatus;
    private Byte reasonSendingProposal;
    private String detailedReason;

    public EnterpriseEntryCastRecommendSelectDto(
        long userId, 
        String profileCode, 
        String email, 
        String name, 
        String bmsImageHash1,
        String image2, 
        Date birthdate, 
        String gender, 
        byte currentPrefecturesId, 
        byte prefectureId,
        String occupation, 
        short height, 
        String myAppeal, 
        List<Long> castGenreIdList, 
        String wishWorkPrefectureId,
        String experience, 
        String performance, 
        String lastName, 
        String firstName, 
        String lastNameKana,
        String firstNameKana, 
        String tel, 
        String zip, 
        String address1, 
        String twitterAccountName,
        int twitterFollowerCount, 
        String instagramAccount, 
        int instagramFollowerCount, 
        boolean entryFlg,
        Byte castRecommendStatus,
        Byte reasonSendingProposal,
        String detailedReason
    ) {
        this.userId = userId;
        this.profileCode = profileCode;
        this.email = email;
        this.name = name;
        this.bmsImageHash1 = bmsImageHash1;
        this.image2 = image2;
        this.birthdate = birthdate;
        this.gender = gender;
        this.currentPrefecturesId = currentPrefecturesId;
        this.prefectureId = prefectureId;
        this.occupation = occupation;
        this.height = height;
        this.myAppeal = myAppeal;
        this.castGenreIdList = castGenreIdList;
        this.wishWorkPrefectureId = wishWorkPrefectureId;
        this.experience = experience;
        this.performance = performance;
        this.lastName = lastName;
        this.firstName = firstName;
        this.lastNameKana = lastNameKana;
        this.firstNameKana = firstNameKana;
        this.tel = tel;
        this.zip = zip;
        this.address1 = address1;
        this.twitterAccountName = twitterAccountName;
        this.twitterFollowerCount = twitterFollowerCount;
        this.instagramAccount = instagramAccount;
        this.instagramFollowerCount = instagramFollowerCount;
        this.entryFlg = entryFlg;
        this.entryAbleProfileFlg = ProfileUtil.isEntryAbleProfile(
                                                                 name, 
                                                                 bmsImageHash1,
                                                                 myAppeal,
                                                                 experience,
                                                                 lastName, 
                                                                 firstName, 
                                                                 lastNameKana, 
                                                                 firstNameKana, 
                                                                 tel
                                                                 );
        this.castRecommendStatus = castRecommendStatus;
        this.reasonSendingProposal = reasonSendingProposal;
        this.detailedReason = detailedReason;
    }

}
