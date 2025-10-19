package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonthAddName;
import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import reactor.util.annotation.Nullable;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

public interface ProductionPaymentStatementService {

    @Nullable
    Page<ProdPaymentStatementMonthAddName> getPage(Pageable pageable);

    @Nullable
    Page<ProdPaymentStatementMonthAddName> searchPage(String searchKey, Pageable pageable);

    ResultImportCsvDto importPaymentStatementData(MultipartFile csv) throws ExecutionException, InterruptedException, IOException;


    ResultImportCsvDto importPaymentStatementDetailData(MultipartFile csv) throws ExecutionException, InterruptedException, IOException;

    void delete(long id);
}
