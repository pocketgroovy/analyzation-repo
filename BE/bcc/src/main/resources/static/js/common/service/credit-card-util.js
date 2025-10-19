(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.service('creditCardUtilService', function() {

		// クレカブランド判定の正規表現
		var visa = /^4[0-9]{12}(?:[0-9]{3})?$/;
		var master = /^5[1-5][0-9]{14}$/;
		var amex = /^3[47][0-9]{13}$/;
		var diners = /^3(?:0[0-5]|[68][0-9])[0-9]{11}$/;
		var jcb = /^(?:2131|1800|35\d{3})\d{11}$/;

		/**
		 * クレジットカードのブランド特定
		 * ISO/IEC 7812の発行者識別番号に基づいたチェック
		 */
		this.checkCreditCardBrand = function(number) {
			if (visa.test(number)) {
				return 'VISA';
			} else if (master.test(number)) {
				return 'MasterCard';
			} else if (amex.test(number)) {
				return 'AMEX';
			} else if (diners.test(number)) {
				return 'DinersClub';
			} else if (jcb.test(number)) {
				return 'JCB';
			} else {
				return 'その他';
			}
		}

    });
})();