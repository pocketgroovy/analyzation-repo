(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastModalController',
		['$modalInstance', '$timeout', '$window', 'title', 'text', 'button', 'isLogin', 'isReload','sysId',
		function($modalInstance, $timeout, $window, title, text, button, isLogin, isReload, sysId) {
			var ctrl = this;
			ctrl.title = title; //タイトル 改行不可
			ctrl.text = text; //本文 改行は\nで指定
			ctrl.button = button; //ボタン表示テキスト 改行不可
								  // isLogin ログイン画面に遷移する場合はtrue
								  // isReload 画面をリロードする場合はtrue

			// 閉じる
			ctrl.dismiss = function () {
				var path = "";
				if(sysId){
					if(sysId == 171){
						path = 'oauth2/authorization/login-withlab';
					}else if(sysId == 384){
						path = 'oauth2/authorization/login-cocreco';
					}
					$timeout(function() {
						$window.location.pathname = path;
					},500);
				}
				else if (isLogin) {
					$timeout(function() {
						$window.location.pathname = '/cast/login-form';
					},500);
				} else if (isReload) {
					$window.location.reload();
				} else {
					$modalInstance.dismiss();
				}
				$window.location.reload();a
			}
		}
	]);
})();