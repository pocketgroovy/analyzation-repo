package jp.cloudcasting.bijin.v2.service;

import reactor.util.annotation.Nullable;

import java.util.Map;

public interface ProductionPaymentStatementDetailService {

    @Nullable
    Map<String, Object> findById(Long id);

}
