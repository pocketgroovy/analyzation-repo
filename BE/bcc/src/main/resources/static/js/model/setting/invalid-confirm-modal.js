(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('InvalidConfirmModalController', ['$modalInstance', '$timeout', '$window', '$modal', 'invalidResource', 'errorHandler', 'auth',
		function($modalInstance, $timeout, $window, $modal, invalidResource, errorHandler, auth) {
			var ctrl = this;
			ctrl.auth = auth;

			// 退会処理
			ctrl.invalid = function () {
				console.log("update前");
				invalidResource.update({id: ctrl.auth.userId}, function (data) {
					console.log(data);
					ctrl.openModal();
				}, function (err) {
					console.log("エラー");
					errorHandler.castUiHandle(err);
					console.log(err);
				});
				console.log("update後");
			}

			// モーダル
			ctrl.openModal = function () {
				$modalInstance.dismiss();
				$modal.open({
					templateUrl: 'cast_modal',
					controller: 'CastModalController as ctrl',
					size: 'lg',
					resolve: {
						title: function() {
							return angular.copy('CLOUDCASTINGを退会しました');
						},
						text : function() {
							return angular.copy('ご利用ありがとうございました。\nまたのご利用を心よりお待ちしております。');
						},
						button : function() {
							return angular.copy('閉じる');
						},
						isLogin : function() {
							return angular.copy(true);
						},
						isReload : function() {
							return angular.copy(false);
						},
						sysId : function (){
							return angular.copy(null)
						}
					}
				});
			};

			// 閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
		}
	]);
})();