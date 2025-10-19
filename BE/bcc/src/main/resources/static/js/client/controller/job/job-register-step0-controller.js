(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobRegisterStep0Controller',
		['$scope', '$window', 
		function($scope, $window) {
			var ctrl = this;
			
			/**
			 * 募集オファーを作成
			 */
			ctrl.removeJob = function(flag) {
				$window.location.href = '/client/recruitment/';
			}
			
			/**
			 * 指名するキャストを探す
			 */
			ctrl.removeOffer = function(flag) {
				$window.location.href = '/client/cast/search';
			}
			

        }
    ])
})();