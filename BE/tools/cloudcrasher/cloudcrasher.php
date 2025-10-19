<?php
date_default_timezone_set('Asia/Tokyo');

class Cloudcrasher {
	private $address = null;
	private $postLoginHeaders = null;

	function __construct($address) {
		$this->address = $address;
		$this->writeToLog('*** Initialized.' . "\n", false);
	}

	function __destruct () {
		$this->writeToLog('*** All finished.' . "\n\n", false);
	}

	public function login($type, $email, $password) {
		$this->writeToLog('****** Logging in as [' . $type . '] with [' . $email . '] / [' . $password . '] ...' . "\n", false);
		$loginPageExchange = $this->sendRequest($type . '/login-form');

		$loginData = [
			'email' => $email,
			'password' => $password,
			'_csrf' => $this->extractCsrfToken($loginPageExchange['response']['body'])
		];
		$xsrfTokenCookie = $this->getCookie('XSRF-TOKEN', $loginPageExchange['response']['headers']);
		$sessionCookie = $this->getCookie('SESSION', $loginPageExchange['response']['headers']);
		$this->postLoginHeaders = "Host: " . $this->address . "\r\n" . 
			"Origin: https://" . $this->address . "\r\n";
		$loginHeaders = "Content-type: application/x-www-form-urlencoded\r\n" . $this->postLoginHeaders . "Cookie: " . $sessionCookie . "; " . $xsrfTokenCookie . "\r\n";

		$loginExchange = $this->sendRequest($type . '/login', 'POST', $loginHeaders, $loginData);

		$sessionCookie = $this->getCookie('SESSION', $loginExchange['response']['headers']);
		$this->postLoginHeaders .= "Cookie: " . $sessionCookie . "; " . $xsrfTokenCookie . "\r\n";
		$this->writeToLog('****** Login completed.' . "\n", false);
	}

	public function executeLoadTest($relativeUrl, $contentType, $method = 'GET', $data = null, $loopCount = 1, $maxLength = null) {
		$this->writeToLog('****** Executing load test, ' . $loopCount . ' times ...' . "\n", false);
		$requestHeaders = "Content-type: " . $contentType . "\r\n" . $this->postLoginHeaders;
		$context = $this->createContext($method, $requestHeaders, $data);

		for ($i = 0; $i < $loopCount; $i++) {
			$this->writeToLog(($i+1) . ': ');
			$exchange = $this->sendRequestWithContext($relativeUrl, $context, $maxLength);
		}

		$this->writeToLog('****** Load test finished.' . "\n", false);
	}

	private function createContext($method = 'GET', $requestHeaders = null, $data = null) {
		$options = [
			'http' => [
				'method' => $method
			]
		];

		if ($requestHeaders !== null) {
			$options['http']['header'] = $requestHeaders;
		}

		if ($data !== null) {
			$options['http']['content'] = http_build_query($data);
		}

		$context = stream_context_create($options);

		return $context;
	}

	private function sendRequest($relativeUrl, $method = 'GET', $requestHeaders = null, $data = null) {
		$context = $this->createContext($method, $requestHeaders, $data);
		return $this->sendRequestWithContext($relativeUrl, $context);
	}

	private function sendRequestWithContext($relativeUrl, $context, $maxLength = null) {
		$url = 'https://' . $this->address . '/' . $relativeUrl;
		$responseBody = $maxLength == null ? file_get_contents($url, false, $context) : file_get_contents($url, false, $context, 0, $maxLength);
		$exchange = [
			'request' => [
				'url' => $url
			],
			'response' => [
				'headers' => $http_response_header,
				'body' => $responseBody
			]
		];

		$logEntry = $exchange['request']['url'] . ': ' . $exchange['response']['headers'][0] . "\n";
		$this->writeToLog($logEntry);

		return $exchange;
	}

	private function extractCsrfToken($body) {
		return explode('"', explode('<input type="hidden" name="_csrf" value="', $body)[1])[0];
	}

	private function getCookie($name, $headers) {
		foreach ($headers as $header) {
			if (strpos($header, $name) !== false) {
				$cookie = explode('Set-Cookie: ', explode(';', $header)[0])[1];
				return $cookie;
			}
		}

		return null;
	}

	private function writeToLog($text, $timestamp = true) {
		if ($timestamp) {
			$now = date('Y-m-d H:i:s');
			$text = '[' . $now . '] ' . $text;
		}

		file_put_contents('cloudcrasher.log', $text, FILE_APPEND);
		echo $text;
	}
}
