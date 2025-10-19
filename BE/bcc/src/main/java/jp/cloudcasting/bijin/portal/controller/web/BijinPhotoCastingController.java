package jp.cloudcasting.bijin.portal.controller.web;


import java.util.Map;
import java.util.HashMap;

import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



import jp.cloudcasting.bijin.portal.form.photocasting.PhotoCastingContactForm;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;



/**
 * PhotoCasting画面 コントローラ
 */
@Controller
@RequestMapping("photocasting")
@Transactional(readOnly = true)
public class BijinPhotoCastingController extends UserTypeController {

    private static String DEFAULT_TITLE = "お問い合わせフォーム｜CLOUDCASTING｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
    private static String DEFAULT_DESCRIPTION = "CLOUDCASTINGのお問い合わせフォームです。お急ぎの場合は、弊社サポートデスク（" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "）までお電話いただけますようお願い申し上げます。モデル、タレント、芸能人、講演会講師のキャスティングならCLOUDCASTING　14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
    private static String DEFAULT_KEYWORD = "CLOUDCASTING,クラウドキャスティング,お問い合わせ,メールでのお問い合わせ,モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会";

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    private static Map<Long, String> CONTACT_TYPE_LABEL = new HashMap<>();
    static {
        CONTACT_TYPE_LABEL.put(1L, "自社導入");
        CONTACT_TYPE_LABEL.put(2L, "代理店としてクライアントへ提案");
    }

    private static String CLIENT_CONTACT_ADDRESS = "photocasting@cloudcasting.jp";
    private static final String HEADER =
            "---------------------------------------------------------------------\n"
                    + "本メールは問い合わせへの自動返信です。\n"
                    + "---------------------------------------------------------------------\n"
                    + "\n"
                    + "この度はお問い合せありがとうございました。\n"
                    + "１～２営業日以内でご連絡致しますので、暫くお待ち下さい。\n"
                    + "ご不明な点、送信内容に誤りなどございましたら、下記連絡先まで直接\n"
                    + "お問い合わせください。\n";

    private static final String CLIENT_CONTACT_FOOTER =
            "******************************************\n"
                    + "CLOUDCASTING事務局\n"
                    + "平日10：00～19：00（土日祝日休み）\n"
                    + "client-contact@cloudcasting.jp\n"
                    + "\n"
                    + "BIJIN&Co.株式会社\n"
                    + Constants.CompanyDetail.ADDRESS
                    + "https://www.bijin-co.jp/\n"
                    + "******************************************";

    @Autowired
    MailerService mailerService;

    public BijinPhotoCastingController() {
        super("photocasting");
    }

    /**
     * LP PC
     *
     * @param model
     * @return
     */
    // @RequestMapping(value = "/", method = RequestMethod.GET)
    // public String pc(Model model) {

    //     return "photocasting/lp";
    // }

    /**
     * LP SP
     *
     * @param model
     * @return
     */
    // @RequestMapping(value = "sp/", method = RequestMethod.GET)
    // public String sp(Model model) {

    //     return "photocasting/lp_sp";
    // }


    /**
     * contact
     *
     * @param model
     * @return
     */
    // @RequestMapping(value = "contact/", method = RequestMethod.GET)
    // public String contact(Model model) {

    //     model.addAttribute("titleValue", DEFAULT_TITLE);
    //     model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
    //     model.addAttribute("Keyword", DEFAULT_KEYWORD);
    //     model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
    //     model.addAttribute("isLogin", isLogin());

    //     return "photocasting/contact";
    // }

    /**
     * メール送信
     *
     * @param form
     * @param model
     * @return
     */
    @RequestMapping(value = "sendMail", method = RequestMethod.POST)
    public String sendMail(@ModelAttribute("photoCastingContactForm") PhotoCastingContactForm form, Model model) {

        sendContactMailForCustomer(form);

        return "redirect:thanks/";
    }
    
    /**
     * サンクスページ
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "thanks/", method = RequestMethod.GET)
    public String thanks(Model model) {

        model.addAttribute("titleValue", DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
        model.addAttribute("Keyword", DEFAULT_KEYWORD);
        model.addAttribute("isLogin", isLogin());

        return "photocasting/thanks";
    }

    /**
     * メール送信処理
     * @param form
     * @return
     */
    private String sendContactMailForCustomer(PhotoCastingContactForm form) {
        String subject = "［photocasting］【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();
        String body = makeMailBodyForCustomer(form);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            mailerService.sendMail(CLIENT_CONTACT_ADDRESS, subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }

    /**
     * メール本文作成
     * @param form
     * @return
     */
    private String makeMailBodyForCustomer(PhotoCastingContactForm form) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        body += makeInputCommonData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */
        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }
    /**
     * 入力データを文字列にする
     * @param form
     * @return
     */
    private String makeInputCommonData(PhotoCastingContactForm form) {
        String data = 
                  "【 貴社名 】 " + form.getCompany() + "\n"
                + "【 担当者名 】 " + form.getName() + "\n"
                + "【 電話番号 】 " + form.getTel() + "\n"
                + "【 メールアドレス 】 " + form.getEmail() + "\n"
                + "【 貴社URL 】 " + form.getUrl() + "\n"
                + "【 希望用途 】 " + CONTACT_TYPE_LABEL.get((long)form.getContactType()) + "\n"
                + "【 内容詳細 】 " + "\n" + form.getEtc() + "\n";

        return data;
    }


    private boolean isLogin() {
        String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
            return true;
        }else{
            return false;
        }
    }

}
