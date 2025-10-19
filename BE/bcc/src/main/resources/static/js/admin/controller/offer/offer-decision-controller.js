(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferDecisionController',
		['$modalInstance', 'errorHandler', 'offer', '$scope', '$modal', 'prefectureValue', 'subscriberStatus', 'offerResource', 'bootstrapModal', '$window', 'urlSmallService',
		function($modalInstance, errorHandler, offer, $scope, $modal, prefectureValue, subscriberStatus, offerResource, bootstrapModal, $window, urlSmallService) {
			var ctrl = this;

			console.log(offer.offer);

			// subscriber-list-controllerから受け渡し
			ctrl.offer = offer.offer;

			// js/client/value/配下のJSから取得
			ctrl.prefecture = prefectureValue;

			ctrl.offerStatus = {
				   8 : "合格",
				   7 : "検討中",
				   2 : "不合格"
				};

			ctrl.confirmMessage = "合格に設定します。よろしいですか？" //初期設定（changeしなかった場合）
			ctrl.change = function(){
				if(ctrl.offer.subscriberStatus == 8){
					ctrl.confirmMessage = "合格に設定します。よろしいですか？"
				}else{
					ctrl.confirmMessage = ctrl.offerStatus[ctrl.offer.subscriberStatus] + "に設定します。よろしいですか？"
				}
			}

			// 保存
			ctrl.save = function() {
				ctrl.offer.subscriberStatus = parseInt(ctrl.offer.subscriberStatus, 10);
				offerResource.updateStatusDecision({id: ctrl.offer.id, status:ctrl.offer.subscriberStatus}, function (data) {
					bootstrapModal.alert('ステータスを登録しました').result.then(function () {
						if(!offer.noReload){
							$window.location.reload();
							console.log('success!');
						}else{
							$modalInstance.close();
							console.log('faild...');
						}
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			};

			// キャンセル
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }

			// 閉じる
			ctrl.close = function () {
				$modalInstance.close();
			}
		}
	]);
})();