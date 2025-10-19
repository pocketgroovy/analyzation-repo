package jp.cloudcasting.bijin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * BCC メインクラス
 */
@SpringBootApplication
@EnableScheduling
public class BCCMain {
	public static void main( String[] args ) {
		SpringApplication.run(BCCMain.class, args);
	}
}