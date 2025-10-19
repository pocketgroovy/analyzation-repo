package jp.cloudcasting.bijin.portal.interceptor;

import jp.cloudcasting.bijin.portal.context.Context;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.apache.commons.lang3.time.DateUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * 各レイヤーでロギングを行なうインターセプタ.
 * @see <a href="http://www.slideshare.net/shintanimoto/spring-boot10">spring-boot10</a>
 */
@Component
@Aspect
@Slf4j
public class LoggingInterceptor {
	private static final String[] LAYER = {"* [HTTP]", "** [Controller]", "*** [Service]", "**** [Repository]", "***** [Database]"};

	@Autowired
	Context context;

	private Object outputLog(ProceedingJoinPoint joinPoint, final int programLayer) throws Throwable {
		final boolean needLog = log.isDebugEnabled() || programLayer < 2;
		if (!needLog) {
			return joinPoint.proceed(joinPoint.getArgs());
		}
		long start = System.currentTimeMillis();
		String prefix = LAYER[programLayer] + " " + joinPoint.getSignature().toShortString();
		try {
			log.debug("{} > [Arguments] > {}", prefix, objectToString(joinPoint.getArgs()));
			Object result = joinPoint.proceed(joinPoint.getArgs());
			log.debug("{} < {}[Return] < {}", prefix, getRunTime(start), objectToString(result));
			return result;
		} catch (Throwable throwable) {
			log.debug("{} < {}[Exception] < {}", prefix, getRunTime(start), throwable.getMessage(), throwable);
			throw throwable;
		}
	}

	@Around("execution(public * jp.cloudcasting.bijin..*.*(..)) && bean(*Controller)")
	public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
		return outputLog(joinPoint, 1);
	}

	@Around("execution(public * jp.cloudcasting.bijin..*.*(..)) && bean(*Service)")
	public Object logService(ProceedingJoinPoint joinPoint) throws Throwable {
		return outputLog(joinPoint, 2);
	}

	@Around("execution(public * jp.cloudcasting.bijin.v2..*.*(..)) && bean(*ServiceImpl)")
	public Object logServiceImpl(ProceedingJoinPoint joinPoint) throws Throwable {
		return outputLog(joinPoint, 2);
	}

	@Around("execution(public * jp.cloudcasting.bijin..*.*(..)) && bean(*Repository)")
	public Object logRepository(ProceedingJoinPoint joinPoint) throws Throwable {
		return outputLog(joinPoint, 3);
	}

	private static String objectToString(Object obj) {
		if (obj == null) {
			return "null";
		}
		if (obj instanceof byte[]) {
			return "<byte array, length = " + ((byte[]) obj).length + ">";
		}
		if (obj instanceof ResponseEntity<?>) {
			ResponseEntity<?> res = (ResponseEntity<?>) obj;
			Object body = res.getBody();
			if (body instanceof byte[]) {
				String logBody = "<byte array, length = " + ((byte[]) body).length + ">";
				return ToStringBuilder.reflectionToString(
						new ResponseEntity<>(logBody, res.getHeaders(), res.getStatusCode()),
						ToStringStyle.SHORT_PREFIX_STYLE
				);
			}
		}
		return ToStringBuilder.reflectionToString(obj, ToStringStyle.SHORT_PREFIX_STYLE);
	}

	private static String getRunTime(long start) {
		long runTime = System.currentTimeMillis() - start;
		return "[RunTime = " + formatTime(runTime) + "]";
	}

	static String formatTime(long milliseconds) {
		long ms = milliseconds;
		long days = ms / DateUtils.MILLIS_PER_DAY;
		ms = ms - (days * DateUtils.MILLIS_PER_DAY);
		long hours = ms / DateUtils.MILLIS_PER_HOUR;
		ms = ms - (hours * DateUtils.MILLIS_PER_HOUR);
		long minutes = ms / DateUtils.MILLIS_PER_MINUTE;
		ms = ms - (minutes * DateUtils.MILLIS_PER_MINUTE);
		long seconds = ms / DateUtils.MILLIS_PER_SECOND;
		ms = ms - (seconds * DateUtils.MILLIS_PER_SECOND);

		String str = "";
		if (days > 0) {
			str += days + "d ";
		}
		if (!str.isEmpty() || hours > 0) {
			str += hours + "h ";
		}
		if (!str.isEmpty() || minutes > 0) {
			str += minutes + "m ";
		}
		if (!str.isEmpty() || seconds > 0) {
			str += seconds + "s ";
		}
		str += ms + "ms";
		return str;
	}
}
