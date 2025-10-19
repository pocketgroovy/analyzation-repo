package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.service.DatabaseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * クライアント REST API コントローラ
 */
@RestController
@RequestMapping("castlist/api")
@Transactional(readOnly = true)
public class BijinCastListRestController {

    @Autowired
    DatabaseService databaseService;

    //60秒以上使用されていないスレッドは廃棄する
    ExecutorService executor = Executors.newCachedThreadPool();

    @RequestMapping(value = "home/search/{urlCode}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ModelLimitDto> getSearchModelsPage(
            @PathVariable String urlCode,
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam int[] regionIds,
            @RequestParam Optional<Integer> minAge,
            @RequestParam Optional<Integer> maxAge,
            @RequestParam Optional<Integer> minHeight,
            @RequestParam Optional<Integer> maxHeight,
            @RequestParam Optional<String> keyword,
            @RequestParam Optional<String> order,
            @RequestParam Optional<String> sortColumn
    ){
        List<Byte> regionIdList = new ArrayList<Byte>();
        for(int regionId : regionIds) {
            regionIdList.add((byte)regionId);
        }
        TagCastlistDto dto = databaseService.getCastlistByUrlCode(urlCode);
        return databaseService.getCastlistModelsPage(regionIdList,minAge.orElse(0),maxAge.orElse(0),minHeight.orElse(0),maxHeight.orElse(0),null,keyword.orElse(null),pageNumber, pageSize,"search",dto.getTagId(),order.orElse("desc"),sortColumn.orElse("instagram"));
    }
}
