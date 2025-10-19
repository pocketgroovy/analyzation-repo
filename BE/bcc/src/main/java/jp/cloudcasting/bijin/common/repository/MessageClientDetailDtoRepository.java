package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.MessageClientDetailDto;
import jp.cloudcasting.bijin.portal.dto.MessageClientDto;
import jp.cloudcasting.bijin.portal.dto.MessageClientDesignatedOfferDto;

import java.util.List;

public interface MessageClientDetailDtoRepository{
    List<MessageClientDetailDto> listDetailMessageClient(Long subscriberId , Long offerId);

    MessageClientDto sendMessageClientDetailDto(Long subscriberId);

    MessageClientDesignatedOfferDto sendMessageClientToAssignCastDetailDto(Long offerId);
}
