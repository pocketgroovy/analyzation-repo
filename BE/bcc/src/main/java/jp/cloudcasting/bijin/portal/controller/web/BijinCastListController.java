package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ModelLimitDto;
import jp.cloudcasting.bijin.portal.dto.TagCastlistDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * キャスト一覧画面 コントローラ
 */
@Controller
@RequestMapping("castlist")
@Transactional(readOnly = true)
public class BijinCastListController extends UserTypeController {

    private static String PAGE_FIXED_TITLE = "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    DatabaseService databaseService;

    public BijinCastListController() {
        super("castlist");
    }

    //キャストジャンル一覧ページ
    @RequestMapping("/")
    public String getCastgenrePage(Model model) {
        List<TagCastlistDto> dto = databaseService.getCastgenreListPage();
        model.addAttribute("castgenreList", jsonObjectHelper.generate(dto));
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        // clientログイン判定
        model.addAttribute("isLogin", isLogin());

        return "castlist/index";
    }

    //キャスト一覧ページ
    @RequestMapping("{urlCode}")
    public String getIndexPage(Model model, @PathVariable String urlCode) {

        // clientログイン判定
        model.addAttribute("isLogin", isLogin());

        if (urlCode != null) {
            TagCastlistDto dto = databaseService.getCastlistByUrlCode(urlCode);
            model.addAttribute("castlist", jsonObjectHelper.generate(dto));
            Page<ModelLimitDto> page = databaseService.getCastlistModelsPage(null, 0, 0, 0, 0, null, null, 0, Constants.View.SIZE_PER_PAGE, "search", dto.getTagId(), null, null);
            model.addAttribute("page", jsonObjectHelper.generate(page));

            model.addAttribute("titleValue", dto.getTitle() + " | " + PAGE_FIXED_TITLE + " | 1ページ");
            model.addAttribute("pageValue", "1");
            model.addAttribute("descriptionValue", dto.getDescription());
            if (dto.getOgImage() != null) {
                model.addAttribute("ogUrlImage", "/uploaded/castlist/" + dto.getId() + "/" + dto.getOgImage());
            } else {
                model.addAttribute("ogUrlImage", "/uploaded/castlist/" + dto.getId() + "/" + dto.getCastgenreImage());
            }
            model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
            model.addAttribute("urlCode", dto.getUrlCode());
            return "castlist/cast";
        } else {
            return "error";
        }
    }

    @RequestMapping(value = "search/{urlCode}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public String getSearchCastPages(
            @PathVariable String urlCode,
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam("r") int[] regionIds,
            @RequestParam("ia") Optional<Integer> minAge,
            @RequestParam("xa") Optional<Integer> maxAge,
            @RequestParam("ih") Optional<Integer> minHeight,
            @RequestParam("xh") Optional<Integer> maxHeight,
            @RequestParam("w") Optional<String> keyword,
            @RequestParam("c") Optional<String> sortColumn,
            Model model
    ) {
        List<Byte> regionIdList = new ArrayList<Byte>();
        for (int regionId : regionIds) {
            regionIdList.add((byte) regionId);
        }
        TagCastlistDto dto = databaseService.getCastlistByUrlCode(urlCode);
        model.addAttribute("castlist", jsonObjectHelper.generate(dto));
        Page<ModelLimitDto> page = databaseService.getCastlistModelsPage(regionIdList, minAge.orElse(0), maxAge.orElse(0), minHeight.orElse(0), maxHeight.orElse(0), null, keyword.orElse(null), pageNumber, pageSize, "search", dto.getTagId(), "desc", sortColumn.orElse("instagram"));
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("titleValue", dto.getTitle() + " | " + PAGE_FIXED_TITLE + " | " + Integer.toString(pageNumber+1) + "ページ");
        model.addAttribute("pageValue", Integer.toString(pageNumber+1));
        model.addAttribute("descriptionValue", dto.getDescription());

        if (dto.getOgImage() != null) {
            model.addAttribute("ogUrlImage", "/uploaded/castlist/" + dto.getId() + "/" + dto.getOgImage());
        } else {
            model.addAttribute("ogUrlImage", "/uploaded/castlist/" + dto.getId() + "/" + dto.getCastgenreImage());
        }
        model.addAttribute("urlCode", dto.getUrlCode());
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        // clientログイン判定
        model.addAttribute("isLogin", isLogin());

        return "castlist/cast";
    }

    private boolean loginDecision() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		}else{
			return false;
		}
	}

	private boolean isLogin() {
        return this.loginDecision();
    }
}