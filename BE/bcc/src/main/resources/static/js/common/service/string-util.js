(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.service('stringUtil', function() {
		
		var cand = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
		
		// ランダムな文字列を取得
		this.generateRandomString = function(length = 8) {
			var generated = '';
			for (var i = 0; i < length; i++) {
				generated += cand[Math.floor(Math.random() * cand.length)];
			}
			console.log(generated);
			return generated;
		}
	});
})();