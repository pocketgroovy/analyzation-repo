package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.ClientCarousel;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.ClientCarouselRepository;
import jp.cloudcasting.bijin.portal.dto.ShiftDisplayOrderDto;
import jp.cloudcasting.bijin.portal.form.CreateClientCarouselForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

@Service
public class ClientCarouselService {
    @Autowired
    private ClientCarouselRepository clientCarouselRepository;

    private static final Integer MAX_NUMBER_CLIENT_CAROUSEL = 20;

    private static final String MESSAGE_CLIENT_CAROUSEL_NOT_FOUND = "Client carousel not found. Client carousel id %s";

    public List<ClientCarousel> getAllClientCarousel() {
        return clientCarouselRepository.findAllByOrderByDisplayOrderAsc();
    }

    public ClientCarousel addClientCarousel(CreateClientCarouselForm form) {
        if (clientCarouselRepository.count() >= MAX_NUMBER_CLIENT_CAROUSEL) {
            return null;
        }
        ClientCarousel clientCarousel = new ClientCarousel(form.getBannerImg(), form.getDestinationUrl(), form.getTarget(), form.getAlt(), form.getStatus());
        clientCarousel.setDisplayOrder((int) (clientCarouselRepository.count() + 1));
        return clientCarouselRepository.save(clientCarousel);
    }

    @Transactional
    public void deleteClientCarousel(Long id) {
        ClientCarousel clientCarousel = getClientCarousel(id);
        clientCarouselRepository.delete(clientCarousel);
        clientCarouselRepository.updateDisplayOrders(clientCarousel.getDisplayOrder());
    }

    public void shiftDisplayOrder(Long id, ShiftDisplayOrderDto dto) {
        ClientCarousel clientCarousel = getClientCarousel(id);
        if (dto.getNewDisplayOrder() < clientCarouselRepository.count()) {
            if (clientCarousel.getDisplayOrder() > dto.getNewDisplayOrder()) {
                clientCarouselRepository.shiftDowDisplayOrder(clientCarousel.getDisplayOrder(), dto.getNewDisplayOrder());
            } else {
                clientCarouselRepository.shiftUpDisplayOrder(clientCarousel.getDisplayOrder(), dto.getNewDisplayOrder());
            }

            clientCarouselRepository.updatePosition(id, dto.getNewDisplayOrder());
        }
    }

    public ClientCarousel updateClientCarousel(Long id, CreateClientCarouselForm form) {
        ClientCarousel clientCarousel = getClientCarousel(id);
        if (form.getBannerImg() != null) {
            clientCarousel.setBannerImg(form.getBannerImg());
        }
        clientCarousel.setDestinationUrl(form.getDestinationUrl());
        clientCarousel.setTarget(form.getTarget());
        clientCarousel.setAlt(form.getAlt());
        clientCarousel.setStatus(form.getStatus());
        return clientCarouselRepository.save(clientCarousel);
    }

    public ClientCarousel getClientCarousel(Long id) {
        return clientCarouselRepository.findById(id)
                .orElseThrow(() -> new BCCEntityNotFoundException(String.format(MESSAGE_CLIENT_CAROUSEL_NOT_FOUND, id)));
    }

}
