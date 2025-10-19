package jp.cloudcasting.bijin.portal.controller.web;


import java.util.ArrayList;
import jp.cloudcasting.bijin.common.entity.AllianceCustom;
import jp.cloudcasting.bijin.common.service.IpAddressService;
import jp.cloudcasting.bijin.common.service.SendMailToAddress;
import jp.cloudcasting.bijin.portal.UUIDGenerator;
import jp.cloudcasting.bijin.portal.dto.AllianceCustomDto;

import jp.cloudcasting.bijin.portal.form.CollaborationContactForm;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import java.util.Objects;

import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartFile;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.IOException;
import java.util.UUID;

import jp.cloudcasting.bijin.portal.form.ContactForm;
import jp.cloudcasting.bijin.portal.form.ContactFormBase;
import jp.cloudcasting.bijin.portal.form.ContactType3Form;
import jp.cloudcasting.bijin.portal.form.PreLoginClientLpContactForm;
import jp.cloudcasting.bijin.portal.form.ProductionContactForm;
import jp.cloudcasting.bijin.portal.form.PromotionContactForm;
import jp.cloudcasting.bijin.portal.form.TiktokContactForm;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;

import org.apache.commons.lang3.StringUtils;

// for analyze

/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("contact")
@Transactional(readOnly = true)
public class BijinContactController extends UserTypeController {

    private static String DEFAULT_TITLE = "お問い合わせフォーム｜CLOUDCASTING｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
    private static String DEFAULT_DESCRIPTION = "CLOUDCASTINGのお問い合わせフォームです。お急ぎの場合は、弊社サポートデスク（" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "）までお電話いただけますようお願い申し上げます。モデル、タレント、芸能人、講演会講師のキャスティングならCLOUDCASTING　14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
    private static String DEFAULT_KEYWORD = "CLOUDCASTING,クラウドキャスティング,お問い合わせ,メールでのお問い合わせ,モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会";

    @Autowired
    SendMailToAddress sendMailToAddress;

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    IpAddressService ipAddressService;
    private static Map<Long, String> SUBJECT_PREFIX = new HashMap<>();
    static {
        SUBJECT_PREFIX.put(1L, "[Talent | Model]");
        SUBJECT_PREFIX.put(2L, "[Influencer]");
        SUBJECT_PREFIX.put(3L, "[Lecture]");
        SUBJECT_PREFIX.put(4L, "[Service]");
        SUBJECT_PREFIX.put(5L, "[Alliance | Press]");
        SUBJECT_PREFIX.put(6L, "[Other]");
        SUBJECT_PREFIX.put(7L, "[Shooting]");
        SUBJECT_PREFIX.put(8L, "[Budget]");
        SUBJECT_PREFIX.put(9L, "[Offer]");
        SUBJECT_PREFIX.put(10L, "[System]");
    }

    private static Map<Long, String> CONTACT_TYPE_LABEL = new HashMap<>();
    static {
        CONTACT_TYPE_LABEL.put(1L, "タレントやモデルのキャスティングについて");
        CONTACT_TYPE_LABEL.put(2L, "インフルエンサーマーケティングに関するお問い合わせ");
        CONTACT_TYPE_LABEL.put(3L, "講演会講師のキャスティングに関するお問い合わせ");
        CONTACT_TYPE_LABEL.put(4L, "サービスの料金や使い方などのサポートに関するお問い合わせ");
        CONTACT_TYPE_LABEL.put(5L, "アライアンスや取材に関するお問い合わせ");
        CONTACT_TYPE_LABEL.put(6L, "その他 お問い合わせ");
        CONTACT_TYPE_LABEL.put(7L, "キャスティングと併せた撮影等について");
        CONTACT_TYPE_LABEL.put(8L, "キャスティングご予算の相談について");
        CONTACT_TYPE_LABEL.put(9L, "進行中のオファーについて");
        CONTACT_TYPE_LABEL.put(10L, "システム不具合に関するお問い合わせ");
    }

    private static Map<Long, String> ALLIANCE_CONTACT_TYPE_LABEL = new HashMap<>();
    static {
        ALLIANCE_CONTACT_TYPE_LABEL.put(1L, "その他 お問い合わせ");
        ALLIANCE_CONTACT_TYPE_LABEL.put(2L, "サービスの使い方");
        ALLIANCE_CONTACT_TYPE_LABEL.put(3L, "登録について");
    }

    private static final String HEADER =
            "---------------------------------------------------------------------\n"
                    + "本メールは問い合わせへの自動返信です。\n"
                    + "---------------------------------------------------------------------\n"
                    + "\n"
                    + "この度はお問い合せありがとうございました。\n"
                    + "１～２営業日以内でご連絡致しますので、暫くお待ち下さい。\n"
                    + "ご不明な点、送信内容に誤りなどございましたら、下記連絡先まで直接\n"
                    + "お問い合わせください。\n";

