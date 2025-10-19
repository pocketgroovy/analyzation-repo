/**
 * Created by t-iihara on 2017/07/12.
 */
(function () {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ClientEmailEditController',
		['$scope', '$window', 'bootstrapModal', 'errorHandler', 'clientResource', 'inputValidator',
			function ($scope, $window, bootstrapModal, errorHandler, clientResource, inputValidator) {
				var ctrl = this;

				ctrl.mailRegexError = false;

				ctrl.init = function(client) {
					ctrl.client = client;
					if (ctrl.client != null && ctrl.client.icon != null) {
						ctrl.client.icon = ctrl.client.icon + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
				}

				ctrl.initImageCheck = function () {
					if (ctrl.request.identification1 != null && ctrl.request.identification2 != null && ctrl.request.identification3 != null && ctrl.request.identification4 != null) {
						ctrl.request.userIdentification = [false, false, true];
					} else if (ctrl.request.identification1 != null && ctrl.request.identification2 != null) {
						ctrl.request.userIdentification = [false, true, false];
					} else {
						ctrl.request.userIdentification = [true, false, false];
					}
				}


				ctrl.checkRegex = function () {
					let regexType = /^[a-zA-Z0-9.!#$%&amp;&apos;*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$/;
					let regex = /[\u3000-\u303F]|[\u3040-\u309F]|[\u30A0-\u30FF]|[\uFF00-\uFFEF]|[\u4E00-\u9FAF]|[\u2605-\u2606]|[\u2190-\u2195]|\u203B/g;
					if (!ctrl.client.email) {
						ctrl.mailRegexError = false;
					} else {
						ctrl.mailRegexError = regex.test(ctrl.client.email) || inputValidator.checkErrorInputField(ctrl.client.email) || !regexType.test(ctrl.client.email);
					}
				}

				ctrl.save = function (validate, client) {

					if (validate) {
						bootstrapModal.alert('入力内容を確認してください');
						return false;
					}

					// iconの削除
					if (document.getElementById('client_icon') == null) {
						ctrl.client.icon = "delete";
					} else {
						if (document.getElementById("client_icon").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
							ctrl.client.icon = "delete";
						}
					}

					clientResource.edit(client, function (data) {
						bootstrapModal.alert('アカウント情報が更新されました').result.then(function () {
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.handle(err);
						console.log(err);
					});
				}

			}
		]);
})();
