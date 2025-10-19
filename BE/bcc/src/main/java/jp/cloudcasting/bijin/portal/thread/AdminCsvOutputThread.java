package jp.cloudcasting.bijin.portal.thread;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.csv.CastCsvDto;
import jp.cloudcasting.bijin.portal.dto.csv.ClientCsvDto;
import jp.cloudcasting.bijin.portal.dto.csv.OfferCsvDto;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.CsvBuilder;
import jp.cloudcasting.bijin.portal.util.ZipIO;
import org.springframework.web.multipart.MultipartFile;

import java.net.FileNameMap;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import javax.mail.MessagingException;


public class AdminCsvOutputThread extends Thread {

    private static final String DELIMITER = ",";
    private static final String NEW_LINE = "\n";
    private String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/csv/";

    private static final String CHAR_SET = "MS932";

    private static final String MAIL_MESSAGE_SUCCESS = "CSVの作成が完了しました。";
    private static final String MAIL_MESSAGE_FAILED = "CSVの作成に失敗しました。";
    private static final String MAIL_MESSAGE_SUCCESS_SUBJECT = "CSV作成完了のお知らせ";
    private static final String MAIL_MESSAGE_FAILED_SUBJECT = "CSV作成依頼 出力失敗";

    private static final String MAIL_BODY_CONTENTS = "管理ツール >「Csv結果」からファイルをダウンロードしてください。" + "\n"
                                    + "ファイル作成後、一定期間経過した場合には削除されますのでご注意ください。" + "\n\n"
                                    + "受付ファイル：";


    private String resourceName;
    private String servicename;
    private DatabaseService databaseService;
    private MailerService mailerService;
    private String mailAddress;
    private FileService fileService;
    private String bucketName;


    public AdminCsvOutputThread(
            String resourceName, String servicename, DatabaseService databaseService, MailerService mailerService, String mailAddress, FileService fileService, String bucketName) {
        this.resourceName = resourceName;
        this.servicename = servicename;
        this.databaseService = databaseService;
        this.mailerService = mailerService;
        this.mailAddress = mailAddress;
        this.fileService = fileService;
        this.bucketName = bucketName;
    }

