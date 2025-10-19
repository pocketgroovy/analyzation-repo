package jp.cloudcasting.bijin.portal.thread;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.PaymentCsvDtoRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.csv.PaymentCsvDto;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.CsvBuilder;
import jp.cloudcasting.bijin.portal.util.ZenkakuKatakanaToHankakuKatakanaUtil;
import jp.cloudcasting.bijin.portal.util.ZipIO;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.mail.MessagingException;


public class PaymentCsvOutputThread extends Thread {

    private static final String DELIMITER = ",";
    private static final String NEW_LINE = "\n";
    private String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/csv/";

    private static final String CHAR_SET = "MS932";

    private static final String MAIL_MESSAGE_SUCCESS = "支払いCSVの作成が完了しました。";
    private static final String MAIL_MESSAGE_FAILED = "支払いCSVの作成に失敗しました。";

    private String resourceName;
    private PaymentCsvDtoRepository paymentCsvDtoRepository;
    private MailerService mailerService;
    private String mailAddress;
    private String userRole;
    private Byte periodTargetValue;
    private int startLimit;
    private int endLimit;


    public PaymentCsvOutputThread(
            String resourceName, PaymentCsvDtoRepository paymentCsvDtoRepository, MailerService mailerService,
            String mailAddress, String userRole,
            Byte periodTargetValue, int startLimit, int endLimit) {
        this.resourceName = resourceName;
        this.paymentCsvDtoRepository = paymentCsvDtoRepository;
        this.mailerService = mailerService;
        this.mailAddress = mailAddress;
        this.userRole = userRole;
        this.periodTargetValue = periodTargetValue;
        this.startLimit = startLimit;
        this.endLimit = endLimit;
    }

