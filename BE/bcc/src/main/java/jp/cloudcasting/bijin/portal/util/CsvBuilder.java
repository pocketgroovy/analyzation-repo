package jp.cloudcasting.bijin.portal.util;

import java.util.Date;
import java.text.SimpleDateFormat;

public class CsvBuilder {
	// 区切り文字
	private static final String DELIMITER = ",";
	// 改行コード
	private static final String LINE_SEPARATOR = "\n";
	// 引用符
	private static final String STRING_QUOTE = "\"";

	// テキスト全体
	private final StringBuilder textBuilder = new StringBuilder();
	// テキスト行
	private StringBuilder lineBuilder = new StringBuilder();

	/**
	 * 文字列追加
	 * @param str
	 */
	public void append(String str) {
		if (str != null) {
			appendField(STRING_QUOTE + escape(str) + STRING_QUOTE);
		} else {
			appendField(STRING_QUOTE + STRING_QUOTE);
		}
	}

	/**
	 * 数値追加
	 * @param num
	 */
	public void append(Number num) {
		if (num != null) {
			appendField(num.toString());
		} else {
			appendField("");
		}
	}

	/**
	 * Boolean追加
	 * @param flg
	 */
	public void append(Boolean flg) {
		appendField(String.valueOf(flg));
	}
	
	/**
	 * 日付追加
	 * @param fmt
	 * @param dt
	 */
	public void append(String fmt, Date dt) {
		if (dt != null) {
			appendField(STRING_QUOTE + new SimpleDateFormat(fmt).format(dt) + STRING_QUOTE);
		} else {
			appendField("");
		}
	}
	
	/**
	 * 改行
	 */
	public void nextLine() {
		textBuilder.append(lineBuilder.toString());
		textBuilder.append(LINE_SEPARATOR);
		lineBuilder = new StringBuilder();
	}

	/**
	 * CSV文字列組み立て
	 * @return CSV文字列
	 */
	public String build() {
		if (lineBuilder.length() > 0) {
			textBuilder.append(lineBuilder.toString());
		}
		return textBuilder.toString();
	}

	/**
	 * 区切り文字を付加しつつ項目追加
	 */
	private void appendField(String str) {
		if (lineBuilder.length() > 0) {
			lineBuilder.append(DELIMITER);
		}
		lineBuilder.append(str);
	}

	/**
	 * 文字列に引用符を含んでいたらエスケープ。
	 */
	private String escape(String str) {
		return str.replace(STRING_QUOTE, STRING_QUOTE + STRING_QUOTE);
	}
}