package jp.cloudcasting.bijin.v2.service.impl;

import javax.transaction.Transactional;
import jp.cloudcasting.bijin.v2.repository.OfferRepository;
import jp.cloudcasting.bijin.v2.service.OfferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OfferServiceImpl implements OfferService {

    private final OfferRepository offerRepository;

    @Override
    @Transactional
    public Integer updateServiceCastFeeOfferByJobId(Float serviceCastFee, Long jobId) {
        return offerRepository.updateServiceCastFeeById(serviceCastFee, jobId);
    }
}
