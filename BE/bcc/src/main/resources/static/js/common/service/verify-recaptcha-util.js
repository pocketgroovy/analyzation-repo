(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('recaptchaUtilService', function($http) {
		this.executeRecaptcha = async function(callback) {
			await grecaptcha.execute(recaptchaSiteKey, { action: 'submit' }).then(function(token) {
				var data = {
					token: token,
				};
				var url = '/api/verify-recaptcha';
				var xsrfToken = getCookieValue('XSRF-TOKEN');
				fetch(url, {
					method: 'POST',
					headers: {
						'Content-Type': 'application/json',
						'X-XSRF-TOKEN': xsrfToken
					},
					body: JSON.stringify(data)
				})
					.then(function(response) {
						if (response.ok) {
							return true;
						} else {
							false;
						}
					})
					.then(function(connect) {
					// Gọi callback function với kết quả từ API
					callback(connect);
				})
					.catch(function(error) {
						console.error(error); // Xử lý lỗi xác minh
					});
			});
		};
		function getCookieValue(name) {
			var cookieName = encodeURIComponent(name) + '=';
			var cookieArray = document.cookie.split(';');

			for (var i = 0; i < cookieArray.length; i++) {
				var cookie = cookieArray[i];
				while (cookie.charAt(0) === ' ') {
					cookie = cookie.substring(1);
				}
				if (cookie.indexOf(cookieName) === 0) {
					return decodeURIComponent(cookie.substring(cookieName.length));
				}
			}
			return '';
		}

	});
})();