(function () {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('TopEpJobModalController', ["$scope", "$http", "$window", '$timeout', '$modalInstance', '$modal', 'job', 'castOfferTypeValueResource', 'prefectureValue',
		function ($scope, $http, $window, $timeout, $modalInstance, $modal, job, castOfferTypeValueResource, prefectureValue) {
			var ctrl = this;
			ctrl.job = job;

			// hblab add 01/04/2021
			var offerTypeValue = {};
			castOfferTypeValueResource.query({}, function (response) {
				for(var i = 0 ; i < response.length ; i++){
					offerTypeValue[response[i].value] = response[i].tagName;
				}
			});
			// end hblab add 01/04/2021
			ctrl.offerTypeValue = offerTypeValue;

			// 稼働都道府県表示
			ctrl.getWorkPrefectures = function (workPrefectureId) {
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

			// お仕事詳細
			ctrl.offerDeatil = function () {

				localStorage.setItem(ctrl.job.jobToken, 'off');
                  				
				$window.location.pathname = '/cast/job/' + ctrl.job.jobToken;

			}

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

		}]);
})();
