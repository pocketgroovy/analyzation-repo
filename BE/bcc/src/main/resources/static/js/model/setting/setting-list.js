(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('SettingController',["$scope", "$http", "$window",
        function($scope, $http, $window){
            var ctrl = this;

            /**
             * ページ変更
             */
            ctrl.changePage = function(path) {
                $window.location.pathname = path;
            }

            //プロフィール情報編集画面
            ctrl.profileTransition = function () {
                 $window.location.pathname = '/cast/profile';
            };

            //宣材写真編集画面
            ctrl.profileImageTransition = function () {
                $window.location.pathname = '/cast/profile/image';
            };

            //出演動画編集（Youtube）画面
            ctrl.movieTransition = function () {
                 $window.location.pathname = '/cast/setting/movie';
            };

            //SNS設定画面
            ctrl.snsTransition = function () {
                 $window.location.pathname = '/cast/setting/sns';
            };

            //LINE認証画面
            ctrl.LineTransition = function () {
                $window.location.pathname = '/cast/setting/line';
            };

            //メールアドレス変更画面
            ctrl.mailTransition = function () {
                 $window.location.pathname = '/cast/setting/mail';
            };

            //パスワード変更画面
            ctrl.passwordTransition = function () {
                $window.location.pathname = '/cast/setting/password';
            };

            //支払情報編集画面
            ctrl.paymentInfo = function () {
                $window.location.pathname = '/cast/bank';
           };

            //退会申請画面
            ctrl.invalidTransition = function () {
                 $window.location.pathname = '/cast/setting/invalid';
            };

        }]);
})();
