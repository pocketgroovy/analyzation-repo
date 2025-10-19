(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferReplyModalController', ['$modalInstance', '$timeout', '$window', '$modal', 'errorHandler', 'offerListResource', 'offer', 'status',
		function($modalInstance, $timeout, $window, $modal, errorHandler, offerListResource, offer, status) {
			var ctrl = this;
			ctrl.offer = offer;
			ctrl.status = status;

			ctrl.text;
			if (status == 7) {
				ctrl.text = "オファーを保留にします。\nメッセージで保留にした理由を送ってください。\n質問等あれば早めに確認をお願いします。\n\nまた、このオファーを受けるには\n再度「受ける」を選択してください。";
			} else if (status == 8) {
				ctrl.text = "最終選考がある場合もございます。\n確定するまでは日程の確保をお願いします。\nクライアントよりメッセージが届きましたら\n早めに返信してください。";
			} else if (status == 2 || status == 3) {
				ctrl.text = "このオファーを断ります。\n日程調整や交渉事項がある場合は「保留して確認」を\n選択してメッセージを送りましょう。";
			}

			ctrl.changeStatus = function() {
				offerListResource.updateStatus({id: offer.id, status: status}, function (data) {
					ctrl.openModal();
				}, function (err) {
					errorHandler.castUiHandle(err);
					console.log(err);
				});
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
							return angular.copy("ステータスの更新");
						},
						text : function() {
							return angular.copy("ステータスを更新しました。");
						},
						button : function() {
							return angular.copy('閉じる');
						},
						isLogin : function() {
							return angular.copy(false);
						},
						isReload : function() {
							return angular.copy(true);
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