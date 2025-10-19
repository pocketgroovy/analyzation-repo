package jp.cloudcasting.bijin.portal.util;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.Test;

public class BigIntObfuscatorTest {
	public static long minNumber = 0;
	public static long reasonableNumber = 273; 
	public static long maxNumber = Long.MAX_VALUE;//9223372036854775807
	public static String minObfuscated = "EFUDQ5TRLBAIO2K9M6NZ";
	public static String reasonableObfuscated = "UDQ5TRLBAIO2K9M6N8GW";
	public static String maxObfuscated = "NH88WWG8ZW3S7YGG7SZG";

	@Test
	public void 難読化できること() {
		final String minActual = BigIntObfuscator.obfuscate(minNumber);
		assertThat(minActual, is(equalTo(minObfuscated)));

		final String reasonableActual = BigIntObfuscator.obfuscate(reasonableNumber);
		assertThat(reasonableActual, is(equalTo(reasonableObfuscated)));

		final String maxActual = BigIntObfuscator.obfuscate(maxNumber);
		assertThat(maxActual, is(equalTo(maxObfuscated)));
	}

	public void 簡易化できること() {
		final long minActual = BigIntObfuscator.deobfuscate(minObfuscated);
		assertThat(minActual, is(equalTo(minNumber)));

		final long reasonableActual = BigIntObfuscator.deobfuscate(reasonableObfuscated);
		assertThat(reasonableActual, is(equalTo(reasonableNumber)));

		final long maxActual = BigIntObfuscator.deobfuscate(maxObfuscated);
		assertThat(maxActual, is(equalTo(maxNumber)));
	}
}
