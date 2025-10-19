(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OrganizerCreateController',['$scope', 'errorHandler', '$modal', '$modalInstance', 'bootstrapModal', 'addOraganizer', 'prefectureValue', 'organizerResource', '$q', '$window',
		function($scope, errorHandler, $modal, $modalInstance, bootstrapModal, addOraganizer, prefectureValue, organizerResource, $q, $window) {
			var ctrl = this;

			// 都道府県の一覧データを取得
			ctrl.prefectureValue = prefectureValue;
			// 都道府県から 全国を削除
			delete ctrl.prefectureValue[0];


            // 保存
            ctrl.save = function() {
                organizerResource.cleate(ctrl.organizer, function (data) {
                    bootstrapModal.alert('オーガナイザーが登録されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

			// キャンセル
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

			ctrl.checkEmail = function (email) {
				if (email) {
					organizerResource.validateEmail({email: email}, function (data) {
						ctrl.emailExists = data.data;
					}, function (err) {
						errorHandler.handle(err);
						console.log(err);
					});
				} else {
					ctrl.emailExists = false;
				}
			};
		}
	]);
})();