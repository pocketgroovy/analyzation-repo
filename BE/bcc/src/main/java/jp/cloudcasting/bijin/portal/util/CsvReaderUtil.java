package jp.cloudcasting.bijin.portal.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.web.multipart.MultipartFile;

public class CsvReaderUtil {
    final static int NUMBER_OF_COLUMNS_IN_CASTRANK_CSV_FILE = 2;

    public static List<String> getCsvData(MultipartFile file) throws IOException{
        List<String> csvRow = new ArrayList<>();
        InputStream csvStream = file.getInputStream();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(csvStream, "SJIS"))) {
            String line = "";
            while(line != null){
                if(line != null){
                    line = buildRecord(br);
                    csvRow.add(line);
                }
            }
        }
        return csvRow;
    }

    public static List<String> getCsvDataWithIgnoreLine(MultipartFile file, String commentMark) throws IOException{
        List<String> csvRow = new ArrayList<>();
        InputStream csvStream = file.getInputStream();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(csvStream, "SJIS"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.contains(commentMark) || line.equals("")) {
                    continue;
                } else {
                    csvRow.add(line);
                }
            }
        }
        return csvRow;
    }

    /**
     * BufferedReaderから1レコード分のテキストを取り出す。
     * @param reader 行データを取り出すBufferedReader。
     * @return 1レコード分のテキスト。
     * @throws IOException 入出力エラー
     */
    private static String buildRecord (BufferedReader reader) throws IOException{
      String result = reader.readLine();
      int pos;
      if (result != null && 0 < result.length() && 0 <= (pos = result.indexOf("\""))){
          boolean inString = true;
          String rawline = result;
          String newline = null;
          StringBuffer buff = new StringBuffer(1024);
          while (true) {
              while (0 <= (pos = rawline.indexOf("\"", ++pos))) {
                  inString = !inString;
              }
              if (inString && (newline = reader.readLine()) != null) {
                  buff.append(rawline);
                  buff.append("\n");
                  pos = -1;
                  rawline = newline;
                  continue;
              }else {
                  if (inString || 0 < buff.length()) {
                      buff.append(rawline);
                      if (inString) {
                          buff.append("\"");
                      }
                      result = buff.toString();
                  }
                  break;
              }
          }
      }
      return result;
    }

    /**
     * 1レコード分のテキストを分割してフィールドの配列にする。
     * @param src 1レコード分のテキストデータ。
     * @param dest フィールドの配列の出力先。
     */
    public static List<String> splitRecord(String src){
        String[]  columns = src.split(",");
        int maxlen = columns.length;
        int startPos, endPos, columnlen;
        StringBuffer buff = new StringBuffer(1024);
        String column;
        boolean isInString, isEscaped;
        List<String> resultList = new ArrayList<>();
        for (int index = 0; index < maxlen; index++) {
            column = columns[index];
            if ((endPos = column.indexOf("\"")) < 0) {
                resultList.add(column);
            } else {
                isInString = (endPos == 0);
                isEscaped = false;
                columnlen = column.length();
                buff.setLength(0);
                startPos = (isInString)? 1: 0;
                while (startPos < columnlen) {
                    if (0 <= (endPos = column.indexOf("\"", startPos))) {
                        buff.append((startPos < endPos)?
                        column.substring(startPos, endPos): isEscaped? "\"": "");
                        isEscaped = !isEscaped;
                        isInString = !isInString;
                        startPos = ++endPos;
                    } else {
                        buff.append(column.substring(startPos));
                        if (isInString && index < maxlen - 1) {
                            column = columns[++index];
                            columnlen = column.length();
                            buff.append(",");
                            startPos = 0;
                        } else {
                            break;
                        }
                    }
                }
                resultList.add(column);
            }
        }
        return resultList;
    }

    /**
     * カンマ区切りで行を分割し、文字列配列を返す。
     *
     * ※下記について、アンエスケープ後の文字列を返す。
     * 1. 値にカンマ(,)を含む場合は,値の前後をダブルクオート(")で囲う
     * 2. ダブルクオート(")は，2つのダブルクオートに置換する("")
     *
     * */
    public static String[] splitLineWithComma(String line) {

        /** 後ろに偶数個の「"」が現れる「,」にマッチする正規表現 */
        final String REGEX_CSV_COMMA = ",(?=(([^\"]*\"){2})*[^\"]*$)";

        /** 最初と最後の「"」にマッチする正規表現*/
        final String REGEX_SURROUND_DOUBLEQUATATION = "^\"|\"$";

        /** 「""」にマッチする正規表現 */
        final String REGEX_DOUBLEQUOATATION = "\"\"";

        // 分割後の文字列配列
        String[] arr = null;

        try {
            // １、「"」で囲まれていない「,」で行を分割する。
            Pattern cPattern = Pattern.compile(REGEX_CSV_COMMA);
            String[] cols = cPattern.split(line, -1);

            arr = new String[cols.length];
            for (int i = 0, len = cols.length; i < len; i++) {
                String col = cols[i].trim();

                // ２、最初と最後に「"」があれば削除する。
                Pattern sdqPattern =
                    Pattern.compile(REGEX_SURROUND_DOUBLEQUATATION);
                Matcher matcher = sdqPattern.matcher(col);
                col = matcher.replaceAll("");

                // ３、エスケープされた「"」を戻す。
                Pattern dqPattern =
                    Pattern.compile(REGEX_DOUBLEQUOATATION);
                matcher = dqPattern.matcher(col);
                col = matcher.replaceAll("\"");

                arr[i] = col;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return arr;
    }

    /**
     * キャストリストから登録されるTagに紐づくユーザーのvalidate
     *
     * @param csvRow
     * @return
     * @throws IOException
     */
    public static List<String> validateBundleRegistCsvData(List<String> csvRow) throws IOException {

        // user_id,profile_code validation pettern
        String v1 = "^[0-9a-zA-Z]+$";
        Pattern p0 = Pattern.compile(v1);

        List<String> validateResult = new ArrayList<>();
        for (String row : csvRow) {

            // プロフィールコードのemptyをチェック
            if (row.isEmpty()) {
                validateResult.add("※プロフィールコードは必須入力です。");
                break;
            }

            // パターンの正当性をチェック
            Matcher m0 = p0.matcher(row);
            if (!m0.find()) {
                validateResult.add("※プロフィールコードに半角英数字以外の値が含まれています。");
                break;
            }

        }

        return validateResult;
    }

    /**
     * Verify the profile code with the transferred csv file
     *
     * @param csvRow row in csv file
     * @return validate result
     */
    public static List<String> validateCsvCastRank(List<String> csvRow) {
        String profileCodePattern = Constants.RegexConstants.PROFILE_CODE_PATTERN;

        boolean isProfileCodeCorrectFormat = false;
        boolean isCastRankCsvFile = false;

        List<String> validateResult = new ArrayList<>();

        for (String row : csvRow) {
            String[] columns = row.split(",");
            String profileCode = columns[0].trim();

            if (columns.length == NUMBER_OF_COLUMNS_IN_CASTRANK_CSV_FILE) {
                Pattern pattern = Pattern.compile(profileCodePattern);
                Matcher matcher = pattern.matcher(profileCode);
                if (!isProfileCodeCorrectFormat) {
                    isProfileCodeCorrectFormat = !matcher.find();
                }
            } else {
                isCastRankCsvFile = true;
            }
        }

        if (isProfileCodeCorrectFormat) {
            validateResult.add("※プロフィールコードに半角英数字以外の値が含まれています。");
        }
        if (isCastRankCsvFile) {
            validateResult.add("選択されたファイルは正しくありません。");
        }
        return validateResult;
    }

    public static List<String> validateCsvData(List<String> csvRow) throws IOException{

        //user_name validation pettern
        String v1 = "^[0-9a-zA-Z._]+$";

        //user_id,profile_code validation pettern
        String v2 = "^[0-9a-zA-Z]+$";

        //follower validation pettern
        String v3 = "^[0-9]+$";

        List<String> validateResult = new ArrayList<>();

        boolean result0 = false;
        boolean result1 = false;
        boolean result2 = false;
        boolean result3 = false;
        boolean result4 = false;

        for(String row : csvRow){
            String[] spStr = row.split(",");
            if(spStr.length >= 4){
            //判定するパターンを生成
                Pattern p0 = Pattern.compile(v2);
                Matcher m0 = p0.matcher(spStr[0]);
                if(!result0){
                    result0 = !m0.find();
                }

                Pattern p1 = Pattern.compile(v1);
                Matcher m1 = p1.matcher(spStr[1]);
                if(!result1){
                    result1 = !m1.find();
                }

                Pattern p2 = Pattern.compile(v2);
                Matcher m2 = p2.matcher(spStr[2]);
                if(!result2 && !spStr[2].isEmpty()){
                    result2 = !m2.find();
                }

                Pattern p3 = Pattern.compile(v3);
                Matcher m3 = p3.matcher(spStr[3]);
                if(!result3){
                    result3 = !m3.find();
                }


                if(spStr[0].isEmpty() || spStr[1].isEmpty() || spStr[3].isEmpty()){
                    result4 = true;
                }

            }else{
                result4 = true;
            }
        }

        if(result0){
            validateResult.add("※プロフィールコードに半角英数字以外の値が含まれています。");
        }
        if(result1){
            validateResult.add("※usernameに半角英数字._以外の値が含まれています。");
        }
        if(result2){
            validateResult.add("※userIDに半角英数字以外の値が含まれています。");
        }
        if(result3){
            validateResult.add("※followerに半角数字以外の値が含まれています。");
        }
        if(result4){
            validateResult.add("※空白のデータがあります。userID以外の項目は必須入力です。");
        }

        return validateResult;
    }

    public static List<String> validateCsvDataForRegister(List<String> csvRow) throws IOException{

        //zip validation pettern
        String v1 = "^\\d{3}-\\d{4}$";

        //shoeSize validation pettern
        String v2 = "^[0-9-\\.]+$";

        //height validation pettern
        String v3 = "^[0-9]+$";

        List<String> validateResult = new ArrayList<>();

        DateFormat format1=new SimpleDateFormat("yyyy-MM-dd");
        DateFormat format2=new SimpleDateFormat("yyyy/MM/dd");

        ArrayList<String> checkList = new ArrayList<String>();
        checkList.add("地上波番組");
        checkList.add("雑誌・カタログ");
        checkList.add("CM");
        checkList.add("ファッションショー");
        checkList.add("ドラマ・舞台");
        checkList.add("ラジオ・MC");
        checkList.add("ミス〇〇");
        checkList.add("サロンモデル");
        checkList.add("撮影会");
        checkList.add("ライブ／イベント");
        checkList.add("ライター");
        checkList.add("モニター");
        checkList.add("エキストラ");
        checkList.add("なし");

        //キャスト名
        boolean result0 = false;
        //メールアドレス
        boolean result1 = false;
        //ログインパスワード
        boolean result2 = false;
        //姓
        boolean result3 = false;
        //名
        boolean result4 = false;
        //セイ
        boolean result5 = false;
        //メイ
        boolean result6 = false;
        //郵便番号
        boolean result7 = false;
        //住所
        boolean result8 = false;
        //マンション・部屋番号
        boolean result9 = false;
        //電話番号
        boolean result10 = false;
        //職業詳細
        boolean result11 = false;
        //身長
        boolean result12 = false;
        //体重
        boolean result13 = false;
        //バスト
        boolean result14 = false;
        //ウエスト
        boolean result15 = false;
        //ヒップ
        boolean result16 = false;
        //足のサイズ
        boolean result17 = false;
        //出演実績
        boolean result18 = false;
        //自己PR
        boolean result19 = false;
        //プロダクション名
        boolean result20 = false;
        //メイン画像
        boolean result21 = false;
        //キャスト種別
        boolean result22 = false;
        //プロダクション所属
        boolean result23 = false;
        //画像フォルダ名
        boolean result24 = false;
        //子ども入力形式チェック
        boolean result25 = false;
        //既婚・未婚入力形式チェック
        boolean result26 = false;
        //性別入力形式チェック
        boolean result27 = false;
        //生年月日入力形式チェック
        boolean result28 = false;
        boolean result29 = false;
        boolean result30 = false;
        //活動経験形式チェック
        boolean result31 = false;



        Iterator<String> it = csvRow.iterator();

        int n = 0;
        while(it.hasNext()){
            String i = it.next();
            if(i != null){
                if(n < 3){
                    it.remove();
                }else{

                }
            }else{
                it.remove();
            }
            n++;
        }

        for(String row : csvRow){
            if(row != null){
                String[] spStr = splitLineWithComma(row);

                if(spStr[37].equals("有効")){

                    //キャスト名必須入力、文字数チェック
                    if(!spStr[4].isEmpty()){
                        if(!result0 && spStr[4].length() > 40){
                            result0 = true;
                        }
                    }else{
                        result0 = true;
                    }

                    //メールアドレス文字数チェック
                    if(!spStr[5].isEmpty()){
                        if(!result1 && spStr[5].length() > 254){
                            result1 = true;
                        }
                    }

                    //ログインパスワード文字数チェック
                    if(!spStr[6].isEmpty()){
                        if(!result2 && (spStr[6].length() > 20 || spStr[6].length() < 8)){
                            result2 = true;
                        }
                    }

                    //姓文字数チェック
                    if(!spStr[8].isEmpty()){
                        if(!result3 && spStr[8].length() > 20){
                            result3 = true;
                        }
                    }

                    //名文字数チェック
                    if(!spStr[9].isEmpty()){
                        if(!result4 && spStr[9].length() > 20){
                            result4 = true;
                        }
                    }

                    //セイ文字数チェック
                    if(!spStr[10].isEmpty()){
                        if(!result5 && spStr[10].length() > 20){
                            result5 = true;
                        }
                    }

                    //メイ文字数チェック
                    if(!spStr[11].isEmpty()){
                        if(!result6 && spStr[11].length() > 20){
                            result6 = true;
                        }
                    }


                    //生年月日チェック
                    if(!spStr[12].isEmpty()){
                        if(!result30){
                            format1.setLenient(false);
                            format2.setLenient(false);
                            try {
                                format1.parse(spStr[12]);
                                result28 = false;
                            } catch (Exception e) {
                                result28 = true;
                            }
                            try {
                                format2.parse(spStr[12]);
                                result29 = false;
                            } catch (Exception e) {
                                result29 = true;
                            }
                            if(result29 && result28){
                                result30 = true;
                            }
                        }
                    }

                    //性別チェック
                    if(!spStr[13].isEmpty()){
                        if(!(spStr[13].equals("男性") || spStr[13].equals("女性") || spStr[13].equals("その他"))){
                            result27 = true;
                        }
                    }

                    //郵便番号形式、文字数チェック
                    Pattern p1 = Pattern.compile(v1);
                    if(!spStr[14].isEmpty()){
                        Matcher m1 = p1.matcher(spStr[14]);
                        if(!result7 && (!m1.find() || spStr[14].length() != 8)){
                            result7 = true;
                        }
                    }

                    //住所文字数チェック
                    if(!spStr[16].isEmpty()){
                        if(!result8 && spStr[16].length() > 128){
                            result8 = true;
                        }
                    }

                    //マンション・部屋番号文字数チェック
                    if(!spStr[17].isEmpty()){
                        if(!result9 && spStr[17].length() > 128){
                            result9 = true;
                        }
                    }

                    //電話番号形式、文字数チェック
                    Pattern p3 = Pattern.compile(v3);
                    if(!spStr[19].isEmpty()){
                        Matcher m3 = p3.matcher(spStr[19]);
                        if(!result10 && (!m3.find() || spStr[19].length() > 13)){
                            result10 = true;
                        }
                    }

                    //職業詳細文字数チェック
                    if(!spStr[21].isEmpty()){
                        if(!result11 && spStr[21].length() > 250){
                            result11 = true;
                        }
                    }


                    //既婚・未婚数チェック
                    if(!spStr[22].isEmpty()){
                        if(!(spStr[22].equals("既婚") || spStr[22].equals("未婚"))){
                            result26 = true;
                        }
                    }

                    //子ども数チェック
                    if(!spStr[23].isEmpty()){
                        if(!(spStr[23].equals("あり") || spStr[23].equals("なし"))){
                            result25 = true;
                        }
                    }

                    //身長形式、文字数チェック
                    if(!spStr[24].isEmpty()){
                        Matcher m3 = p3.matcher(spStr[24]);
                        if(!result12 && (!m3.find() || spStr[24].length() > 3)){
                            result12 = true;
                        }
                    }

                    //体重形式、文字数チェック
                    if(!spStr[25].isEmpty()){
                    Matcher m3 = p3.matcher(spStr[25]);
                        if(!result13 && (!m3.find() || spStr[25].length() > 3)){
                            result13 = true;
                        }
                    }

                    //バスト形式、文字数チェック
                    if(!spStr[26].isEmpty()){
                        Matcher m3 = p3.matcher(spStr[26]);
                        if(!result14 && (!m3.find() || spStr[26].length() > 3)){
                            result14 = true;
                        }
                    }

                    //ウエスト形式、文字数チェック
                    if(!spStr[27].isEmpty()){
                        Matcher m3 = p3.matcher(spStr[27]);
                        if(!result15 && (!m3.find() || spStr[27].length() > 3)){
                            result15 = true;
                        }
                    }

                    //ヒップ形式、文字数チェック
                    if(!spStr[28].isEmpty()){
                        Matcher m3 = p3.matcher(spStr[28]);
                        if(!result16 && (!m3.find() || spStr[28].length() > 3)){
                            result16 = true;
                        }
                    }

                    //足のサイズ形式、文字数チェック
                    Pattern p2 = Pattern.compile(v2);
                    if(!spStr[29].isEmpty()){
                        Matcher m2 = p2.matcher(spStr[29]);
                        if(!result17 && (!m2.find() || spStr[29].length() > 4)){
                            result17 = true;
                        }
                    }

                    //出演実績文字数チェック
                    if(!spStr[30].isEmpty()){
                        if(!result18 && spStr[30].length() > 2500){
                            result18 = true;
                        }
                    }else{
                        result18 = true;
                    }

                  //活動経験チェック
                    if(!spStr[31].isEmpty()){
                        String[] checkStr = spStr[31].replaceAll("、", ",").split(",");
                        for(String str : checkStr){
                            if(checkList.indexOf(str) == -1){
                                result31 = true;
                            }
                        }
                    }

                    //自己PR文字数チェック
                    if(!spStr[32].isEmpty()){
                        if(!result19 && spStr[32].length() > 2500){
                            result19 = true;
                        }
                    }else{
                        result19 = true;
                    }

                    //プロダクション名文字数チェック
                    if(!spStr[34].isEmpty()){
                        if(!result20 && spStr[34].length() > 50){
                            result20 = true;
                        }
                    }

                    //メイン画像必須入力チェック
                    if(!result21 && spStr[0].isEmpty()){
                        result21 = true;
                    }

                    //キャスト種別必須入力チェック
                    if(!result22 && spStr[7].isEmpty()){
                        result22 = true;
                    }

                    //プロダクション所属必須入力チェック
                    if(!result23 && (spStr[33].isEmpty() || (!spStr[33].isEmpty() && (!spStr[33].equals("あり") && !spStr[33].equals("なし"))))){
                        result23 = true;
                    }

                    //画像フォルダ名必須入力チェック
                    if(!result24 && spStr[36].isEmpty()){
                        result24 = true;
                    }
                }
            }
        }

        if(result0){
            validateResult.add("キャスト名が空白もしくは、41文字以上です。キャスト名は必須入力かつ40文字以内です。");
        }
        if(result1){
            validateResult.add("メールアドレスが255文字以上です。メールアドレスは254文字以内です。");
        }
        if(result2){
            validateResult.add("ログインパスワードが21文字以上もしくは、8文字未満です。ログインパスワードは8文字以上、20文字以下です。");
        }
        if(result3){
            validateResult.add("姓が21文字以上です。姓は20文字以内です。");
        }
        if(result4){
            validateResult.add("名が21文字以上です。名は20文字以内です。");
        }
        if(result5){
            validateResult.add("セイが21文字以上です。セイは20文字以内です。");
        }
        if(result6){
            validateResult.add("メイが21文字以上です。メイは20文字以内です。");
        }
        if(result7){
            validateResult.add("郵便番号が9文字以上もしくは、形式不正です。郵便番号はハイフンありの8文字です。");
        }
        if(result8){
            validateResult.add("住所が129文字以上です。住所は128文字以内です。");
        }
        if(result9){
            validateResult.add("マンション名・部屋番号が129文字以上です。マンション名・部屋番号は128文字以内です。");
        }
        if(result10){
            validateResult.add("電話番号が14文字以上もしくは、形式不正です。電話番号は半角数字かつ13文字以内です。");
        }
        if(result11){
            validateResult.add("職業詳細が251文字以上です。職業詳細は250文字以内です。");
        }
        if(result12){
            validateResult.add("身長が4桁以上もしくは、形式不正です。身長は半角数字かつ3桁以内です。");
        }
        if(result13){
            validateResult.add("体重が4桁以上もしくは、形式不正です。体重は半角数字かつ3桁以内です。");
        }
        if(result14){
            validateResult.add("バストが4桁以上もしくは、形式不正です。バストは半角数字かつ3桁以内です。");
        }
        if(result15){
            validateResult.add("ウエストが4桁以上もしくは、形式不正です。ウエストは半角数字かつ3桁以内です。");
        }
        if(result16){
            validateResult.add("ヒップが4桁以上もしくは、形式不正です。ヒップは半角数字かつ3桁以内です。");
        }
        if(result17){
            validateResult.add("足のサイズが5文字以上もしくは、形式不正です。足のサイズは半角数字.かつ4文字以内です。");
        }
        if(result18){
            validateResult.add("出演実績が空白もしくは、2501文字以上です。出演実績は必須入力かつ2500文字以内です。");
        }
        if(result19){
            validateResult.add("自己PRが空白もしくは、2501文字以上です。自己PRは必須入力かつ2500文字以内です。");
        }
        if(result20){
            validateResult.add("プロダクション名が51文字以上です。プロダクション名は50文字以内です。");
        }
        if(result21){
            validateResult.add("メイン画像が空白です。メイン画像の項目は必須入力です。");
        }
        if(result22){
            validateResult.add("キャスト種別が空白です。キャスト種別の項目は必須入力です。");
        }
        if(result23){
            validateResult.add("プロダクション所属が空白または形式不正です。プロダクション所属の項目は必須入力かつ入力できるのは「あり」または「なし」です。");
        }
        if(result24){
            validateResult.add("画像フォルダ名が空白です。画像フォルダ名の項目は必須入力です。");
        }
        if(result25){
            validateResult.add("子供が形式不正です。子供の項目に入力できるのは「あり」または「なし」です。");
        }
        if(result26){
            validateResult.add("既婚・未婚が形式不正です。既婚・未婚の項目に入力できるのは「既婚」または「未婚」です。");
        }
        if(result27){
            validateResult.add("性別が形式不正です。性別の項目に入力できるのは「男性」、「女性」、「その他」です。");
        }
        if(result30){
            validateResult.add("生年月日が形式不正です。生年月日の項目に入力できるのは「yyyy-MM-dd」または「yyyy/MM/dd」形式の日付のみです。");
        }
        if(result31){
            validateResult.add("活動経験が形式不正です。活動経験の項目に入力できるのは活動経験リストにある項目のみです。");
        }

        return validateResult;
    }

    public static List<String> validateCsvRewardData(List<String> csvRow) throws IOException{

        //profile_code validation pettern
        String v1 = "^[0-9a-zA-Z]+$";

        //performance_reward validation pettern
        String v2 = "^[0-9a-zA-Z]+$";

        List<String> validateResult = new ArrayList<>();

        boolean result0 = false;
        boolean result1 = false;
        boolean result2 = false;

        for(String row : csvRow){
            String[] spStr = row.split(",");
            if(spStr.length >= 2){
                //判定するパターンを生成
                Pattern p0 = Pattern.compile(v1);
                Matcher m0 = p0.matcher(spStr[0]);
                if(!result0){
                    result0 = !m0.find();
                }

                Pattern p1 = Pattern.compile(v2);
                Matcher m1 = p1.matcher(spStr[1]);
                if(!result1){
                    result1 = !m1.find();
                }

                if(spStr[0].isEmpty() || spStr[1].isEmpty()){
                    result2 = true;
                }

            }else{
                result2 = true;
            }
        }

        if(result0){
            validateResult.add("※プロフィールコードに半角英数字以外の値が含まれています。");
        }
        if(result1){
            validateResult.add("※著名人実績報酬に不正な値が含まれています。");
        }
        if(result2){
            validateResult.add("※空白のデータがあります。必須入力です。");
        }

        return validateResult;
    }


}