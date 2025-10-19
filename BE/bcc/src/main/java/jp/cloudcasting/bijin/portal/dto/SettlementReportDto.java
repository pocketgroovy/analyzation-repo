package jp.cloudcasting.bijin.portal.dto;

import java.util.List;

import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.Offer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 決済報告 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class SettlementReportDto {
	private SearchBijinModelDto model;
	private OfferDto offer;
	private SubscriberDto subscriber;
    private Byte evaluation;
    private Byte status;
    private long allCount;
    private long absenceCount;
    private String review;
    private Boolean isComplete;
    private Boolean isNonReport;

    public SettlementReportDto(Offer offer,long allCount,long absenceCount,Boolean isComplete) {
    	this.isNonReport= true;
    	this.offer = new OfferDto(offer);
    	if(offer.getUserByReceiverId().getTypeId()==2) {
    		this.model= new SearchBijinModelDto(new ModelDto(offer.getUserByReceiverId().getModels().iterator().next()),null,null,null,null,null,null, null, null);
    	} else {
			this.model = new SearchBijinModelDto(new TalentDto(offer.getUserByReceiverId().getModels().iterator().next()), null, null, null, null, null, null, null, null, null);
    	}
    	this.allCount=allCount;
    	this.absenceCount=absenceCount;
    	if(offer.getReport().size()>0) {
    		setClientReport(offer.getReport());
    	}
    	this.isComplete=isComplete;
    }

    public SettlementReportDto(Subscriber subscriber,long allCount,long absenceCount,Boolean isComplete) {
    	this.isNonReport= true;
    	this.subscriber = new SubscriberDto(subscriber);
    	if(subscriber.getModel().getUser().getTypeId()==2) {
			this.model= new SearchBijinModelDto(new ModelDto(subscriber.getModel()),null,null,null,null,null,null, null, null);
    	} else {
			this.model = new SearchBijinModelDto(new TalentDto(subscriber.getModel()), null, null, null, null, null, null, null, null, null);
    	}
    	this.allCount=allCount;
    	this.absenceCount=absenceCount;
    	if(subscriber.getReport().size()>0) {
    		setClientReport(subscriber.getReport());
    	}
    	this.isComplete=isComplete;
    }

    private Report setClientReport(List<Report> reports){
		Report clientReport = null;
		for(Report report : reports){
			if(report.getReporterType()==1){
				clientReport = report;
				break;
			}
		}
		if(clientReport!=null) {
			this.evaluation=clientReport.getEvaluation();
			this.status=clientReport.getStatus();
			this.review=clientReport.getReview();
			if (clientReport.getEvaluation() != null && clientReport.getStatus() != null) {
				this.isNonReport=false;
			}
		}
		return clientReport;
    }
}
