(function () {
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobMultipleMessageEditController',
		['$scope', '$modalInstance', 'job', 'selectedSubscribers', '$modal', '$window', 'errorHandler', 'bootstrapModal', 'jobSubscriberSendAllMessage', 'messageReplaceValue', 'editAdminMessageTemplateService', 'receiver', 'messageUrlService',
			function ($scope, $modalInstance, job, selectedSubscribers, $modal, $window, errorHandler, bootstrapModal, jobSubscriberSendAllMessage, messageReplaceValue, editAdminMessageTemplateService, receiver, messageUrlService) {
				var ctrl = this;

				//初期化
				ctrl.init = function () {
					//job-detail-controllerから受け渡し
					ctrl.job = job;
					ctrl.selectedSubscribers = selectedSubscribers;
					ctrl.messageReplaceValue = messageReplaceValue;
				}

				ctrl.receiver = receiver;

				//【UIリニューアル】選択中キャスト削除
				ctrl.removeSelect = function (id) {
					var subscriberArea = document.getElementById('subscriber_' + id);
					var subscriberElem = angular.element(subscriberArea);
					for (var i = 0; i < ctrl.selectedSubscribers.length; i++) {
						if (ctrl.selectedSubscribers[i].id == id) {
							ctrl.selectedSubscribers.splice(i, 1);
							subscriberElem.remove();
						}
					}
				}

				//【UIリニューアル】定型文タイトル取得
				ctrl.templateType = editAdminMessageTemplateService.templateType;

				//【UIリニューアル】定型文取得
				ctrl.templateSelect = function () {
					var template = editAdminMessageTemplateService.getMessageTemplate(ctrl.job.templateType, ctrl.job.jobName, null);
					ctrl.allSendMessage = template;
				}

				// 一括メッセージ送信
				ctrl.sendMessage = function (jobType) {
					// replace url with link tag
					ctrl.allSendMessage = messageUrlService.replaceURLs(ctrl.allSendMessage);
					ctrl.sendSubscribers = [];
					for (var i = 0; i < ctrl.selectedSubscribers.length; i++) {
						ctrl.sendSubscribers.push(ctrl.selectedSubscribers[i].id);
					}
					if (ctrl.allSendMessage != null && ctrl.sendSubscribers.length > 0) {
						jobSubscriberSendAllMessage.save({
							id: ctrl.job.id,
							clientId: ctrl.job.clientId,
							jobType: ctrl.job.jobType,
							subscriberIds: ctrl.sendSubscribers,
							message: ctrl.allSendMessage,
							receiverType: ctrl.receiver // 2 is subscriber type id and 1 is client type id
						},
						function (data) {
							bootstrapModal.alert('メッセージを送信しました').result.then(function () {
								ctrl.allSendMessage = null;
							});
						},
						function (err) {
							errorHandler.handle(err);
							console.log(err);
						});
					}
				}

				// キャンセル
				ctrl.dismiss = function () {
					ctrl.sendSubscribers = [];
					for (var i = 0; i < ctrl.selectedSubscribers.length; i++) {
						ctrl.sendSubscribers.push(ctrl.selectedSubscribers[i].id);
					}
					$modalInstance.dismiss(ctrl.selectedSubscribers);
				}

			}
		]);
})();