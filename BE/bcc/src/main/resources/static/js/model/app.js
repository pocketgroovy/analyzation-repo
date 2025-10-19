(function(){

    'use strict';
    // underscore.js モジュール作成
    angular.module('underscore', []).factory('_', function() {
        return _;
    });

    // BCC メインアプリケーション作成
    angular.module('BijinApp', ['ngResource', 'ngRoute', 'underscore', 'ui.bootstrap', 'blockUI', 'ngAnimate', 'ngSanitize','ngStorage','slick', 'ngRateIt']);

    var app = angular.module('BijinApp');

    app.config(['$locationProvider', function($locationProvider) {

          $locationProvider.html5Mode(true);
    }]);

    /**
     * サイドメニュー用controller
     */
    app.controller('NavigationController',["$scope", "$location", "$window", 'bankResource', 'errorHandler', '$modal', 'paymentRecordResource', 'castResource', 'productionResource',
        function($scope, $location, $window, bankResource, errorHandler, $modal, paymentRecordResource, castResource, productionResource) {

        var ctrl = this;

            ctrl.hasBankAccount = false;
            ctrl.initBankAccount = function(profileCode) {
                bankResource.hasBank({
                    profileCode: profileCode
                }, function (data) {
                    ctrl.hasBankAccount = data.result;
                }, function (err) {
                    errorHandler.castUiHandle(err);
                });
            }

            ctrl.isDisplayPaymentRecord = false;
            ctrl.initDisplayPaymentRecord = function() {
            	paymentRecordResource.isExist({
                }, function (data) {
                	ctrl.isDisplayPaymentRecord = data.result;
                }, function (err) {
                    errorHandler.castUiHandle(err);
                });
            }

            // 初期化
            ctrl.init = function(auth) {
                if(auth == null || auth == ''){
                    ctrl.getAuth();
                }else{
                    ctrl.auth = auth;
                }
                ctrl.getProductionIcon();
            }


            // プロダクションアイコン取得
            ctrl.getProductionIcon = function () {
                productionResource.get({
                }, function (data) {
                    if(data != null) {
                        ctrl.productionIconUrl = '/uploaded/castlist/' + data.tagCastListId + '/' + data.castGenreImage;
                    } else {
                        ctrl.productionIconUrl = '/images/enterprise/prod-noimage.png';
                    }
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // Auth情報取得
            ctrl.getAuth = function (){
            	castResource.getAuth({
                }, function (data) {
                    ctrl.auth = data;
                    console.log(data);
                }, function (err) {
                    errorHandler.handle(err);
                });  
            }

        // メニューオープンフラグ
        ctrl.sideNavFlag = false;

        /*
        var headerHeight = 50;
        var navSideHeight = $(window).height() - headerHeight + 80;
        $('.nav__side').css('height', navSideHeight + 'px');
        $('.nav__side--inner').css('height', navSideHeight + 'px');
        */

        ctrl.pageChange = function(path){
          $window.location = path;
        };

        ctrl.activeNav = function(){
            ctrl.sideNavFlag = !ctrl.sideNavFlag;
        }

        ctrl.toggleMenu = function() {
            ctrl.sideNavFlag = !ctrl.sideNavFlag;
        }

            /**
             * ページ遷移
             */
            ctrl.changePage = function(path) {
                $window.location = path;
            }

            /**
             * settingに戻る
             */
            ctrl.backToSettings = function() {
                $window.location = '/cast/setting';
            }

            /**
             * clientに遷移
             */
            ctrl.toClient = function() {
                $window.location = '/client';
            }

            /**
             * ログイン画面に遷移
             */
            ctrl.toCastLogin = function () {
                $window.location = '/cast/login-form';
            };

            /**
             * 仮登録メールの再送信画面に遷移
             */
            ctrl.toReRegister = function(){
                $window.location = '/cast/public/re-register';
            }

        /**
         * ブラウザバック
         */
        ctrl.back = function() {
            window.history.back();
        }

        // モーダル
        ctrl.openShareModal = function(profileCode) {
            $modal.open({
                templateUrl: 'share_modal',
                controller: 'CastMypageModalController as ctrl',
                size: 'lg',
                resolve: {
                    profileCode : function() {
                        return angular.copy(profileCode);
                    }
                }
            });
        };
    }]);

    /**
     * (ログイン前)キャストフッター用controller
     */
    app.controller('CastFooterBeforeLoginController',["$scope", "$location", "$window",'$localStorage',
    function($scope, $location, $window,$localStorage){
        var ctrl = this;

        ctrl.pageChange = function(path){
        $localStorage.$reset();
        $window.location.pathname = path;
        };

    }]);

})();
