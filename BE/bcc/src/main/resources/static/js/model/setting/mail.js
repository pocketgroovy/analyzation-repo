(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('SettingMailController',["$scope", "$http", "$window", "bootstrapModal", "errorHandler", "mailResource",
        function($scope, $http, $window, bootstrapModal, errorHandler, mailResource){
            var ctrl = this;

            ctrl.oldMail;

            ctrl.init = function (auth,mail) {
            	ctrl.auth = auth;
            	ctrl.email = mail;
            	ctrl.oldMail = mail;
            }
            ctrl.mailUpdate = function () {
            	if (ctrl.oldMail == ctrl.email) {
            		bootstrapModal.castUiAlert('メールアドレスが変更されていません', null, '閉じる').result.then(function () {
        			});
            	} else {
            		mailResource.updateEmail({id: ctrl.auth.userId, email: ctrl.email}, function (data) {
            			bootstrapModal.castUiAlert('メールアドレスを変更しました', null, '閉じる').result.then(function () {
            				location.reload();
            			});
            		}, function (err) {
            			if (err.data.message.indexOf('Already exists email address') > -1) {
            				bootstrapModal.castUiAlert('このメールアドレスは利用できません', null, '閉じる').result.then(function () {
                			});
            			} else {
            				errorHandler.castUiHandle(err);
            				console.log(err);
            			}
            		});
            	}
            };

            //画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};
    }]);
})();