    private static final String FOOTER =
            "******************************************\n"
                    + "CLOUDCASTING事務局\n"
                    + "平日10：00～19：00（土日祝日休み）\n"
                    + "client-support@cloudcasting.jp\n"
                    + "\n"
                    + "BIJIN&Co.株式会社\n"
                    + Constants.CompanyDetail.ADDRESS
                    + "https://www.bijin-co.jp/\n"
                    + "******************************************";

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

    public BijinContactController() {
        super("contact");
    }

    /**
     * contactインデックス
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String top(Model model) {

        model.addAttribute("titleValue", DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
        model.addAttribute("Keyword", DEFAULT_KEYWORD);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", isLogin());

        return "contact/contact_top";
    }

    /**
     * contactインデックス (alliance)
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "/", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
    public String allianceTop(HttpServletRequest request, Model model) {

		String subdomain = request.getHeader("X-ALLIANCE");
		AllianceCustomDto allianceCustomDto = databaseService.getAllianceCustomDto(subdomain);

        model.addAttribute("titleValue", DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
        model.addAttribute("Keyword", DEFAULT_KEYWORD);
        model.addAttribute("isLogin", isAllianceLogin());
        model.addAttribute("subdomain", subdomain);
        if(allianceCustomDto != null){
            model.addAttribute("allianceCustom", jsonObjectHelper.generate(allianceCustomDto));
        } 

        return "contact/alliance/contact_top";
    }

    /**
     * メール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "sendMail", method = RequestMethod.POST)
    public String sendMail(@ModelAttribute("contactForm") ContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        String code = getCode((int) form.getContactType());

        return "redirect:thanks/" + code;
    }

    /**
     * メール送信(alliance)
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "sendMailForAlliance", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String sendMailForAlliance(@ModelAttribute("contactForm") ContactForm form, HttpServletRequest request) {

        String subdomain = form.getSubdomain();
        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendAllianceContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid );

        return "redirect:thanks/" + subdomain;

    }
    
    
    
    /**
     * メール送信 Type3
     * 問い合わせ、講演会講師のキャスティングについて
     * の内容が大きく既存と変わったのもあり新設
     * 本来はfactoryパターンを利用して実装をしたいが、期限・テスト期間を考慮しtype3のみ切り分けを行った
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "sendMailType3", method = RequestMethod.POST)
    public String sendMailType3(@ModelAttribute("contactType3Form") ContactType3Form form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);
        String code = getCode((int) form.getContactType());

        return "redirect:thanks/" + code;

    }

    /**
     *
     * メール送信(shooting)
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "sendMailShooting", method = RequestMethod.POST)
    public String sendMailShooting(@ModelAttribute("contactTypeForm") ContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);
        String code = getCode((int) form.getContactType());

        return "redirect:thanks/" + code;

    }

    /**
     * メール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "collaboration", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String post(@ModelAttribute("contactForm") CollaborationContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendCollaborationContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);
        String code = getCollaborationCode(form.getPrefix());

        return "redirect:/collaboration/thanks/" + code;
        // return "redirect:thanks";
    }

    /**
     * サンクスページ
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "thanks/{code}", method = RequestMethod.GET)
    public String thanks(Model model, HttpSession session) {

        model.addAttribute("titleValue", DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
        model.addAttribute("Keyword", DEFAULT_KEYWORD);
        model.addAttribute("isLogin", isLogin());
        model.addAttribute("uuid", session.getAttribute("uuid"));

        return "contact/contact_thanks";
    }

    /**
     * サンクスページ アライアンス
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "thanks/{code}", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
    public String allianceThanks(Model model, HttpSession session) {

        model.addAttribute("titleValue", DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", DEFAULT_DESCRIPTION);
        model.addAttribute("Keyword", DEFAULT_KEYWORD);
        model.addAttribute("isLogin", isAllianceLogin());
        model.addAttribute("uuid", session.getAttribute("uuid"));

        return "contact/alliance/contact_thanks";
    }

    /**
     * メール送信処理
     * @param form
     * @return
     */
    private String sendContactMailForCustomer(ContactFormBase form, String ipAddress, UUID uuid) {
        String subject = SUBJECT_PREFIX.get((long)form.getContactType()) + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();
        String body = makeMailBodyForCustomer(form, null, null);
        String bodyCustomer = makeMailBodyForCustomer(form, ipAddress, uuid);
        ContactForm contactForm = new ContactForm();
        if (form instanceof ContactForm) {
            contactForm = (ContactForm) form;
        }
        try {
            if (form.getContactType() == 10L && Objects.nonNull(contactForm.getImg())) {
                mailerService.sendEmailWithAttachment(email, subject, body, contactForm.getImg());
                mailerService.sendEmailWithAttachment(sendMailToAddress.getContact(), subject, bodyCustomer, contactForm.getImg());

            } else {
                mailerService.sendMail(email, subject, body);
                mailerService.sendMail(sendMailToAddress.getContact(), subject, bodyCustomer);
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }

    /**
     * メール送信処理(alliance)
     * @param form
     * @return
     */
    private String sendAllianceContactMailForCustomer(ContactFormBase form, String ipAddress, UUID uuid) {
        String subject = "[" + form.getSubdomain() + "]【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();
        String body = makeAllianceMailBodyForCustomer(form, null, null);
        List<String> SendList;
        if (!sendMailToAddress.getContact().equals(form.getContactDestinationEmail())){
            SendList= Arrays.asList(sendMailToAddress.getContact(), form.getContactDestinationEmail());
        }else {
            SendList= Arrays.asList(form.getContactDestinationEmail());
        }

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            for(String address : SendList){
                if(sendMailToAddress.getContact().equals(address)){
                    mailerService.sendMail(address, subject,  makeAllianceMailBodyForCustomer(form, ipAddress, uuid));
                }else{
                    mailerService.sendMail(address, subject, body);
                }

            }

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
    private String makeMailBodyForCustomer(ContactFormBase form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        String commonData = makeInputCommonData(form);
        if (form.getContactType() == 3) {
        	body += makeInputDataType3(commonData, (ContactType3Form) form);
        } else {
        	body += makeInputData(commonData, (ContactForm) form);
        }

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }
        /* 時刻 */
        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * メール本文作成(alliance)
     * @param form
     * @return
     */
    private String makeAllianceMailBodyForCustomer(ContactFormBase form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeAllianceInputCommonData((ContactForm) form);
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */
        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }


        body += "\n";
        body += makeAllianceClientMailFooterForCustomer(form);

        return body;
    }


    private String makeAllianceClientMailFooterForCustomer(ContactFormBase form){

        String footer = "******************************************\n"
        + form.getContactDestinationName() + "\n"
        + form.getContactDestinationEmail() + "\n"
        + "\n"
        + "平日10：00～19：00（土日祝日休み）\n"
        + "https://" + form.getSubdomain() + ".cloudcasting.jp\n"
        + "******************************************";

        return footer;
        
    }
    
    /**
     * 入力データを文字列にする
     * @param form
     * @return
     */
    private String makeInputCommonData(ContactFormBase form) {
        String data = "【 お名前 】 " + form.getName() + "\n"
                + "【 お名前（ふりがな） 】 " + form.getKana() + "\n"
                + "【 メールアドレス 】 " + form.getEmail() + "\n"
                + "【 電話番号 】 " + form.getTel() + "\n"
                + "【 会社名・屋号名 】 " + form.getBusinessName() + "\n"
                + "【 お問い合わせ種別 】 " + CONTACT_TYPE_LABEL.get((long)form.getContactType()) + "\n";
        return data;
    }

    /**
     * 入力データを文字列にする(alliance)
     * @param form
     * @return
     */
    private String makeAllianceInputCommonData(ContactForm form) {
        String data = "【 お名前 】 " + form.getName() + "\n"
                + "【 お名前（ふりがな） 】 " + form.getKana() + "\n"
                + "【 メールアドレス 】 " + form.getEmail() + "\n"
                + "【 電話番号 】 " + form.getTel() + "\n"
                + "【 会社名・屋号名 】 " + form.getBusinessName() + "\n"
                + "【 お問い合わせ種別 】 " + ALLIANCE_CONTACT_TYPE_LABEL.get((long)form.getContactType()) + "\n"
                + "【 内容詳細 】 " + form.getDetail() + "\n";
        return data;
    }
    
    /**
     * 入力データを文字列にする
     * @param data 入力情報 (NotNull)
     * @param form ContactForm (NotNull)
     * @return makeInputData (NotNull)
     */
    private String makeInputData(String data, ContactForm form) {
        if (form.getContactType() == 1 || form.getContactType() == 2 || form.getContactType() == 7) {
            data += "【 対象サービス・商品・番組 】 " + form.getServiceName() + "\n";
            data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
            data += "【 顧客ターゲット 】 " + form.getTarget() + "\n";
        }
        if (form.getContactType() != 7 &&
                form.getContactType() != 8 &&
                form.getContactType() != 4 &&
                form.getContactType() != 9 &&
                form.getContactType() != 10) {
            data += "【 内容詳細 】 " + form.getDetail() + "\n";
        }
        if (form.getContactType() == 1 || form.getContactType() == 2 || form.getContactType() == 7) {
            data += "【 起用予定キャスト 】 " + form.getCast() + "\n";
            data += "【 起用予定人数 】 " + form.getCastCount() + "\n";
            data += "【 起用予定日 】 " + form.getCastDate() + "\n";
            data += "【 場所 】 " + form.getPlace() + "\n";
        }
        if (form.getContactType() == 1 || form.getContactType() == 7) {
            data += "【 肖像利用期間 】 " + form.getPortraitDate() + "\n";
            data += "【 競合排他の有無 】 " + form.getRivalryExclusion() + "\n";
        }
        if (form.getContactType() == 1 || form.getContactType() == 2) {
            data += "【 ご予算（消費税・交通費除く） 】 " + form.getBudget() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";
        }
        if (form.getContactType() == 7) {
            data += "【 キャスティングのご予算 （消費税・交通費除く）】 " + form.getCastBudget() + "\n";
            data += "【 撮影・映像編集など 関連業務の依頼 】 " + form.getShootingAndRelatedOption() + "\n";
            data += "【 依頼したい関連業務ジャンル 】 " + form.getRelatedBusinessQuestion() + "\n";
            data += "【 依頼したいスタッフジャンル 】 " + form.getStaffQuestion() + "\n";
            data += "【 撮影物の利用用途 】 " + form.getUsageOfObject() + "\n";
            data += "【 制作のご予算 】 " + form.getProductionBudget() + "\n";
            data += "【 その他 】 " + form.getShootingRelatedEtc() + "\n";
        }

        if (form.getContactType() == 4) {
            data += "【 お問い合わせ種別の詳細 】 " + form.getContactTypeDetail() + "\n";
            if (form.getContactTypeDetailOption() == 1) {
                data += "【 その他 】 " + form.getEtc() + "\n";
            } else if (form.getContactTypeDetailOption() == 2) {
                data += "【 内容詳細 】 " + form.getDetail() + "\n";
                data += "【 説明方法 】 " + form.getExplain() + "\n";
                data += "【 希望日程 】 " + form.getDesiredDate() + "\n";
            } else if (form.getContactTypeDetailOption() == 3) {
                data += "【 内容詳細 】 " + form.getDetail() + "\n";
            }
        }

        if (form.getContactType() == 8) {
            if (!StringUtils.isBlank(form.getServiceName())) {
                data += "【 対象サービス・商品・番組 】 " + form.getServiceName() + "\n";
            }
            data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
            data += "【 起用予定キャストのジャンル 】 " + form.getCastType() + "\n";
            if (!StringUtils.isBlank(form.getCast())) {
                data += "【 起用予定キャスト 】 " + form.getCast() + "\n";
            }
            data += "【 起用予定人数 】 " + form.getCastCount() + "\n";
            if (!StringUtils.isBlank(form.getCastDate())) {
                data += "【 起用予定日 】 " + form.getCastDate() + "\n";
            }
            if (!StringUtils.isBlank(form.getSns())) {
                data += "【 投稿メディア 】 " + form.getSns() + "\n";
            }
            if (Objects.nonNull(form.getNumberOfPosts())) {
                data += "【 投稿回数 】 " + form.getNumberOfPosts() + "\n";
            }
            if (!StringUtils.isBlank(form.getPlace())) {
                data += "【 場所 】 " + form.getPlace() + "\n";
            }
            if (!StringUtils.isBlank(form.getPortraitDate())) {
                data += "【 肖像利用期間 】 " + form.getPortraitDate() + "\n";
            }
            if (!StringUtils.isBlank(form.getRivalryExclusion())) {
                data += "【 競合排他の有無 】 " + form.getRivalryExclusion() + "\n";
            }
            data += "【 ご予算（消費税・交通費除く） 】 " + form.getBudget() + "\n";
        }

        if (form.getContactType() == 9) {
            data += "【 お問い合わせ種別の詳細 】 " + form.getContactTypeDetail() + "\n";
            if (form.getContactTypeDetailOption() == 4) {
                data += "【 オファーの状態 】 " + form.getOfferStatus() + "\n";
                data += "【 オファーID 】 " + form.getOfferId() + "\n";
                data += "【 お問い合わせ内容 】 " + form.getContentOfInquiry() + "\n";
            } else if (form.getContactTypeDetailOption() == 5) {
                data += "【 決済状況 】 " + form.getPaymentStatus() + "\n";
                data += "【 オファーID 】 " + form.getOfferId() + "\n";
                data += "【 対象キャスト名 】 " + form.getTargetCastName() + "\n";
                data += "【 プロフィールコード 】 " + form.getProfileCode() + "\n";
                data += "【 キャンセル理由 】 " + form.getCancellationReason() + "\n";
            }
        }

        if (form.getContactType() == 10) {
            data += "【 会員種別 】 " + form.getMembershipType() + "\n";
            data += "【 アカウント登録しているメールアドレス 】 " + form.getEmailAddress() + "\n";
            data += "【 不具合発生日時 】 " + form.getTimeOfBugOccurrence() + "\n";
            data += "【 ご利用端末 】 " + form.getDevicedUsed() + "\n";
            data += "【 ご利用OS 】 " + form.getOperatingSystem() + "\n";
            data += "【 ご利用ブラウザ 】 " + form.getBrowser() + "\n";
            data += "【 URL 】 " + form.getUrl() + "\n";
            data += "【 再現手順 】 " + form.getSteps() + "\n";
            data += "【 画像ファイル添付 】 " + (Objects.isNull(form.getImg()) ? null : form.getImg().getOriginalFilename()) + "\n";
            data += "【 お問い合わせ内容 】 " + form.getContentOfInquiry() + "\n";
        }

        return data;
    }

    /**
     * コラボレーション用
     *
     * @param form
     * @return
     */
    private String sendCollaborationContactMailForCustomer(CollaborationContactForm form, String ipAddress, UUID uuid) {
        String subject = "[" + form.getPrefix() + "]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makeCollaborationMailBodyForCustomer(form, null, null);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            String sendTo = getAddressCollaboration(form.getPrefix());
            body = makeCollaborationMailBodyForCustomer(form, ipAddress, uuid);
            mailerService.sendMail(sendTo, subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }

    private String getAddressCollaboration(String prefix) {
        String address = sendMailToAddress.getContact();

        switch (prefix) {
            case "saraba":
                address = "saraba-youtube@cloudcasting.jp";
                break;
            case "cocreco":
                address = "cocreco@cloudcasting.jp";
                break;
            case "hyourox":
                address = "hyourox@cloudcasting.jp";
                break;
            case "unicode":
                address = "unicode@cloudcasting.jp";
                break;
        }

        return address;

    }

    /**
     *
     *
     * @param form
     * @return
     */
    private String makeCollaborationMailBodyForCustomer(CollaborationContactForm form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeCollaborationInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */
        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }


        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * 入力データを文字列にする
     *
     * @param form
     * @return
     */
    private String makeCollaborationInputData(CollaborationContactForm form) {

        String data = "【 お名前 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";

        data += "【 お名前（ふりがな） * 】 " + (Objects.nonNull(form.getKana()) ? form.getKana() : "") + "\n";
        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 * 】 " + (Objects.nonNull(form.getBusinessName()) ? form.getBusinessName() : "") + "\n";
        data += "【 対象サービス・商品・番組 】 " + (Objects.nonNull(form.getServiceName()) ? form.getServiceName() : "") + "\n";
        data += "【 内容詳細 】 " + (Objects.nonNull(form.getDetail()) ? "\n" + form.getDetail() : "") + "\n";
        data += "【 ご予算（消費税・交通費除く） * 】 " + (Objects.nonNull(form.getBudget()) ? form.getBudget() : "") + "\n";
        data += "【 その他 】 " + (Objects.nonNull(form.getEtc()) ? "\n" + form.getEtc() : "") + "\n";

        return data;
    }

    /**
     * 入力データを文字列にする(Type3)
     * 講演会講師のキャスティングについて
     * @param data 入力情報 (NotNull)
     * @param form ContactType3Form (NotNull)
     * @return makeInputDataType3 (NotNull)
     */
    private String makeInputDataType3(String data, ContactType3Form form) {
        data += "【 主催者名 】 " + form.getOrganizerName() +"\n";;
        data += "【 実施日時（年/月/日） 】 " + form.getImplementation() + "\n";;
        data += "【 イベント名 】 " + form.getEventName() + "\n";;
        data += "【 講演（出演）時間 】 " + form.getTalkTime() + "\n";;
        data += "【 会場名 】 " + form.getFacilitie() + "\n"
                              + Optional.ofNullable(form.getAddress()).orElse("") + "\n"
                              + Optional.ofNullable(form.getAccess()).orElse("") + "\n";
        data += "【 聴講対象者 】 " + form.getTargetAudience() + "\n";
        data += "【 来場予定人数 】 " + form.getCustomerCount() + "\n";
        data += "【 年齢層/男女比（構成比） 】 " + form.getAgeGroupAndGenderRatio() + "\n";
        data += "【 希望講師 or 出演者 】 " + form.getPerformer() + "\n";
        data += "【 ご予算（消費税・交通費除く） 】 " + form.getBudget() + "\n";
        data += "【 その他 】 " + form.getEtc() + "\n";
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

    private String getCode(int contactType) {
		String code = null;
		if (contactType == 1) {
			code = "talent-model";
		} else if (contactType == 2) {
			code = "influencer";
		} else if (contactType == 3) {
			code = "lecture";
		} else if (contactType == 4) {
			code = "service";
		} else if (contactType == 5) {
			code = "alliance-press";
		} else if (contactType == 6) {
			code = "other";
		}
		return code;
    }
 
    private String getCollaborationCode(String prefix) {
        String code = null;
        switch (prefix) {
            case "album":
                code = "album";
                break;
            case "39benesse":
                code = "benesse";
                break;
            case "with":
                code = "with";
                break;
            case "voce":
                code = "voce";
                break;
            case "vivi":
                code = "vivigirl";
                break;
            case "elle":
                code = "elle";
                break;
            case "saraba":
                code = "sarabaseisyunnohikari";
                break;
            case "hyourox":
                code = "hyourox";
                break;
            case "unicode":
                code = "unicode";
                break;
        }
        return code;
    }

    /**
     * プロモーション用メール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "promotion", method = RequestMethod.POST)
    public String sendPromotionContactMail(@ModelAttribute("contactForm") PromotionContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendPromotionContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        return "redirect:/promotion/thanks/" + form.getCode();
    }

    /**
     * プロモーション用メールカスタム
     *
     * @param form
     * @return
     */
    private String sendPromotionContactMailForCustomer(PromotionContactForm form, String ipAddress, UUID uuid) {
        String subject = "[" + form.getPrefix() + "]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makePromotionMailBodyForCustomer(form, null, null);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            body = makePromotionMailBodyForCustomer(form, ipAddress, uuid);
            mailerService.sendMail(sendMailToAddress.getContact(), subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }
    
    /**
     * プロモーション用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makePromotionMailBodyForCustomer(PromotionContactForm form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makePromotionInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */
        if (Objects.nonNull(ipAddress)) {
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }

        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * プロモーション用入力データ作成
     *
     * @param form
     * @return
     */
    private String makePromotionInputData(PromotionContactForm form) {
        String data = "【 お名前 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";

        data += "【 お名前（ふりがな） * 】 " + (Objects.nonNull(form.getKana()) ? form.getKana() : "") + "\n";
        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 * 】 " + (Objects.nonNull(form.getBusinessName()) ? form.getBusinessName() : "") + "\n";
        data += "【 主催者名 】 " + form.getOrganizerName() + "\n";
        data += "【 実施日時（年/月/日） 】 " + form.getImplementation() + "\n";
        data += "【 イベント名 】 " + form.getEventName() + "\n";
        data += "【 講演（出演）時間 】 " + form.getTalkTime() + "\n";
        data += "【 会場名 】 " + form.getFacilitie() + "\n" + Optional.ofNullable(form.getAddress()).orElse("") + "\n"
                + Optional.ofNullable(form.getAccess()).orElse("") + "\n";
        data += "【 聴講対象者 】 " + form.getTargetAudience() + "\n";
        data += "【 来場予定人数 】 " + form.getCustomerCount() + "\n";
        data += "【 年齢層/男女比（構成比） 】 " + form.getAgeGroupAndGenderRatio() + "\n";
        data += "【 希望講師 or 出演者 】 " + form.getPerformer() + "\n";
        data += "【 ご予算（消費税・交通費除く） 】 " + form.getBudget() + "\n";
        data += "【 その他 】 " + form.getEtc() + "\n";

        return data;
    }

    /**
     * プロモーション用メール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "promotion/lecture", method = RequestMethod.POST)
    public String sendPromotionLectureContactMail(@ModelAttribute("contactForm") PromotionContactForm form, HttpServletRequest request) {


        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendPromotionLectureContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        return "redirect:/promotion/thanks/" + form.getCode();
    }

    /**
     * プロモーション用メールカスタム
     *
     * @param form
     * @return
     */
    private void sendPromotionLectureContactMailForCustomer(PromotionContactForm form, String ipAddress, UUID uuid) {
        String subject = "[" + form.getPrefix() + "]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makePromotionLectureMailBodyForCustomer(form, null, null);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            body = makePromotionLectureMailBodyForCustomer(form, ipAddress, uuid);
            mailerService.sendMail(sendMailToAddress.getContact(), subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

    }

    /**
     * プロモーション用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makePromotionLectureMailBodyForCustomer(PromotionContactForm form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makePromotionLectureInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */

        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }

        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * プロモーション用入力データ作成
     *
     * @param form
     * @return
     */
    private String makePromotionLectureInputData(PromotionContactForm form) {
        String data = "【 お名前 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";

        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 * 】 " + (Objects.nonNull(form.getBusinessName()) ? form.getBusinessName() : "") + "\n";
        data += "【 主催者名 】 " + form.getOrganizerName() + "\n";
        data += "【 実施日時 希望 】 " + form.getImplementation() + "\n";
        data += "【 イベント名 】 " + form.getEventName() + "\n";
        data += "【 講演予定出演時間 】 " + form.getTalkTime() + "\n";
        data += "【 会場名 】 " + form.getFacilitie() + "\n" + Optional.ofNullable(form.getAddress()).orElse("") + "\n"
                + Optional.ofNullable(form.getAccess()).orElse("") + "\n";
        data += "【 聴講対象者 】 " + form.getTargetAudience() + "\n";
        data += "【 来場予定人数 】 " + form.getCustomerCount() + "\n";
        data += "【 年齢層 】 " + form.getAgeGroupAndGenderRatio() + "\n";
        data += "【 希望講師 or 出演者 】 " + form.getPerformer() + "\n";
        data += "【 ご予算 】 " + form.getBudget() + "\n";
        data += "【 その他 】 " + form.getEtc() + "\n";

        return data;
    }


    /**
     * Tiktok用メール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "promotion/tiktokcreator", method = RequestMethod.POST)
    public String sendTiktokContactMail(@ModelAttribute("contactForm") TiktokContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendTiktokContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        return "redirect:/promotion/thanks/tiktokcreator";
    }

    /**
     * Tiktok用メールカスタム
     *
     * @param form
     * @return
     */
    private void sendTiktokContactMailForCustomer(TiktokContactForm form, String ipAddress, UUID uuid) {
        String subject = "[tiktokcreator]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makeTiktokMailBodyForCustomer(form, null, null);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            body = makeTiktokMailBodyForCustomer(form, ipAddress, uuid);
            mailerService.sendMail(sendMailToAddress.getContact(), subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

    }

    /**
     * Tiktok用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makeTiktokMailBodyForCustomer(TiktokContactForm form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeTiktokInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */

        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }

        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * Tiktok用入力データ作成
     *
     * @param form
     * @return
     */
    private String makeTiktokInputData(TiktokContactForm form) {
        String data = "【 お名前 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";
        data += "【 お名前（ふりがな） 】 " + form.getKana() + "\n";
        data += "【 メールアドレス 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 】 " + form.getBusinessName() + "\n";
        data += "【 お問い合わせ種別 】 " + "TikTokクリエイターマーケティングについて" + "\n";
        data += "【 対象サービス・商品・番組 】 " + (Objects.nonNull(form.getServiceName()) ? form.getServiceName() : "")  + "\n";
        data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
        data += "【 顧客ターゲット 】 " + (Objects.nonNull(form.getTarget()) ? form.getTarget() : "") + "\n";
        data += "【 内容詳細 】 " + (Objects.nonNull(form.getDetail()) ? form.getDetail() : "") + "\n";
        data += "【 起用予定キャスト 】 " + (Objects.nonNull(form.getCast()) ? form.getCast() : "") + "\n";
        data += "【 起用予定人数 】 " + form.getCastCount() + "\n";
        data += "【 起用予定日 】 " + (Objects.nonNull(form.getCastDate()) ? form.getCastDate() : "") + "\n";
        data += "【 場所 】 " + (Objects.nonNull(form.getPlace()) ? form.getPlace() : "") + "\n";
        data += "【 ご予算 】 " + form.getBudget() + "\n";
        data += "【 その他 】 " + (Objects.nonNull(form.getEtc()) ? form.getEtc() : "") + "\n";

        return data;
    }



    /**
     * ログイン前クライアントLPメール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "pre-login/client/lp", method = RequestMethod.POST)
    public String sendPreLoginClientLpContactMail(@ModelAttribute("from") PreLoginClientLpContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendPreLoginClientLpContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        return "redirect:/contact/thanks/" + form.getPrefix();
    }

    /**
     * ログイン前クライアントLP用メールカスタム
     *
     * @param form
     * @return
     */
    private String sendPreLoginClientLpContactMailForCustomer(PreLoginClientLpContactForm form, String ipAddress, UUID uuid) {
        String subject = "[" + form.getPrefix() + "]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makePreLoginClientLpMailBodyForCustomer(form, null, null);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            body = makePreLoginClientLpMailBodyForCustomer(form, ipAddress, uuid);
            mailerService.sendMail(sendMailToAddress.getContact(), subject, body);

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }

    /**
     * ログイン前クライアントLP用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makePreLoginClientLpMailBodyForCustomer(PreLoginClientLpContactForm form, String ipAddress, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makePreLoginClientLpInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */
        if(Objects.nonNull(ipAddress)){
            body += "\n";
            body += "お問い合わせ番号:" + uuid + "\n";
            body += "送信元IP:" + ipAddress;
            body += "\n";
        }

        body += "\n";
        body += CLIENT_CONTACT_FOOTER;

        return body;
    }

    /**
     * ログイン前クライアントLP用入力データ作成
     *
     * @param form
     * @return
     */
    private String makePreLoginClientLpInputData(PreLoginClientLpContactForm form) {
        /** 共通 START*/
        String data = "【 お名前 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";

        data += "【 ふりがな * 】 " + (Objects.nonNull(form.getKana()) ? form.getKana() : "") + "\n";
        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 * 】 " + (Objects.nonNull(form.getBusinessName()) ? form.getBusinessName() : "") + "\n";
        /** 共通 END */

        data += getPreLoginClientLpInputData(form);

        return data;
    }

    private String getPreLoginClientLpInputData(PreLoginClientLpContactForm form) {
        String data = "";
        if(form.getPrefix().equals("advertisement")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 ご予算（消費税・交通費除く） * 】 " + form.getBudget() + "\n";
            data += "【 希望出演者 】 " + form.getDesiredPerformer() + "\n";
            data += "【 対象サービス・商品 】 " + form.getService() + "\n";
            data += "【 対象のURL 】 " + form.getUrl() + "\n";
            data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
            data += "【 顧客ターゲット 】 " + form.getTarget() + "\n";
            data += "【 起用予定人数 】 " + form.getCustomerCount() + "\n";
            data += "【 肖像利用期間 】 " + form.getUsagePeriod() + "\n";
            data += "【 競合排他の有無 】 " + form.getCompetitiveExclusion() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";
        } else if(form.getPrefix().equals("media") || form.getPrefix().equals("sns-marketing") || form.getPrefix().equals("youtuber")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 ご予算（消費税・交通費除く） * 】 " + form.getBudget() + "\n";
            data += "【 希望出演者 】 " + form.getDesiredPerformer() + "\n";
            data += "【 対象サービス・商品 】 " + form.getService() + "\n";
            data += "【 参考URL 】 " + form.getUrl() + "\n";
            data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
            data += "【 顧客ターゲット 】 " + form.getTarget() + "\n";
            data += "【 起用予定人数 】 " + form.getCustomerCount() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";
        } else if(form.getPrefix().equals("lecture")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 ご予算（消費税・交通費除く） * 】 " + form.getBudget() + "\n";
            data += "【 主催者名 】 " + form.getOrganizerName() + "\n";
            data += "【 イベント名 】 " + form.getEventName() + "\n";
            data += "【 講演予定出演時間 】 " + form.getTalkTime() + "\n";
            data += "【 会場名 】 " + form.getAddress1() + "\n" + Optional.ofNullable(form.getAddress2()).orElse("") + "\n";
            data += "【 来場予定人数 】 " + form.getCustomerCount() + "\n";
            data += "【 聴講対象者 】 " + form.getTargetAudience() + "\n";
            data += "【 年齢層 】 " + form.getAgeGroupAndGenderRatio() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";    
        } else if(form.getPrefix().equals("event")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 ご予算（消費税・交通費除く） * 】 " + form.getBudget() + "\n";
            data += "【 希望出演者 】 " + form.getDesiredPerformer() + "\n";
            data += "【 主催者名 】 " + form.getOrganizerName() + "\n";
            data += "【 イベント名 】 " + form.getEventName() + "\n";
            data += "【 予定出演時間 】 " + form.getTalkTime() + "\n";
            data += "【 会場名 】 " + form.getAddress1() + "\n" + Optional.ofNullable(form.getAddress2()).orElse("") + "\n" + Optional.ofNullable(form.getAddress3()).orElse("") + "\n";
            data += "【 来場予定人数 】 " + form.getCustomerCount() + "\n";
            data += "【 聴講対象者 】 " + form.getTargetAudience() + "\n";
            data += "【 年齢層/男女比（構成） 】 " + form.getAgeGroupAndGenderRatio() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";    
        } else if(form.getPrefix().equals("audition")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 対象サービス・商品 】 " + form.getService() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";    
        } else if(form.getPrefix().equals("gather-people")) {
            data += "【 実施日時 希望 * 】 " + form.getImplementation() + "\n";
            data += "【 対象サービス・商品 】 " + form.getService() + "\n";
            data += "【 参考URL 】 " + form.getUrl() + "\n";
            data += "【 キャスティングの目的 】 " + form.getPurpose() + "\n";
            data += "【 顧客ターゲット 】 " + form.getTarget() + "\n";
            data += "【 起用予定人数 】 " + form.getCustomerCount() + "\n";
            data += "【 その他 】 " + form.getEtc() + "\n";
        }
        return data;
    }

    /**
     * プロダクションメール送信
     *
     * @param form
     * @param request
     * @return
     */
    @RequestMapping(value = "production", method = RequestMethod.POST)
    public String sendProductionContactMail(@ModelAttribute("from") ProductionContactForm form, HttpServletRequest request) {

        UUID uuid = UUIDGenerator.generate();
        request.getSession().setAttribute("uuid", uuid);
        sendProductionContactMailForCustomer(form, ipAddressService.getIpAddress(request), uuid);

        return "redirect:/contact/thanks/production";
    }

    /**
     * プロダクション用メールカスタム
     *
     * @param form
     * @return
     */
    private String sendProductionContactMailForCustomer(ProductionContactForm form, String ip, UUID uuid) {
        List<String> addressList = sendMailToAddress.getAddressList();
        String subject = "[" + form.getPrefix() + "]" + "【CLOUDCASTING】お問い合わせの確認";
        String email = form.getEmail();

        String body = makeProductionMailBodyForCustomer(form);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            for(String address : addressList){
                body = makeProductionMailBodyAddIPForCustomer(form, ip, uuid);
                mailerService.sendMail(address, subject, body);
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }

    /**
     * プロダクション用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makeProductionMailBodyForCustomer(ProductionContactForm form) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeProductionInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */

        body += "\n";
        body += FOOTER;

        return body;
    }

    /**
     * プロダクション用メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makeProductionMailBodyAddIPForCustomer(ProductionContactForm form, String ip, UUID uuid) {

        String body = form.getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeProductionInputData(form);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";
        /* 時刻 */

        body += "お問い合わせ番号:" + uuid + "\n";
        body += "送信元IP:" + ip;

        body += "\n";
        body += FOOTER;

        return body;
    }

    /**
     * プロダクション用入力データ作成
     *
     * @param form
     * @return
     */
    private String makeProductionInputData(ProductionContactForm form) {
        String data = "【 お名前 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";

        data += "【 ふりがな * 】 " + (Objects.nonNull(form.getKana()) ? form.getKana() : "") + "\n";
        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 会社名・屋号名 * 】 " + (Objects.nonNull(form.getBusinessName()) ? form.getBusinessName() : "") + "\n";
        data += "【 ホームページ 】 " + form.getHomePage() + "\n";
        data += "【 所属タレント例 】 " + form.getTalentExample() + "\n";
        data += "【 内容詳細 * 】 " + form.getDetail() + "\n";

        return data;
    }

    //Allianceログイン判定
    private boolean isAllianceLogin() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
			return true;
		}else{
			return false;
		}
	}

}
