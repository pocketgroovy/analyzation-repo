package jp.cloudcasting.bijin.portal.util;

//責任範囲：8バイトの数値（MySQLのUNSIGNED BIGINTや符号無化されたlong）の難読化
public class BigIntObfuscator {
	private final static short MAX_LENGTH = 20;
	private final static String PAD_CHARACTERS = "JEFUDQ5TRLBAIO2K9M6N";
	private final static String UNUSED_CHARACTERS = "CPV014";
	private final static String ZERO_TO_NINE_TARGET_CHARACTERS = "ZX8WY73GSH";

	public static String obfuscate (final long number) {
		if (number < 0) {
			throw new IllegalArgumentException("Obfuscation number out of range(negative).");
		}

		final String numberAsString = String.valueOf(number);
		String obfuscated = "";

		for (int i = 0; i < numberAsString.length() ; i++) {
			final int nextNumber = Character.getNumericValue(numberAsString.charAt(i));
			obfuscated += ZERO_TO_NINE_TARGET_CHARACTERS.charAt(nextNumber);
		}

		String padding = PAD_CHARACTERS.substring(obfuscated.length());
		obfuscated = padding + obfuscated;

		return obfuscated;
	}

	public static Long deobfuscate (final String obfuscatedString) {
		if(obfuscatedString != null){
		String numberAsString = "";

		for (int i = 0; i < obfuscatedString.length() ; i++) {
			String nextCharacter = Character.toString(obfuscatedString.charAt(i));

			if (ZERO_TO_NINE_TARGET_CHARACTERS.contains(nextCharacter)) {
				String nextNumeral = Integer.toString(ZERO_TO_NINE_TARGET_CHARACTERS.indexOf(nextCharacter));
				numberAsString += nextNumeral;
			} else if (PAD_CHARACTERS.contains(nextCharacter)) {
				//パッディング = 何もない為、何もしない
			} else {
				throw new IllegalArgumentException("Deobfuscation of invalid string attempted.");
			}
		}

		long number = Long.parseLong(numberAsString, 10);

		return number;
		}else{
			return null;
		}
	}
	
	//一覧取得用
	public static Long listDeobfuscate (final String obfuscatedString) {
		if(obfuscatedString != null){
			String numberAsString = "";

			for (int i = 0; i < obfuscatedString.length() ; i++) {
				String nextCharacter = Character.toString(obfuscatedString.charAt(i));

				if (ZERO_TO_NINE_TARGET_CHARACTERS.contains(nextCharacter)) {
					String nextNumeral = Integer.toString(ZERO_TO_NINE_TARGET_CHARACTERS.indexOf(nextCharacter));
					numberAsString += nextNumeral;
				} else if (PAD_CHARACTERS.contains(nextCharacter)) {
					//パッディング = 何もない為、何もしない
				} else {
					return 0L;
				}
			}
			long number = Long.parseLong(numberAsString, 10);

			return number;
		}else{
			return null;
		}
	}
	
	// 案件ID用難読化
	public static String obfuscateForJobId (final long number, final byte jobType) {
		String obfuscated = obfuscate(number);
		if (jobType == 0) {
			// 募集の場合、先頭２文字を「JB」に変換
			obfuscated = "JB" + obfuscated.substring(2);
		} else if (jobType == 1) {
			// 指名の場合、先頭２文字を「OF」に変換
			obfuscated = "OF" + obfuscated.substring(2);
		}
		return obfuscated;
	}
}
