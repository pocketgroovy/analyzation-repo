(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('messageUrlService', function() {
		this.replaceURLs = function replaceURLs(message) {
			if (!message) {
				return "";
			}

			let urlRegex = /(((https?:\/\/)|(http\.))[^\s]+)/g;
			return message.replace(urlRegex, function (url) {
				if (url.includes('[/link]')) {
					return url;
				}
				return '[link]' + url + '[/link]';
			});
		}
	});
})();