/**
 * @author Meguro
 */
(function(){
	'use strict';

	let app = angular.module('BijinApp');
	app.service('commonUtilityService', function() {

		/**
		 * 指定Object中の指定elementの個数を出力
		 *
		 * @param object
		 * @param element
		 * @returns {number}
		 */
		this.countElementInObject = function(object, element) {

			let count = 0;
			Object.keys(object).forEach(function(key) {
				if (object[key] === element) {
					count++;
				}
			});

			return count;
		}


	});
})();