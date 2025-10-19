(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.service('costUtilService', function() {
		
		/**
		 * commition feeの算出
		 * 算出方法が変更される可能性があるためservice化
		 */
		this.calcSystemCost = function(appearanceFee) {

			var systemCost = 10000;
			if (appearanceFee != 'undefined' && appearanceFee != null) {
				if (appearanceFee >= 100000) {
					systemCost = Math.floor(appearanceFee * 0.1);
				}
			}

			return systemCost;
		}


    });
})();