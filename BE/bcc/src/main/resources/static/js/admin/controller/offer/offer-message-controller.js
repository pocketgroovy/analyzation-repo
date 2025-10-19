(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('offerMessageHistory',
        ['$scope', '$modalInstance', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'message', 'offerMessageResource', '$modal', 'messageReplaceValue',
        function($scope, $modalInstance, errorHandler, $timeout, bootstrapModal, $window, message, offerMessageResource, $modal, messageReplaceValue) {
            var ctrl = this;

            ctrl.messageList = message;
            ctrl.messageReplaceValue = messageReplaceValue;

            // 詳細を取得
            var messageDetail = offerMessageResource.query({id: ctrl.messageList.id});
            ctrl.messageDetail = messageDetail;

            // 投稿ボタン
            ctrl.responce = function() {
                ctrl.responceFlag = true;
            }
            ctrl.responceCansel = function() {
                ctrl.responceFlag = false;
            }

            // 送信
            ctrl.send = function() {
				ctrl.messageSendData = {
					offerId : ctrl.messageList.id,
					message : ctrl.message
				}
				offerMessageResource.save(ctrl.messageSendData, function (data) {
					bootstrapModal.alert('メッセージが送信されました').result.then(function () {
						ctrl.messageSendData['senderType'] = 0;
						ctrl.messageSendData['senderDatetime'] = new Date();
						ctrl.messageDetail.unshift(ctrl.messageSendData);
						ctrl.messageSendData = null;
						ctrl.message = null;
					});
				}, function (err) {
					errorHandler.handle(err);
				});
            };

            // キャンセル
            ctrl.close = function () {
                $modalInstance.dismiss();
            }

        }
    ]);
})();