    public void run() {

        boolean result = false;
        Path path = null;
        File zipFile = null;

        try {
            String filename = resourceName + "_LIST_" + new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
            CsvBuilder cb = new CsvBuilder();
            //全体件数
            Integer count = paymentCsvDtoRepository.numPaymentCsv(periodTargetValue, startLimit, endLimit, -1);
            //カウンター
            int maxCounter = count/200;
            if (count%200>0) maxCounter+=1;

            Path dir = Paths.get(BASE_PATH);
            if (Files.notExists(dir)) Files.createDirectories(dir);

            // 出力ファイル
            path = Paths.get(BASE_PATH + filename + ".csv");
            Files.deleteIfExists(path);
            Files.createFile(path);
            PrintWriter pw = new PrintWriter(new BufferedWriter
                    (new OutputStreamWriter(new FileOutputStream(path.toFile()), Charset.forName(CHAR_SET))));

            if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
                //タイトルカラム
                cb.append("決済ID");
                cb.append("増額1決済ID");
                cb.append("増額2決済ID");
                cb.append("決済日時");
                cb.append("クライアントID");
                cb.append("オファー法人名");
                cb.append("所属エージェントコード");
                cb.append("所属エージェント名");
                cb.append("案件名");
                cb.append("案件ID（乱数）");
                cb.append("案件ID");
                cb.append("稼働終了日");
                cb.append("client完了報告評価登録日");
                cb.append("cast完了報告お仕事完了日");
                cb.append("報酬");
                cb.append("増額報酬1");
                cb.append("増額報酬2");
                cb.append("支払合計");
                cb.append("プロフィールコード");
                cb.append("所属エージェントコード");
                cb.append("所属エージェント名");
                cb.append("所属プロダクションコード");
                cb.append("所属プロダクション名");
                cb.append("ニックネーム");
                cb.append("本名");
                cb.append("振込先登録");
                cb.append("更新・登録日");
                cb.append("プロフィールコード");
                cb.append("フリガナ/ニックネームフリガナ");
                cb.append("本名/ニックネーム");
                cb.append("本名");
                cb.append("本名/フリガナ");
                cb.append("CC登録日");
                cb.append("郵便番号");
                cb.append("住所");
                cb.append("住所_建物名");
                cb.append("プロフィールコード");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("キャスト固定値");
                cb.append("銀行番号");
                cb.append("支店番号");
                cb.append("口座番号");
                cb.append("口座名義");
                cb.append("名義フリガナ");
                cb.append("本名/ニックネーム");
                cb.append("本名/ニックネーム");
                cb.append("最終ログイン日時");
                cb.append("【備考】口座名義が本人と異なる理由");
                cb.append("識別コード");
                cb.append("アライアンス名");
                pw.println(cb.build());

                for (int counter=0; counter<maxCounter; counter++) {
                    int startposition = counter * 200;
                    //Body
                    for (PaymentCsvDto dto : paymentCsvDtoRepository.getPaymentCsvList(periodTargetValue, startLimit, endLimit, startposition)) {
                        Long clientId = 1000000 + dto.getClientId();
                        StringBuilder clientToken = new StringBuilder(String.valueOf(clientId));
                        String HankanaName = ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(dto.getLastNameKana() + dto.getFirstNameKana());
                        String HankanaNickName = ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(dto.getNickNameKana());
                        String HanNickName = ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(dto.getNickName());

                        long shortJobId = dto.getJobId();
                        long jobId = 10000000000000L + shortJobId;            
                        StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
                        String dataJobToken = "";
                        if(dto.getJobType() == 0) {
                            if(dto.getTypeId() == 1) {
                                dataJobToken = "JB" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 3) {
                                dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 8) {
                                dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
                            }
                        } else if (dto.getJobType() == 1) {
                            if(dto.getTypeId() == 1) {
                                dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 3) {
                                dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 8) {
                                dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                            }
                        }

                        cb = new CsvBuilder();
                        cb.append(dto.getOrderId());
                        cb.append(dto.getIncreaseRemunerationIDList() != null && dto.getIncreaseRemunerationIDList().size() >= 1 ? dto.getIncreaseRemunerationIDList().get(0) : "");
                        cb.append(dto.getIncreaseRemunerationIDList() != null && dto.getIncreaseRemunerationIDList().size() == 2 ? dto.getIncreaseRemunerationIDList().get(1) : "");
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getTransactionDatetime()));
                        cb.append("CC" + clientToken.delete(0, 1).toString());
                        cb.append(dto.getClientName());
                        cb.append(dto.getAgencyCode() != null ? dto.getAgencyCode() : "");
                        cb.append(dto.getAgencyName() != null ? dto.getAgencyName() : "");
                        cb.append(dto.getJobName());
                        cb.append(dto.getEncryptJobId());
                        cb.append(dataJobToken);
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getWorkEndDatetime()));
                        cb.append(dto.getClientRegisterDate() != null ? ConvertDateFormatUtil.toDateFormat(dto.getClientRegisterDate()) : "");
                        cb.append(dto.getCastRegisterDate() != null ? ConvertDateFormatUtil.toDateFormat(dto.getCastRegisterDate()) : "");
                        cb.append(dto.getRemuneration());
                        cb.append(dto.getIncreaseRemunerationFeeList() != null && dto.getIncreaseRemunerationFeeList().size() >= 1 ? Long.toString(dto.getIncreaseRemunerationFeeList().get(0)) : "");
                        cb.append(dto.getIncreaseRemunerationFeeList() != null && dto.getIncreaseRemunerationFeeList().size() >= 2 ? Long.toString(dto.getIncreaseRemunerationFeeList().get(1)) : "");
                        cb.append(dto.getTotalFee());
                        cb.append(dto.getProfileCode());
                        cb.append(dto.getAgencyCode() != null ? dto.getAgencyCode() : "");
                        cb.append(dto.getAgencyName() != null ? dto.getAgencyName() : "");
                        cb.append(dto.getProductionId() != 0 ? Long.toString(dto.getProductionId()) : "");
                        cb.append(dto.getProductionName() != null ? dto.getProductionName() : "");
                        cb.append(dto.getNickName());
                        cb.append(dto.getLastName() + dto.getFirstName());
                        cb.append(dto.getPayee()); //振込先登録
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getRegisterDate()));
                        cb.append(dto.getProfileCode());
                        cb.append(HankanaName + "/" + HankanaNickName);
                        cb.append(dto.getLastName() + dto.getFirstName() + "/" + HanNickName);
                        cb.append(dto.getLastName() + dto.getFirstName());
                        cb.append(dto.getLastName() + dto.getFirstName() + "/" + HankanaName);
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getCreatedDate()));
                        cb.append(dto.getZip());
                        cb.append(dto.getAddress1());
                        cb.append(dto.getAddress2());
                        cb.append(dto.getProfileCode());
                        cb.append("2002");
                        cb.append("1006");
                        cb.append("1001");
                        cb.append("1006");
                        cb.append("1");
                        cb.append("99");
                        cb.append("1");
                        cb.append(dto.getBankName() != null ? dto.getBankName() : "");
                        cb.append(dto.getBranchName() != null ? dto.getBranchName() : "");
                        cb.append(dto.getAccountNumber() != null ? dto.getAccountNumber() : "");
                        cb.append(dto.getAccountHolderName() != null ? dto.getAccountHolderName() : "");
                        cb.append(ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(dto.getAccountHolderNameKana()));
                        cb.append(dto.getLastName() + dto.getFirstName() + "/" + HanNickName);
                        cb.append(dto.getLastName() + dto.getFirstName() + "/" + HanNickName);
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getLastLongin()));
                        cb.append(dto.getRemarks());
                        cb.append(dto.getAllianceIndificationCode());
                        cb.append(dto.getAllianceName());
                        pw.println(cb.build());
                    }
                    pw.flush();
                }
            } else {
                //タイトルカラム
                cb.append("決済ID");
                cb.append("増額1決済ID");
                cb.append("増額2決済ID");
                cb.append("決済日時");
                cb.append("クライアントID");
                cb.append("オファー法人名");
                cb.append("所属エージェントコード");
                cb.append("所属エージェント名");
                cb.append("案件名");
                cb.append("案件ID（乱数）");
                cb.append("案件ID");
                cb.append("稼働終了日");
                cb.append("client完了報告評価登録日");
                cb.append("cast完了報告お仕事完了日");
                cb.append("報酬");
                cb.append("増額報酬1");
                cb.append("増額報酬2");
                cb.append("支払合計");
                cb.append("プロフィールコード");
                cb.append("所属エージェントコード");
                cb.append("所属エージェント名");
                cb.append("所属プロダクションコード");
                cb.append("所属プロダクション名");
                cb.append("ニックネーム");
                cb.append("本名");
                cb.append("振込先登録");
                cb.append("更新・登録日");
                cb.append("最終ログイン日時");
                cb.append("【備考】口座名義が本人と異なる理由");
                cb.append("識別コード");
                cb.append("アライアンス名");
                pw.println(cb.build());

                for (int counter=0; counter<maxCounter; counter++) {
                    int startposition = counter * 200;
                    //Body
                    for (PaymentCsvDto dto : paymentCsvDtoRepository.getPaymentCsvList(periodTargetValue, startLimit, endLimit, startposition)) {
                        Long clientId = 1000000 + dto.getClientId();
                        StringBuilder clientToken = new StringBuilder(String.valueOf(clientId));

                        long shortJobId = dto.getJobId();
                        long jobId = 10000000000000L + shortJobId;            
                        StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
                        String dataJobToken = "";
                        if(dto.getJobType() == 0) {
                            if(dto.getTypeId() == 1) {
                                dataJobToken = "JB" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 3) {
                                dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 8) {
                                dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
                            }
                        } else if (dto.getJobType() == 1) {
                            if(dto.getTypeId() == 1) {
                                dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 3) {
                                dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                            } else if(dto.getTypeId() == 8) {
                                dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                            }
                        }

                        cb = new CsvBuilder();
                        cb.append(dto.getOrderId());
                        cb.append(dto.getIncreaseRemunerationIDList() != null && dto.getIncreaseRemunerationIDList().size() >= 1 ? dto.getIncreaseRemunerationIDList().get(0) : "");
                        cb.append(dto.getIncreaseRemunerationIDList() != null && dto.getIncreaseRemunerationIDList().size() == 2 ? dto.getIncreaseRemunerationIDList().get(1) : "");
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getTransactionDatetime()));
                        cb.append("CC" + clientToken.delete(0, 1).toString());
                        cb.append(dto.getClientName());
                        cb.append(dto.getAgencyCode() != null ? dto.getAgencyCode() : "");
                        cb.append(dto.getAgencyName() != null ? dto.getAgencyName() : "");
                        cb.append(dto.getJobName());
                        cb.append(dto.getEncryptJobId());
                        cb.append(dataJobToken);
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getWorkEndDatetime()));
                        cb.append(dto.getClientRegisterDate() != null ? ConvertDateFormatUtil.toDateFormat(dto.getClientRegisterDate()) : "");
                        cb.append(dto.getCastRegisterDate() != null ? ConvertDateFormatUtil.toDateFormat(dto.getCastRegisterDate()) : "");
                        cb.append(dto.getRemuneration());
                        cb.append(dto.getIncreaseRemunerationFeeList() != null && dto.getIncreaseRemunerationFeeList().size() >= 1 ? Long.toString(dto.getIncreaseRemunerationFeeList().get(0)) : "");
                        cb.append(dto.getIncreaseRemunerationFeeList() != null && dto.getIncreaseRemunerationFeeList().size() >= 2 ? Long.toString(dto.getIncreaseRemunerationFeeList().get(1)) : "");
                        cb.append(dto.getTotalFee());
                        cb.append(dto.getProfileCode());
                        cb.append(dto.getAgencyCode() != null ? dto.getAgencyCode() : "");
                        cb.append(dto.getAgencyName() != null ? dto.getAgencyName() : "");
                        cb.append(dto.getProductionId() != 0 ? Long.toString(dto.getProductionId()) : "");
                        cb.append(dto.getProductionName() != null ? dto.getProductionName() : "");
                        cb.append(dto.getNickName());
                        cb.append(dto.getLastName() + dto.getFirstName());
                        cb.append(dto.getPayee()); //振込先登録
                        cb.append(ConvertDateFormatUtil.toDateFormat(dto.getLastLongin()));
                        cb.append(dto.getRemarks());
                        cb.append(dto.getAllianceIndificationCode());
                        cb.append(dto.getAllianceName());
                        pw.println(cb.build());
                    }
                    pw.flush();
                }
            }
            pw.close();

            //zipファイル作成
            zipFile = new File(BASE_PATH, filename + ".zip");
            result = ZipIO.createZip(zipFile, zipFile.getParentFile(), new File[]{path.toFile()});

            if (result) {
                String mailBody = MAIL_MESSAGE_SUCCESS + "\n"
                        + "受付ファイル：" + "CC_" + filename;
                mailerService.sendMailAttachFile(mailAddress, "支払いCSV作成完了のお知らせ", mailBody, zipFile);
            }
        } catch (MessagingException me) {
            me.printStackTrace();
        } catch (IOException ioe) {
            ioe.printStackTrace();
        } finally {
            if (!result) {
                try {
                    mailerService.sendMail(mailAddress, "支払いCSV作成依頼 出力失敗", MAIL_MESSAGE_FAILED);
                } catch (MessagingException me) {
                    me.printStackTrace();
                }
                System.out.println(resourceName + "_CSV出力Thread終了：失敗");
            } else {
                //送信したCSV,zipファイルを削除する。
                path.toFile().delete();
                zipFile.delete();
                System.out.println(resourceName + "_CSV出力Thread終了：成功");
            }
        }
    }
}