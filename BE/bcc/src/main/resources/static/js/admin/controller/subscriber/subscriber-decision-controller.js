(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('SubscriberDecisionController',
		['$modalInstance', 'errorHandler', 'subscriber', '$scope', '$modal', 'prefectureValue', 'subscriberStatus', 'subscriberResource', 'bootstrapModal', '$window', 'urlSmallService',
		function($modalInstance, errorHandler, subscriber, $scope, $modal, prefectureValue, subscriberStatus, subscriberResource, bootstrapModal, $window, urlSmallService) {
			var ctrl = this;

			console.log(subscriber.subscriber);

			// subscriber-list-controllerから受け渡し
			ctrl.subscriber = subscriber.subscriber;

			// js/client/value/配下のJSから取得
			ctrl.prefecture = prefectureValue;

			ctrl.subscriberStatus = {
				   2 : "合格",
				   3 : "検討中",
				   4 : "不合格"
				};

			ctrl.confirmMessage = "合格に設定します。よろしいですか？" //初期設定（changeしなかった場合）
			ctrl.change = function(){
				if(ctrl.subscriber.subscriberStatus == 2){
					ctrl.confirmMessage = "合格に設定します。よろしいですか？"
				}else{
					ctrl.confirmMessage = ctrl.subscriberStatus[ctrl.subscriber.subscriberStatus] + "に設定します。よろしいですか？"
				}
			}

			// 保存
			ctrl.save = function() {
				ctrl.subscriber.subscriberStatus = parseInt(ctrl.subscriber.subscriberStatus, 10);
				subscriberResource.save(ctrl.subscriber, function (data) {
					bootstrapModal.alert('ステータスを登録しました').result.then(function () {
						if(!subscriber.noReload){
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

			// 閉じる
			ctrl.close = function () {
				$modalInstance.close();
			}

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }
		}
	]);
})();