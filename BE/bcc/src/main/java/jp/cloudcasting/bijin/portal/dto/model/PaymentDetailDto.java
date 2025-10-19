package jp.cloudcasting.bijin.portal.dto.model;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 支払い明細 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class PaymentDetailDto {
    private long id;
    private long version;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private String clientName;
    private Date workEndDatetime;
    private Integer appearanceFee;
    private Double taxCost;
    private Double managementCost;
    private Double castCost;

    private Byte imageUsageNoLimit;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Boolean acceptsSuggestions;
    private String contentionScope;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private String informationPlace;
    private Byte snsUsage;
    private String snsUrl;

    private Date operatedDatetime;
    private boolean castReportFlag;
    private List<UpdateFeeDto> updateFee;
    private Integer addFeeTotal;

    private Boolean updateOrderFlag;
    private Long orderId;

    public PaymentDetailDto(Job job,Integer addFee, List<UpdateFeeDto> dto, long userId) {
        this(
                job.getId(),
                job.getVersion(),
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
                job.getJobName(),
                job.getJobType(),
                job.getClientName(),
                job.getWorkEndDatetime(),
                job.getAppearanceFee(),
                (job.getAppearanceFee()+addFee) < 1000000? (job.getAppearanceFee()+addFee)*0.1021 : ((job.getAppearanceFee()+addFee)*0.1021) + (((job.getAppearanceFee()+addFee) -1000000)*0.2042),
                (job.getAppearanceFee() != null || addFee != null)? (job.getAppearanceFee()+addFee)*0.1 :null,
                (job.getAppearanceFee()+addFee) < 1000000? (job.getAppearanceFee()+addFee) - (job.getAppearanceFee()+addFee)*0.1021 : (job.getAppearanceFee()+addFee) - (job.getAppearanceFee()+addFee)*0.1021 - (((job.getAppearanceFee()+addFee) -1000000)*0.2042),
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageNoLimit() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getAcceptsSuggestions() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionScope() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationRelease() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationPlace() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUsage() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUrl() : null,
                getOperatedDatetime(job.subscribers,job.offers,userId),
                checkCastReport(job.subscribers,job.offers,userId),
                dto,
                addFee,
                null,
                null
        );
    }

    public PaymentDetailDto(SettlementOrder order,long userId) {
        this(
                order.getJob().getId(),
                order.getJob().getVersion(),
                BigIntObfuscator.obfuscate(order.getJob().getId()),
                order.getJob().getJobName(),
                order.getJob().getJobType(),
                order.getJob().getClientName(),
                order.getAddSettlementFlag() ? order.getTransactionDatetime() : order.getJob().getWorkEndDatetime(),
                order.getRemuneration(),
                (order.getRemuneration()) < 1000000? order.getRemuneration()*0.1021 : (order.getRemuneration()*0.1021) + ((order.getRemuneration() -1000000)*0.2042),
                order.getRemuneration()*0.1,
                (order.getRemuneration()) < 1000000 ? order.getRemuneration() - order.getRemuneration()*0.1021 : order.getRemuneration() - order.getRemuneration()*0.1021 - ((order.getRemuneration() -1000000)*0.2042),
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getImageUsageNoLimit() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getImageUsageStart() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getImageUsageEnd() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getAcceptsSuggestions() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getContentionScope() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getContentionStart() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getContentionEnd() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getInformationRelease() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getInformationPlace() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getSnsUsage() : null,
                order.getJob().getOfferItem() != null ? order.getJob().getOfferItem().getSnsUrl() : null,
                getOperatedDatetime(order.getJob().subscribers,order.getJob().offers,userId),
                checkCastReport(order.getJob().subscribers,order.getJob().offers,userId),
                null,
                null,
                order.getAddSettlementFlag(),
                order.getOrderId()
        );
    }

    public PaymentDetailDto(Job job,long userId) {
        this(
                job.getId(),
                job.getVersion(),
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
                job.getJobName(),
                job.getJobType(),
                job.getClientName(),
                job.getWorkEndDatetime(),
                job.getAppearanceFee(),
                job.getAppearanceFee() < 1000000? job.getAppearanceFee()*0.1021 : (job.getAppearanceFee()*0.1021) + ((job.getAppearanceFee() -1000000)*0.2042),
                job.getAppearanceFee() != null? job.getAppearanceFee()*0.1 :null,
                job.getAppearanceFee() < 1000000? job.getAppearanceFee() - job.getAppearanceFee()*0.1021 : job.getAppearanceFee() - job.getAppearanceFee()*0.1021 - ((job.getAppearanceFee() -1000000)*0.2042),
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageNoLimit() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getAcceptsSuggestions() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionScope() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationRelease() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationPlace() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUsage() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUrl() : null,
                getOperatedDatetime(job.subscribers,job.offers,userId),
                checkCastReport(job.subscribers,job.offers,userId),
                null,
                null,
                null,
                null
        );
    }

    //キャストが完了報告をしているか確認
    public static boolean checkCastReport(final List<Subscriber> subscribers, final List<Offer> offers,final long userId){
        boolean check = false;
        if(!subscribers.isEmpty() && offers.isEmpty()){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getModelId() == userId){
                    if(subscriber.getReport() != null) {
                        for(Report report : subscriber.getReport()){
                            if(report.getReporterType() == 2)check = true;
                        }
                    }
                }
            }
        }else if(subscribers.isEmpty() && !offers.isEmpty()){
            for(Offer offer : offers){
                if(offer.getUserByReceiverId().getId() == userId){
                    if(offer.getReport() != null){
                        for(Report report : offer.getReport()){
                            if(report.getReporterType() == 2)check = true;
                        }
                    }
                }
            }
        }else {

        }
        return check;
    }

    //キャストの完了報告を登録した際の実際にお仕事完了した日を取得
    public static Date getOperatedDatetime(final List<Subscriber> subscribers, final List<Offer> offers, final long userId){
        Date operatedDatetime = null;
        if(!subscribers.isEmpty() && offers.isEmpty()){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getModelId() == userId){
                    if(subscriber.getReport() != null) {
                        for(Report report : subscriber.getReport()){
                            if(report.getReporterType() == 2)operatedDatetime = report.getOperatedDatetime();
                        }
                    }
                }
            }
        }else if(subscribers.isEmpty() && !offers.isEmpty()){
            for(Offer offer : offers){
                if(offer.getUserByReceiverId().getId() == userId){
                    if(offer.getReport() != null){
                        for(Report report : offer.getReport()){
                            if(report.getReporterType() == 2)operatedDatetime = report.getOperatedDatetime();
                        }
                    }
                }
            }
        }else {

        }
        return operatedDatetime;
    }
    
}
