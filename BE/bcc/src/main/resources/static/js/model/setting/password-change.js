(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('PasswordChangeController',["$scope", "$http", "$window", "bootstrapModal", "errorHandler", "passwordChangeResource",
        function($scope, $http, $window, bootstrapModal, errorHandler, passwordChangeResource){
            var ctrl = this;
            
            ctrl.changePassword = function (password) {
                passwordChangeResource.save({password: password}, function (data) {
                	bootstrapModal.castUiAlert('パスワードを変更しました', null, '閉じる').result.then(function () {
                		$window.location.reload();
        			});
                }, function (err) {
                    errorHandler.castUiHandle(err);
                    console.log(err);
                });
            }

            //画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};
    }])
})();