    public void run() {

        boolean result = false;
        Path path = null;
        File zipFile = null;

        try {
            String filename = resourceName + "_LIST_" + new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
            CsvBuilder cb = new CsvBuilder();

            Path dir = Paths.get(BASE_PATH + resourceName + "/");
            if (Files.notExists(dir)) Files.createDirectories(dir);

            // 出力ファイル
            path = Paths.get(BASE_PATH + resourceName + "/" + filename + ".csv");
            Files.deleteIfExists(path);
            Files.createFile(path);
            PrintWriter pw = new PrintWriter(new BufferedWriter
                    (new OutputStreamWriter(new FileOutputStream(path.toFile()), Charset.forName(CHAR_SET))));

            // 処理詳細
            switch (resourceName) {
                case "cast":
                    pw = processingCast(pw);
                    break;
                case "client":
                    pw = processingClient(pw);
                    break;
                case "offer":
                    pw = processingOffer(pw);
                    break;
                case "dp_cast":
                    pw = processingDpCast(pw);
                    break;
                default:
                    break;
            }

            pw.close();

            if (Files.exists(path)) {
                //zipファイル作成
                zipFile = new File(BASE_PATH + resourceName + "/", filename + ".zip");
                result = ZipIO.createZip(zipFile, zipFile.getParentFile(), new File[]{path.toFile()});

                if (result) {
                    fileService.uploadFileFormatFileToS3(bucketName, zipFile, "csv/" + resourceName + "/" + filename + ".zip");
                    String mailBody = servicename + MAIL_MESSAGE_SUCCESS + "\n"
                            + MAIL_BODY_CONTENTS
                            + filename;
                    mailerService.sendMail(mailAddress, servicename + MAIL_MESSAGE_SUCCESS_SUBJECT, mailBody);
                }
            }
        } catch (MessagingException me) {
            me.printStackTrace();
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
        finally {
            if (!result) {
                try {
                    mailerService.sendMail(mailAddress, servicename + MAIL_MESSAGE_FAILED_SUBJECT, servicename + MAIL_MESSAGE_FAILED);
                } catch (MessagingException me) {
                    me.printStackTrace();
                }
                System.out.println(resourceName + "_CSV出力Thread終了：失敗");
            }else{
                // 元のcsvファイルを削除する
                path.toFile().delete();
                zipFile.delete();
            }
            System.out.println(resourceName + "_CSV出力Thread終了");
        }
    }

    private PrintWriter processingCast (PrintWriter pw) {
        CsvBuilder cb = new CsvBuilder();
        //タイトルカラム
        cb.append("プロフィールコード");
        cb.append("所属エージェントコード");
        cb.append("プロフィールURL");
        cb.append("ニックネーム");
        cb.append("メールアドレス");
        cb.append("姓");
        cb.append("名");
        cb.append("セイ");
        cb.append("メイ");
        cb.append("生年月日");
        cb.append("性別");
        cb.append("郵便番号");
        cb.append("都道府県");
        cb.append("住所1");
        cb.append("住所2");
        cb.append("出身都道府県");
        cb.append("電話番号");
        cb.append("職業");
        cb.append("職業詳細");
        cb.append("未婚/既婚");
        cb.append("子ども");
        cb.append("身長");
        cb.append("体重");
        cb.append("スリーサイズ");
        cb.append("靴のサイズ");
        cb.append("出演実績");
        cb.append("出演経験");
        cb.append("プロダクション所属");
        cb.append("出演動画URL");
        cb.append("X設定");
        cb.append("XURL");
        cb.append("Xフォロワー");
        cb.append("instagram設定");
        cb.append("instagramURL");
        cb.append("Instagramフォロワー");
        cb.append("YouTubeURL");
        cb.append("YouTube登録数");
        cb.append("TikTokURL");
        cb.append("TikTokフォロワー");
        cb.append("ブログURL");
        cb.append("追加ウェブサイト名（１）");
        cb.append("追加ウェブサイトURL（１）");
        cb.append("追加ウェブサイトフォロワー数（１）");
        cb.append("追加ウェブサイト名（2）");
        cb.append("追加ウェブサイトURL（2）");
        cb.append("追加ウェブサイトフォロワー数（2）");
        cb.append("追加ウェブサイト名（3）");
        cb.append("追加ウェブサイトURL（3）");
        cb.append("追加ウェブサイトフォロワー数（3）");
        cb.append("追加ウェブサイト名（4）");
        cb.append("追加ウェブサイトURL（4）");
        cb.append("追加ウェブサイトフォロワー数（4）");
        cb.append("追加ウェブサイト名（5）");
        cb.append("追加ウェブサイトURL（5）");
        cb.append("追加ウェブサイトフォロワー数（5）");
        cb.append("LINE設定");
        cb.append("評価");
        cb.append("キャッチコピー");
        cb.append("自己PR");
        cb.append("返信時間");
        cb.append("公開設定");
        cb.append("登録日");
        cb.append("最終ログイン");
        cb.append("オファー成立数（指名）");
        cb.append("指名回数");
        cb.append("オファー成立数（募集）");
        cb.append("応募回数");
        cb.append("表示優先度");
        cb.append("adminメモ");
        cb.append("メルマガ配信");
        pw.println(cb.build());

        //Body
        Byte prefectureId;
        Byte currentPrefectureId;
        String regex = ",";
        Pattern p = Pattern.compile(regex);
        String experience;

        List<ModelCsv> list = databaseService.getActiveCastCsvList();
         for (ModelCsv model : list) {
            final CastCsvDto castCsvDto = new CastCsvDto(model);
            currentPrefectureId = castCsvDto.getCurrentPrefecturesId();
            prefectureId = castCsvDto.getPrefectureId();
            if(castCsvDto.getExperience() != null){
                Matcher m = p.matcher(castCsvDto.getExperience());
                experience = m.replaceAll("　");
            }else {
                experience = null;
            }
            if(currentPrefectureId == null)currentPrefectureId = 0;
            if(prefectureId == null)prefectureId = 0;

            cb = new CsvBuilder();
            cb.append(castCsvDto.getProfileCode());
            cb.append(castCsvDto.getAgencyCode());
            cb.append("https://cloudcasting.jp/profile/" + castCsvDto.getProfileCode());
            cb.append(castCsvDto.getName());
            cb.append(castCsvDto.getEmail());
            cb.append(castCsvDto.getLastName());
            cb.append(castCsvDto.getFirstName());
            cb.append(castCsvDto.getLastNameKana());
            cb.append(castCsvDto.getFirstNameKana());
            cb.append(ConvertDateFormatUtil.toDateFormat(castCsvDto.getBirthdate()));
            cb.append(castCsvDto.getGender());
            cb.append(castCsvDto.getZip());
            cb.append(Prefecture.getText(currentPrefectureId));
            cb.append(castCsvDto.getAddress1());
            cb.append(castCsvDto.getAddress2());
            cb.append(Prefecture.getText(prefectureId));
            cb.append(castCsvDto.getTel());
            cb.append(castCsvDto.getOccupation());
            cb.append(castCsvDto.getOccupationDetail());
            cb.append(castCsvDto.getHasMarriage());
            cb.append(castCsvDto.getHasChild());
            cb.append(castCsvDto.getHeight());
            cb.append(castCsvDto.getWeight());
            cb.append(castCsvDto.getBust() + "-" + castCsvDto.getWaist() + "-" + castCsvDto.getHip());
            cb.append(castCsvDto.getShoeSize());
            cb.append(castCsvDto.getPerformance());
            cb.append(experience);
            cb.append(castCsvDto.getProductionAffiliation());
            cb.append(castCsvDto.getYoutubeUrl());
            cb.append(castCsvDto.getTwitterAffiliation());
            cb.append(castCsvDto.getTwitterAccountUrl());
            cb.append(castCsvDto.getTwitterFollowerCount());
            cb.append(castCsvDto.getInstagramAffiliation());
            cb.append(castCsvDto.getInstagramAccountUrl());
            cb.append(castCsvDto.getInstagramFollowerCount());
            cb.append(castCsvDto.getYoutubeChannelUrl());
            cb.append(castCsvDto.getYoutubeChannelRegisteredCount());
            cb.append(castCsvDto.getTiktokAccountUrl());
            cb.append(castCsvDto.getTiktokFollowerCount());
            cb.append(castCsvDto.getBlogUrl());
            cb.append(castCsvDto.getWebsiteTitleFirst());
            cb.append(castCsvDto.getWebsiteUrlFirst());
            cb.append(castCsvDto.getWebsiteFollowerCountFirst());
            cb.append(castCsvDto.getWebsiteTitleSecond());
            cb.append(castCsvDto.getWebsiteUrlSecond());
            cb.append(castCsvDto.getWebsiteFollowerCountSecond());
            cb.append(castCsvDto.getWebsiteTitleThird());
            cb.append(castCsvDto.getWebsiteUrlThird());
            cb.append(castCsvDto.getWebsiteFollowerCountThird());
            cb.append(castCsvDto.getWebsiteTitleFourth());
            cb.append(castCsvDto.getWebsiteUrlFourth());
            cb.append(castCsvDto.getWebsiteFollowerCountFourth());
            cb.append(castCsvDto.getWebsiteTitleFifth());
            cb.append(castCsvDto.getWebsiteUrlFifth());
            cb.append(castCsvDto.getWebsiteFollowerCountFifth());
            cb.append(castCsvDto.getLineAffiliation());
            cb.append(castCsvDto.getAverageEvaluation());
            cb.append(castCsvDto.getCatchCopy());
            cb.append(castCsvDto.getMyAppeal());
            cb.append(castCsvDto.getAverageResponseTime());
            cb.append(castCsvDto.getIsOpenProfile());
            cb.append(ConvertDateFormatUtil.toDateFormat(castCsvDto.getCreated()));
            cb.append(castCsvDto.getLastLogin() != null ? ConvertDateFormatUtil.toDateFormat(castCsvDto.getLastLogin()) : "");
            cb.append(castCsvDto.getDesignationEstablishmentCount());
            cb.append(castCsvDto.getDesignationCount());
            cb.append(castCsvDto.getApplicationEstablishmentCount());
            cb.append(castCsvDto.getApplicationCount());
            cb.append(castCsvDto.getPriority());
            cb.append(castCsvDto.getUserMemo());
            cb.append(castCsvDto.getMailMagazine() == false ? "なし" : "あり" );
            pw.println(cb.build());
        }
        pw.flush();
        return pw;
    }

    private PrintWriter processingClient (PrintWriter pw) {
        CsvBuilder cb = new CsvBuilder();
        //タイトルカラム
        cb.append("クライアントID");
        cb.append("識別コード");
        cb.append("アライアンス名");
        cb.append("代理店コード");
        cb.append("法人略語");
        cb.append("法人略語");
        cb.append("法人名");
        cb.append("法人名カナ");
        cb.append("業種（大分類）");
        cb.append("業種（中分類）");
        cb.append("主な取り扱い商材");
        cb.append("担当者名");
        cb.append("担当者名カナ");
        cb.append("郵便番号");
        cb.append("都道府県");
        cb.append("住所1");
        cb.append("住所2");
        cb.append("url");
        cb.append("電話番号");
        cb.append("緊急時連絡先");
        cb.append("メールアドレス");
        cb.append("登録日時");
        cb.append("最終ログイン日時");
        cb.append("オファー成立数（募集）");
        cb.append("募集オファー登録数");
        cb.append("オファー成立数（指名）");
        cb.append("指名オファー登録数");
        cb.append("キャンペーンキャスト");
        cb.append("メールマガジン配信");
        cb.append("決済方法");
        cb.append("アライアンスのサブドメ");
        pw.println(cb.build());


        long clientId;
        Byte prefectureId;
        for (ClientCsv client : databaseService.getActiveClientCsvList()) {
            final ClientCsvDto clientCsvDto = new ClientCsvDto(client);

            clientId = 1000000 + clientCsvDto.getId();
            StringBuilder clientToken = new StringBuilder(String.valueOf(clientId));
            prefectureId = clientCsvDto.getPrefectureId();
            if(prefectureId == null)prefectureId = 0;

            cb = new CsvBuilder();
            cb.append("CC" + clientToken.delete(0, 1).toString());
            cb.append(clientCsvDto.getAllianceIndificationCode());
            cb.append(clientCsvDto.getAllianceName());
            cb.append(clientCsvDto.getAgencyCode());
            cb.append(clientCsvDto.getUsageCorporateAbbreviation() == 0 ? "なし" : (clientCsvDto.getUsageCorporateAbbreviation() == 1 ? "先頭につかう" : (clientCsvDto.getUsageCorporateAbbreviation() == 2 ? "末尾につかう": "")));
            cb.append(clientCsvDto.getCorporateAbbreviation());
            cb.append(clientCsvDto.getName());
            cb.append(clientCsvDto.getKana());
            cb.append(Constants.Client.INDUSTRY_GROUP_LIST[clientCsvDto.getIndustryGroup()]);
            cb.append(Constants.Client.INDUSTRY_TYPE_LIST[clientCsvDto.getIndustryType()]);
            cb.append(Objects.nonNull(clientCsvDto.getMaterialInIndustry()) ? Constants.Client.MATERIAL_IN_INDUSTRY_LIST[clientCsvDto.getMaterialInIndustry()] : "");
            cb.append(clientCsvDto.getStaffName());
            cb.append(clientCsvDto.getStaffNameKana());
            cb.append(clientCsvDto.getZip());
            cb.append(Prefecture.getText(prefectureId));
            cb.append(clientCsvDto.getAddress1());
            cb.append(clientCsvDto.getAddress2());
            cb.append(clientCsvDto.getUrl());
            cb.append(clientCsvDto.getTel());
            cb.append(clientCsvDto.getEmergencyContact());
            cb.append(clientCsvDto.getEmail());
            cb.append(clientCsvDto.getCreated() != null ? ConvertDateFormatUtil.toDateFormat(clientCsvDto.getCreated()) : "");
            cb.append(clientCsvDto.getLastLogin() != null ? ConvertDateFormatUtil.toDateFormat(clientCsvDto.getLastLogin()) : "");
            cb.append(clientCsvDto.getRecruitmentEstablishmentCount());
            cb.append(clientCsvDto.getRecruitmentCount());
            cb.append(clientCsvDto.getDesignationEstablishmentCount());
            cb.append(clientCsvDto.getDesignationCount());
            cb.append(clientCsvDto.getProfileCode() == null ? "" : clientCsvDto.getProfileCode());
            cb.append(clientCsvDto.getNewsletterReceiptFlg() == 1 ? "有" : "無");
            cb.append(clientCsvDto.getClientPaymentType() == null ? "" : Constants.ClientSettlement.PAYMENT_TYPE_SHOWING[clientCsvDto.getClientPaymentType()]);
            cb.append(clientCsvDto.getAllianceSubDomain());
            pw.println(cb.build());
        }
        pw.flush();
        return pw;
    }

    private PrintWriter processingOffer (PrintWriter pw) {
        //全体件数
        Integer count = databaseService.getAllDesignationOfferCount();
        //カウンター
        int maxCounter = count/200;
        if (count%200>0) maxCounter+=1;

        CsvBuilder cb = new CsvBuilder();
        //タイトルカラム
        cb.append("クライアントID");
        cb.append("識別コード");
        cb.append("アライアンスのサブドメ"); //HBLAB 20211018 add alliance subdomain32
        cb.append("代理店コード");
        cb.append("決済方法");
        cb.append("法人略語（有無）");
        cb.append("法人略語");
        cb.append("クライアント名");
        cb.append("オファーID（乱数）");
        cb.append("オファーID");
        cb.append("依頼したいこと"); ////HBLab 20210121 add offer type30
        cb.append("オファー名");
        cb.append("ステータス");
        cb.append("参考URL");
        cb.append("肖像利用期間（開始）");
        cb.append("肖像利用期間（終了）");
        cb.append("無期限");
        cb.append("競合排他有無");
        cb.append("競合排他期間（開始）");
        cb.append("競合排他期間（終了）");
        cb.append("SNS投稿");
        cb.append("投稿回数");
        cb.append("プロフィールコード");
        cb.append("キャスト名");
        cb.append("所属エージェントコード");
        cb.append("キャスト報酬");
        cb.append("稼働開始日");
        cb.append("稼働終了日");
        cb.append("オファー開始日時");
        cb.append("回答締め切り日時");
        cb.append("選考結果発表日");
        cb.append("登録日");
        cb.append("決済日時");
        cb.append("個別稼働開始日");
        cb.append("個別稼働終了日");
        pw.println(cb.build());

        Map<Byte,String> offerTypes = databaseService.getListOfferTypeCsv();

        for (int counter=0; counter<maxCounter; counter++) {
            int startPosition = counter * 200;

            for (OfferManagementCsv offer : databaseService.findAllDesignationJobList(startPosition)) {
                final OfferCsvDto offerDto = new OfferCsvDto(offer);
                long jobId = 10000000000000L + offerDto.getJobId();
                StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
                StringBuilder clientToken = new StringBuilder(String.valueOf(offerDto.getCalClientId()));

                String dataJobToken = "";
                if(offerDto.getTypeId() == 1) {
                    dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                } else if (offerDto.getTypeId() == 3) {
                    dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                } else if (offerDto.getTypeId() == 8) {
                    dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                }

                //ジャンルのカンマ区切りの文字列を取得
                String genreString = getGenreListString(offerDto.getGenre());

                //HBLab 20210121 Fill label for offer type value
                String offerType = "";
                if (Objects.nonNull(offerDto.getOfferType())) {
                    offerType = offerTypes.get(offerDto.getOfferType());
                }

                cb = new CsvBuilder();

                cb.append("CC" + clientToken.delete(0, 1).toString()); //クライアントID
                cb.append(offerDto.getAllianceIndificationCode()); //識別コード
                cb.append(offerDto.getAllianceSubdomain()); //アライアンスのサブドメ
                cb.append(offerDto.getAgencyCode()); //代理店コード
                cb.append(offerDto.getClientPaymentType() == null ? "" : Constants.ClientSettlement.PAYMENT_TYPE_LIST[offerDto.getClientPaymentType()]); //決済方法
                cb.append(offerDto.getUsageCorporateAbbreviation() == null ? "" : offerDto.getUsageCorporateAbbreviation() == 0 ? "なし" : offerDto.getUsageCorporateAbbreviation() == 1 ? "先頭に使う" : "末尾に使う"); //法人略語（有無）
                cb.append(offerDto.getCorporateAbbreviation() != null ? offerDto.getCorporateAbbreviation() : ""); //法人略語
                cb.append(offerDto.getName()); //クライアント名
                cb.append(BigIntObfuscator.obfuscateForJobId(offerDto.getJobId(), offerDto.getJobType())); //オファーID（乱数）
                cb.append(dataJobToken); //オファーID
                cb.append(offerType); //依頼したいこと
                cb.append(offerDto.getJobName()); //オファー名
                cb.append(offerDto.getStatus()); //ステータス
                cb.append(offerDto.getUrl()); //参考URL
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getImageUsageStart())); //肖像利用期間（開始）
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getImageUsageEnd())); //肖像利用期間（終了）
                cb.append(offerDto.getImageUsageNoLimit()); //無期限
                cb.append(offerDto.getAcceptsSuggestions()); //競合排他有無
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getContentionStart())); //競合排他期間（開始）
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getContentionEnd())); //競合排他期間（終了）
                cb.append(offerDto.getSnsUsage() == null ? "" :  offerDto.getSnsUsage() == 0 ? "任意" : offerDto.getSnsUsage() == 1 ? "あり" : offerDto.getSnsUsage() == 2 ? "なし" : ""); //SNS投稿
                cb.append(offerDto.getSnsPostCount() != null ? (offerDto.getSnsPostCount() + "回") : ""); //投稿回数
                cb.append(offerDto.getProfileCode()); //プロフィールコード
                cb.append(offerDto.getCastName()); //キャスト名
                cb.append(offerDto.getAgencyCodeCast()); //所属エージェントコード
                cb.append(offerDto.getAppearanceFee()); //キャスト報酬
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getWorkStartDatetime())); //稼働開始日
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getWorkEndDatetime())); //稼働終了日
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getRecruitmentStartDatetime())); //オファー開始日時
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getRecruitmentEndDatetime())); //回答締め切り日時
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getSelectionAnnouncement())); //選考結果発表日
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getRegisterDatetime())); //登録日
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getTransactionDatetime())); //決済日時
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getOperationStartDatetime())); //個別稼働開始日
                cb.append(ConvertDateFormatUtil.toDateFormat(offerDto.getOperationEndDatetime())); //個別稼働終了日
                pw.println(cb.build());
            }
            pw.flush();
        }
        return pw;
    }

    private PrintWriter processingDpCast (PrintWriter pw) {
        CsvBuilder cb = new CsvBuilder();
        //タイトルカラム
        cb.append("プロフィールコード");
        cb.append("CAST登録日");
        cb.append("キャスト名");
        cb.append("所属コード");
        cb.append("公開設定");
        cb.append("最終ログイン");
        cb.append("応募数");
        cb.append("応募成立数");
        cb.append("指名回数");
        cb.append("指名成立数");

        pw.println(cb.build());

        //Body
        Byte prefectureId;
        Byte currentPrefectureId;
        String regex = ",";
        Pattern p = Pattern.compile(regex);
        String experience;

        for (RegularCsvCast cast : databaseService.getRegularCsvForCast(null, null)) {
            /*
            final CastCsvDto castCsvDto = new CastCsvDto(model);
            currentPrefectureId = castCsvDto.getCurrentPrefecturesId();
            prefectureId = castCsvDto.getPrefectureId();
            if(castCsvDto.getExperience() != null){
                Matcher m = p.matcher(castCsvDto.getExperience());
                experience = m.replaceAll("　");
            }else {
                experience = null;
            }
            if(currentPrefectureId == null)currentPrefectureId = 0;
            if(prefectureId == null)prefectureId = 0;

             */

            cb = new CsvBuilder();
            cb.append(cast.getProfileCode());
            cb.append(ConvertDateFormatUtil.toDateFormat(cast.getCreated()));
            cb.append(cast.getName());
            cb.append(cast.getAgencyCode());
            cb.append(cast.getIsOpenProfile());
            cb.append(cast.getLastLogin() != null ? ConvertDateFormatUtil.toDateFormat(cast.getLastLogin()) : "");
            cb.append(cast.getApplicationCount());
            cb.append(cast.getApplicationEstablishmentCount());
            cb.append(cast.getDesignationCount());
            cb.append(cast.getDesignationEstablishmentCount());
            pw.println(cb.build());
        }
        pw.flush();
        return pw;
    }

    private String getGenreListString(String genreString) {

        if (genreString == null || genreString.isEmpty()) {
            return "";
        } else {

            // for parameter
            List<Long> ids = new ArrayList<Long>();

            // split genre id of comma separated and set ids.
            List<String> genreIds = Arrays.asList(genreString.split(","));
            for (String idString : genreIds) {
                Long genreId = Long.valueOf(idString);
                ids.add(genreId);
            }

            // fetch genres of the JOB.
            List<Genre> genres = databaseService.findByIdInOrderByOrderAsc(ids);

            // set genre labels and join them.
            List<String> genreLabels = new ArrayList<String>();
            for (Genre genre : genres) {
                genreLabels.add(genre.getLabel());
            }
            String genreLabelString = String.join(",", genreLabels);

            return genreLabelString;
        }
    }

}