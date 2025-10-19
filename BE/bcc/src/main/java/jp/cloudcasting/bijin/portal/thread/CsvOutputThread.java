package jp.cloudcasting.bijin.portal.thread;

import jp.cloudcasting.bijin.common.repository.SubscriberCsvDtoRepository;
import jp.cloudcasting.bijin.portal.dto.csv.SubscriberCsvDto;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.ZipIO;
import jp.cloudcasting.bijin.portal.util.CsvBuilder;

import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.nio.charset.Charset;

import javax.mail.MessagingException;

public class CsvOutputThread extends Thread {

    private static final String DELIMITER = ",";
    private static final String NEW_LINE = "\n";
    private static final String BASE_PATH = "/tmp";
    private static final String CHAR_SET = "MS932";
    private static final String MAIL_ADDRESS = "csv@cloudcasting.jp";

    private static final String MAIL_MESSAGE_SUCCESS = "CCからCSVをダウンロードしました。";
    private static final String MAIL_MESSAGE_FAILED = "CCでCSVのダウンロードに失敗しました。";

    private String resourceName;
    private Long jobId;
    private SubscriberCsvDtoRepository subscriberCsvDtoRepository;
    private MailerService mailerService;


    public CsvOutputThread(String resourceName, Long jobId, SubscriberCsvDtoRepository subscriberCsvDtoRepository, MailerService mailerService) {
        this.resourceName = resourceName;
        this.jobId = jobId;
        this.subscriberCsvDtoRepository = subscriberCsvDtoRepository;
        this.mailerService = mailerService;
    }
    
    public void run() {

	boolean result = false;
        try {
            System.out.println(resourceName.toUpperCase() + "_CSV出力Thread開始");

            //ファイル名
            String filename = resourceName.toUpperCase() + "_LIST_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

            File csvFile = new File(BASE_PATH, filename + ".csv");


            PrintWriter pw = new PrintWriter(new BufferedWriter
            (new OutputStreamWriter(new FileOutputStream(csvFile), Charset.forName(CHAR_SET))));

            if ("subscriber".equals(resourceName)) {
                pw = createSubscriberCsvRows(pw);
            }

            pw.close();

            //zipファイル作成
            File zipFile = new File( BASE_PATH, filename + ".zip");
            result = ZipIO.createZip(zipFile, zipFile.getParentFile(), new File[]{csvFile});

            if (result) {
                mailerService.sendMailAttachFile(MAIL_ADDRESS, "CC_" + filename, MAIL_MESSAGE_SUCCESS, zipFile);
            }
        } catch (MessagingException me) {
            me.printStackTrace();
        } catch (IOException ioe) {
            ioe.printStackTrace();
        } finally {
            if (!result) {
                try {
                    mailerService.sendMail(MAIL_ADDRESS, "CC_" + resourceName.toUpperCase() + "_LIST_出力失敗", MAIL_MESSAGE_FAILED);
                } catch (MessagingException me) {
                    me.printStackTrace();
                } 
                System.out.println(resourceName.toUpperCase() + "_CSV出力Thread終了：失敗");
            } else {
                System.out.println(resourceName.toUpperCase() + "_CSV出力Thread終了：成功");
            }
        }
    }

    /**
     * 応募者CSVのリスト生成
     * @return
     */
    private PrintWriter createSubscriberCsvRows(PrintWriter pw) {

        CsvBuilder cb = new CsvBuilder();
        // 列名
        cb.append("プロフィールコード");
        cb.append("所属エージェントコード");
        cb.append("プロフィールURL");
        cb.append("ニックネーム");
        cb.append("案件ID");
        cb.append("ステータス 0:未判定 2:合格 3:検討中 4:不合格");
        cb.append("緊急連絡先");
        cb.append("画像追加依頼１（url）");
        cb.append("画像追加依頼２（url）");
        cb.append("動画追加依頼");
        cb.append("自由質問項目１（フリーテキスト）");
        cb.append("自由質問項目２（フリーテキスト）");
        cb.append("自由質問項目３（フリーテキスト）");
        cb.append("自由質問項目４（フリーテキスト）");
        cb.append("自由質問項目５（フリーテキスト）");
        cb.append("応募日時");
        cb.append("確定：稼働終了日");
        cb.append("メモ");
        cb.append("キャスト報酬（総額）");
        cb.append("CCサービス手数料");
        cb.append("個別稼働開始日");
        cb.append("個別稼働終了日");
        pw.println(cb.build());

        int count = 0;
        for (SubscriberCsvDto subscriberDto : subscriberCsvDtoRepository.findByList(jobId)) {

            count ++;

            cb = new CsvBuilder();
            jobId = 10000000000000L + subscriberDto.getJobId();
            StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
            String dataJobToken = "";
            if(subscriberDto.getTypeId() == 1) {
                dataJobToken = "JB" + jobToken.delete(0, 1).toString();
            } else if (subscriberDto.getTypeId() == 3) {
                dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
            } else if (subscriberDto.getTypeId() == 8) {
                dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
            }

            cb.append(subscriberDto.getProfileCode());
            cb.append(subscriberDto.getAgencyCode());
            cb.append("https://cloudcasting.jp/profile/" + subscriberDto.getProfileCode());
            cb.append(subscriberDto.getNickname());
            cb.append(dataJobToken);
            cb.append(subscriberDto.getSubscriberStatus());
            cb.append(subscriberDto.getTel());
            cb.append("https://cloudcasting.jp/uploaded/subscriber/" + subscriberDto.getId() + "/" + subscriberDto.getPicture1());
            cb.append("https://cloudcasting.jp/uploaded/subscriber/" + subscriberDto.getId() + "/" + subscriberDto.getPicture2());
            cb.append(subscriberDto.getMovie() != null? "https://cloudcasting.jp/uploaded/subscriber/" + subscriberDto.getId() + "/" + subscriberDto.getMovie() : subscriberDto.getVideoUrl());
            cb.append(subscriberDto.getFreeAnswer1());
            cb.append(subscriberDto.getFreeAnswer2());
            cb.append(subscriberDto.getFreeAnswer3());
            cb.append(subscriberDto.getFreeAnswer4());
            cb.append(subscriberDto.getFreeAnswer5());
            cb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getRegisterDatetime()));
            cb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getWorkEndDatetime()));
            cb.append(subscriberDto.getRemarks());
            cb.append(subscriberDto.getTotalFee());
            cb.append(subscriberDto.getCastServiceCommission());
            cb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getOperationStartDatetime()));
            cb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getOperationEndDatetime()));
            pw.println(cb.build());

            if (count % 1000 == 0) {
                pw.flush();
            }
        }
        pw.flush();
        return pw;
    }

}
