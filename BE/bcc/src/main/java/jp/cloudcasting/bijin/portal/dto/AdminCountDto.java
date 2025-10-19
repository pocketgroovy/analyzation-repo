package jp.cloudcasting.bijin.portal.dto;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class AdminCountDto {

	private int allCastCount; //全キャスト数
	private int sumAllApplicationCount; //全キャストの当月までの累計応募回数
	private int sumAllApplicationCastCount; //全キャストの当月までの累計応募者数
	private int sumAllDesignationCount; //全キャストの当月までの累計指名された回数
	private int sumAllDesignationCastCount; // 全キャストの当月までの累計指名された人数
	private int sumAllMonthlyApplicationCount; //当月のキャスト全応募回数
	private int sumAllMonthlyApplicationCastCount; //当月のキャスト全応募者数
	private int sumAllMonthlyDesignationCount; //当月の全指名された回数
	private int sumAllMonthlyDesignationCastCount; //当月の全指名された人数
	
//	private int sumMonthlyApplicationDesignationEstablishmentCount; // 当月の起用確定数
	private int sumMonthlyApplicationDesignationCount; //当月の稼働数（予定）
	private int sumMonthlyApplicationEstablishmentCastCount;
	private int sumMonthlyDesignationEstablishmentCastCount;
	
	private int allClientCount; //全クライアント数
	private int sumAllClientApplicationCount; //登録された累積募集案件数
	private int sumAllClientDesignationCount; //登録された累積指名案件数
	private int offerClientCount; //当月までのオファー実績アカウント数
	private int sumMonthlyClientApplicationCount; //今月の募集案件数
	private int sumMonthlyClientDesignationCount; //今月の指名案件数
	private int monthlyLoginClientCount; //ログインクライアントアカウント数
	private int monthlyOfferClientCount; //今月のオファー実績アカウント数
	
	
	private int allApplicationEstablishmentCount; //累積起用確定募集件数
	private int allDesignationEstablishmentCount; //累積起用確定指名件数
	
	private int allEstablishmentCount; //累積起用確定件数
	
	private int allLoginClientCount;
	
	private int sumMonthlyAppointment;
	
	public AdminCountDto(
			int allCastCount,
			int sumAllApplicationCount,
			int sumAllApplicationCastCount,
			int sumAllDesignationCount,
			int sumAllDesignationCastCount,
			int sumAllMonthlyApplicationCount,
			int sumAllMonthlyApplicationCastCount,
			int sumAllMonthlyDesignationCount,
			int sumAllMonthlyDesignationCastCount,
//			int sumMonthlyApplicationDesignationEstablishmentCount,
//			int sumMonthlyApplicationDesignationCount,
			int sumMonthlyApplicationEstablishmentCastCount,
			int sumMonthlyDesignationEstablishmentCastCount,
			int allClientCount,
			int sumAllClientApplicationCount,
			int sumAllClientDesignationCount,
			int offerClientCount,
			int sumMonthlyClientApplicationCount,
			int sumMonthlyClientDesignationCount,
			int monthlyLoginClientCount,
			int monthlyOfferClientCount,
			int allApplicationEstablishmentCount,
			int allDesignationEstablishmentCount,
			int allLoginClientCount,
			int sumMonthlyAppointment
			){
		this.allCastCount = allCastCount;
		this.sumAllApplicationCount = sumAllApplicationCount;
		this.sumAllApplicationCastCount = sumAllApplicationCastCount;
		this.sumAllDesignationCount = sumAllDesignationCount;
		this.sumAllDesignationCastCount = sumAllDesignationCastCount;
		this.sumAllMonthlyApplicationCount = sumAllMonthlyApplicationCount;
		this.sumAllMonthlyApplicationCastCount = sumAllMonthlyApplicationCastCount;
		this.sumAllMonthlyDesignationCount = sumAllMonthlyDesignationCount;
		this.sumAllMonthlyDesignationCastCount = sumAllMonthlyDesignationCastCount;
//		this.sumMonthlyApplicationDesignationEstablishmentCount = sumMonthlyApplicationDesignationEstablishmentCount;
//		this.sumMonthlyApplicationDesignationCount = sumMonthlyApplicationDesignationCount;

        this.sumMonthlyApplicationEstablishmentCastCount = sumMonthlyApplicationEstablishmentCastCount;
        this.sumMonthlyDesignationEstablishmentCastCount = sumMonthlyDesignationEstablishmentCastCount;
        
		this.allClientCount = allClientCount;
		this.sumAllClientApplicationCount = sumAllClientApplicationCount;
		this.sumAllClientDesignationCount = sumAllClientDesignationCount;
		this.offerClientCount = offerClientCount;
		this.sumMonthlyClientApplicationCount = sumMonthlyClientApplicationCount;
		this.sumMonthlyClientDesignationCount = sumMonthlyClientDesignationCount;
		this.monthlyLoginClientCount = monthlyLoginClientCount;
		this.monthlyOfferClientCount = monthlyOfferClientCount;
		this.allApplicationEstablishmentCount = allApplicationEstablishmentCount;
		this.allDesignationEstablishmentCount = allDesignationEstablishmentCount;
		this.allEstablishmentCount = this.allApplicationEstablishmentCount + this.allDesignationEstablishmentCount;
		this.allLoginClientCount = allLoginClientCount;
		this.sumMonthlyAppointment = sumMonthlyAppointment;
	}
	
}
