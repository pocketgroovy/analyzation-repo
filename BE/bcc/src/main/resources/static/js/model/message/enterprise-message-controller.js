(function(){
	'use strict';

	let app = angular.module('BijinApp');
	app.controller('EnterpriseMessageDetailController',["$scope", "$rootScope", "$routeParams", "$filter", "$location", "$anchorScroll", "$timeout", "$localStorage", "$modal", "errorHandler", "bootstrapModal", "$window", 'messageReplaceValue', 'fileChecker', 'enterpriseMessageResource', 'stringUtil',
	function($scope, $rootScope, $routeParams, $filter, $location, $anchorScroll, $timeout, $localStorage, $modal, errorHandler, bootstrapModal, $window, messageReplaceValue, fileChecker, enterpriseMessageResource, stringUtil) {

		let ctrl = this;
		ctrl.messages = [];
		ctrl.tmp = {};

		// link文字列変換
		ctrl.messageReplaceValue = messageReplaceValue;

		// 未読メッセージ
		ctrl.tmp.unreadMessages = [];

		//各画面への遷移
		ctrl.changePage = function (path) {
			$window.location.pathname = path;
		};

		/**
		 * init
		 * @param messages
		 */
		ctrl.init = function(messages, enterpriseUserId, castUserId) {
			ctrl.messages = messages;
			ctrl.enterpriseUserId = enterpriseUserId;
			ctrl.castUserId = castUserId;
			ctrl.messages.forEach(function (message) {
				if (message.senderUserId == ctrl.enterpriseUserId && !message.hasRead) {
					ctrl.tmp.unreadMessages.push(message.id);
				}

				if (ctrl.tmp.unreadMessages.length > 0) {
					ctrl.hasUnreadMessage = true;
				}
			})

			// 既読化
			enterpriseMessageResource.read({messageIds: ctrl.tmp.unreadMessages}, function (hasRead) {
				if (hasRead) {
					// 更新が完了
				}
			}, function (error) {

			});

		}


		/**
		 * 各メッセージに添付チェック
		 *
		 * @param message
		 */
		ctrl.initMessage = function(message) {
			message.hasPdf = fileChecker.isPdf(message.attached);
			message.hasPicture = fileChecker.isPicture(message.attached);
		}

		/**
		 *
		 */
		ctrl.removeImage = function() {
			ctrl.tmp.img = null;
		}

		/**
		 * メッセージ送信
		 * @returns {boolean}
		 */
		ctrl.send = function() {

			bootstrapModal.castUiConfirm('メッセージを送信します。よろしいですか？', 'メッセージ送信').result.then(function () {

				// PDFファイル名難読化
				if (ctrl.tmp.img && fileChecker.isPdf(ctrl.tmp.img)) {
					let randomString = stringUtil.generateRandomString(12);
					ctrl.tmp.img.changedName = randomString;
					ctrl.tmp.img.nameHasChanged = true;
				}

				let nowDate = new Date();
				ctrl.messageSendData = {
					senderId : ctrl.castUserId,
					receiverId : ctrl.enterpriseUserId,
					message : ctrl.sendMessage,
					attached: ctrl.tmp.img,
					createdAt : nowDate,
					hasRead: false
				}

				enterpriseMessageResource.edit({senderId: ctrl.castUserId, receiverId: ctrl.enterpriseUserId, body: ctrl.messageSendData}, function(data) {
					bootstrapModal.castUiAlert('メッセージが送信されました。', 'メッセージの送信', '閉じる').result.then(function () {
						$window.location.reload();
					});

				}, function (err) {
					errorHandler.handle(err);
				});
			});
		};


		ctrl.cancelImg = function(){
			ctrl.model.img = null;
			angular.element(document.getElementById('messageimg_input')).val(null);
		}

		$timeout(function() {
			$('#messageArea').animate({scrollTop: $('.message-area__inner').innerHeight()}, 'fast');
			$('html,body').animate({scrollTop: $('.message-area').outerHeight()}, 'fast');
		}, 200);

	}]);
})();
