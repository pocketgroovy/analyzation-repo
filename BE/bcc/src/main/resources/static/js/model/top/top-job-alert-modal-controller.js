(function () {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('TopJobAlertModalController', ["$scope", "$http", "$window", '$timeout', '$modalInstance', '$modal', 'job', 'offerTypeValue', 'prefectureValue',
		function ($scope, $http, $window, $timeout, $modalInstance, $modal, job, offerTypeValue, prefectureValue) {
			var ctrl = this;
			ctrl.job = job;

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

			// メッセージ
			ctrl.message = function () {
				if (ctrl.job.jobType == 0) {
					$window.location.pathname = '/cast/message/job/' + ctrl.job.subscriberId;
				} else {
					$window.location.pathname = '/cast/message/offer/' + ctrl.job.offerId;
				}
			}

			// お仕事詳細
			ctrl.offerDeatil = function () {
				if (ctrl.job.jobType == 0) {
					$window.location.pathname = '/cast/history/job/' + ctrl.job.jobToken;
				} else if (ctrl.job.jobType == 1) {
					$window.location.pathname = '/cast/history/offer/' + ctrl.job.offerToken;
				}
			}

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

		}]);
})();
