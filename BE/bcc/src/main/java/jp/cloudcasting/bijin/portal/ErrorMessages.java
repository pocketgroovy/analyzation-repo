package jp.cloudcasting.bijin.portal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.validation.FieldError;

public final class ErrorMessages {
    private static final String IS_INVALID_MESSAGE = "の値が不正です";
    private static final String VALIDATION_MESSAGE = "登録内容が不正です。入力した情報をご確認ください。";
    private static final String PASSWORD_CHARACTER_LIMIT_MESSAGE = "パスワードは 8文字以上 で入力してください";
    private static final String PASSWORD_ILLEGAL_CHARACTERS_MESSAGE = "パスワードは 半角英数-_のみ で入力してください";
    private static final Map<String, String> PATTERN_FIELD_DISPLAY_NAMES = Collections.unmodifiableMap(new LinkedHashMap<String, String>() {
        {
            put("email", "メールアドレス");
            put("url", "サイトURL");
            put("tel", "電話番号");
            put("fax", "FAX番号");
            put("zip", "郵便番号");
        }
    });

    public static final String MAIL_ALREADY_REGISTERED_MESSAGE = "すでに登録されているメールアドレスです。別のアドレスをご入力ください。";
    public static final String MAIL_ALREADY_REGISTERED_MESSAGE2 = "すでに登録されているメールアドレスです。同じアドレスでの新規登録はできません。別のアドレスをご入力ください。";
    public static final String MAIL_NOTFOUND_MESSAGE = "メールアドレスの登録が確認できないためメールの再送ができません。「キャスト新規登録」よりご登録ください。";

    private ErrorMessages () {}

    public static List<String> getErrorMessagesFromFieldErrors(List<FieldError> fieldErrors) {
        final List<String> errorMessages = new ArrayList<>();

        if (fieldErrors.size() > 0) {
            errorMessages.add(VALIDATION_MESSAGE);
        }

        for(FieldError fieldError : fieldErrors) {
            final String fieldName = fieldError.getField().toLowerCase();

            if (fieldName.equals("password")) {
                if (errorMessages.contains(PASSWORD_CHARACTER_LIMIT_MESSAGE) == false) {
                    errorMessages.add(PASSWORD_CHARACTER_LIMIT_MESSAGE);
                    errorMessages.add(PASSWORD_ILLEGAL_CHARACTERS_MESSAGE);
                }
            } else if (PATTERN_FIELD_DISPLAY_NAMES.containsKey(fieldName)) {
                final String errorMessage = PATTERN_FIELD_DISPLAY_NAMES.get(fieldName) + IS_INVALID_MESSAGE;

                if (errorMessages.contains(errorMessage) == false) {
                    errorMessages.add(errorMessage);
                }
            }
        }

        return errorMessages;
    }    
}
