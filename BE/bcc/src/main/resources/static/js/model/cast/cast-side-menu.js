(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('CastSideMenuController',["$scope", "$http", "$window", '$timeout', '$modal', 'castResource', 'paymentRecordResource', 'productionResource','urlSmallService',
        function($scope, $http, $window, $timeout, $modal, castResource, paymentRecordResource, productionResource, urlSmallService){
            var sidemenu = this;

            // 初期化
            sidemenu.init = function(auth) {
                if(auth == null || auth == ''){
                    sidemenu.getAuth();
                }else{
                    sidemenu.auth = auth;
                    if(sidemenu.auth.imagePath){
                        sidemenu.auth.imagePath = urlSmallService.changeUrlImageToIcon(sidemenu.auth.imagePath);
                    }
                }
                sidemenu.getProductionIcon();
            }

            sidemenu.isDisplayPaymentRecord = false;
            sidemenu.initDisplayPaymentRecord = function() {
            	paymentRecordResource.isExist({
                }, function (data) {
                	sidemenu.isDisplayPaymentRecord = data.result;
                }, function (err) {
                    errorHandler.castUiHandle(err);
                });
            }

            // 各画面への遷移
            sidemenu.changePage = function (path) {
                $window.location.pathname = path;
            };


            // Auth情報取得
            sidemenu.getAuth = function (){
            	castResource.getAuth({
                }, function (data) {
                    sidemenu.auth = data;
                }, function (err) {
                    errorHandler.handle(err);
                });  
            }

            // プロダクションアイコン取得
            sidemenu.getProductionIcon = function () {
                productionResource.get({
                }, function (data) {
                    if(data != null) {
                        sidemenu.productionIconUrl = '/uploaded/castlist/' + data.tagCastListId + '/' + data.castGenreImage;
                    } else {
                        sidemenu.productionIconUrl = '/images/enterprise/prod-noimage.png';
                    }
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // オファー受付URL発行モーダル
            sidemenu.openShareModal = function(profileCode) {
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
})();
