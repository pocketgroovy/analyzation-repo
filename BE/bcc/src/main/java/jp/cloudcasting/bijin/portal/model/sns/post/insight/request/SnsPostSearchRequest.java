package jp.cloudcasting.bijin.portal.model.sns.post.insight.request;

import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class SnsPostSearchRequest {
    boolean offerId;
    boolean offerName;
    boolean clientName;
    boolean profileCode;
    boolean castName;
    int pageNo;
    String searchValue;

    public SnsPostSearchRequest(SnsPostDraftSearchRequest request) {
        offerId = request.isOfferId();
        offerName = request.isOfferName();
        castName = request.isCastName();
        clientName = request.isClientName();
        profileCode = request.isProfileCode();
        pageNo = request.getPageNo();
        searchValue = request.getSearchValue();
    }

    public boolean isOfferId() {
        return offerId;
    }

    public void setOfferId(boolean offerId) {
        this.offerId = offerId;
    }

    public boolean isOfferName() {
        return offerName;
    }

    public void setOfferName(boolean offerName) {
        this.offerName = offerName;
    }

    public boolean isClientName() {
        return clientName;
    }

    public void setClientName(boolean clientName) {
        this.clientName = clientName;
    }

    public boolean isProfileCode() {
        return profileCode;
    }

    public void setProfileCode(boolean profileCode) {
        this.profileCode = profileCode;
    }

    public boolean isCastName() {
        return castName;
    }

    public void setCastName(boolean castName) {
        this.castName = castName;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public String getSearchValue() {
        return searchValue;
    }

    public void setSearchValue(String searchValue) {
        this.searchValue = searchValue;
    }
}
