package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.ModelItemsCount;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;


@Data
@AllArgsConstructor
public class ModelItemsCountDto implements Serializable{

    private int unreadMessages;
    private int unreadOfferMessage;
    private int receivedJobs;
    private int receivedOffers;
    private int notCompletedJobs; // 未完了状態の募集案件
    private int notCompletedOffers; // 未完了状態の指名案件
    //Hblab 20210113 : Number of unread messages sent from production
    private int unreadMessagesFromProduct;

    public ModelItemsCountDto() {
    	
    }

    public ModelItemsCountDto(ModelItemsCount model) {
        this.unreadMessages = model.getUnreadMessages();
        this.unreadOfferMessage = model.getUnreadOfferMessage();
        this.receivedJobs = model.getReceivedJobs();
        this.receivedOffers = model.getReceivedOffers();
        this.notCompletedJobs = model.getNotCompletedJobs();
        this.notCompletedOffers = model.getNotCompletedOffers();
        //Hblab 20210113 : Set value for unreadMessagesFromProduct when init
        this.unreadMessagesFromProduct = model.getUnreadMessagesFromProduct();
    }
    
}
