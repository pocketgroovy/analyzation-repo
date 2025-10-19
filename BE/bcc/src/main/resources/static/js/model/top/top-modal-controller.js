(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('TopModalController',["$scope", "$http", "$window", '$timeout', '$modalInstance', '$modal', 'prefectureValue', 'castOfferTypeValueResource', 'auth', 'offer',
		function($scope, $http, $window, $timeout, $modalInstance, $modal, prefectureValue, castOfferTypeValueResource, auth, offer){
			var ctrl = this;
			ctrl.prefectureValue = prefectureValue;

			// hblab add 01/04/2021
			var offerTypeValue = {};
			castOfferTypeValueResource.query({}, function (response) {
				for(var i = 0 ; i < response.length ; i++){
					offerTypeValue[response[i].value] = response[i].tagName;
				}
			});
			// end hblab add 01/04/2021

			ctrl.offerTypeValue = offerTypeValue;
			ctrl.auth = auth;
			ctrl.offer = offer;

			// 稼働都道府県表示
			ctrl.getWorkPrefectures = function(workPrefectureId) {
				var prefectureList = workPrefectureId.split(',');
				var prefectures = "";
				var count = 0;
				for (var i = 0; i < prefectureList.length; i++) {
					if (prefectureList[i] == 1) {
						if (count == 0) {
							prefectures = prefectures + prefectureValue[i + 1];
						} else {
							prefectures = prefectures + "、" + prefectureValue[i + 1];
						}
						count += 1;
					}
				}
				if (count == 47) {
					return "全国";
				} else {
					return prefectures;
				}
			}

			/**
			 * 詳細画面(指名オファー)
			 */
			ctrl.openOfferDetail = function(offerId) {
				$window.location.pathname = '/cast/offer/' + offerId;
			}

            var newoptionPopup = localStorage.getItem(ctrl.auth.profileCode);

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();

			}
	}]);
})();
