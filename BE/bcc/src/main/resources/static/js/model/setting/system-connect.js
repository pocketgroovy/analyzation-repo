(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SystemConnectController', ["$scope", "$localStorage", "$http", "$window", "openProviderResource", "errorHandler", "bootstrapModal",
        function ($scope, $localStorage, $http, $window, openProviderResource, errorHandler, bootstrapModal) {
            var ctrl = this;
            $scope.$storage = $localStorage;
            ctrl.userId = $scope.$storage.castId;
            ctrl.headerText = "Aneひめ読者モデル連携";

            // hblab add 29/04/2021
            ctrl.init = function (auth, hasLinkedOP, uidHashed, authenticationUrl, connectSystemId, isConnect) {
                ctrl.auth = auth;
                ctrl.hasLinkedOP = hasLinkedOP;
                ctrl.uidHashed = uidHashed;
                $scope.$storage.castId = null;
                ctrl.authenticationUrl = authenticationUrl;
                ctrl.connectSystemId = connectSystemId;
                ctrl.isConnect = isConnect;
                if (ctrl.uidHashed && !ctrl.hasLinkedOP) {
                    ctrl.linkSystemConfirm();
                }
            }


            //画面遷移用
            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            };

            ctrl.unlinkOP = function (userId, systemID) {
                openProviderResource.unlink({
                    userId: userId,
                    systemId: systemID
                }, function (data) {
                    $window.location.reload();
                    if (data.exception) {
                        $window.location.href = '/oidc/error/connect';
                    }
                }, function (err) {
                    errorHandler.handle(err);
                    $window.location.href = '/oidc/error/connect';
                });
            }

            ctrl.unlinkSystemConfirm = function (userId, systemID) {
                var header = "";
                if(systemID == 171){
                    header = 'with Lab連携を解除しますか？';
                }else if(systemID == 384){
                    header = 'Aneひめ読者モデル連携を解除しますか？';
                }
                bootstrapModal.unlinkSystemConfirm('連携画面からいつでも連携できます。', header).result.then(function () {
                    ctrl.unlinkOP(userId, systemID);
                });
            }

            ctrl.linkSystemConfirm = function () {
                bootstrapModal.linkSystemConfirm('お客様の同意に基づき、クラウドキャスティングからデータ提供先（株式会社講談社・株式会社コンテンツデータマーケティング）に、ユーザー識別子・クラウドキャスティングの活動履歴が提供します。提供先は当該データをお客様へのサービス提供、サービスの改善や企画開発、お客様のニーズに合わせたコンテンツの提供や広告の配信、調査分析などの目的で利用します。', '連携登録のご案内').result.then(function () {
                    ctrl.linkOPAvailableCast();
                });
            }

            ctrl.linkOP = function (path) {
                $scope.$storage.castId = ctrl.auth.userId;
                $window.location = path;
            }

            ctrl.linkOPAvailableCast = function () {
                openProviderResource.link({
                    userId: ctrl.userId,
                    uidHashed: ctrl.uidHashed,
                    systemId: ctrl.connectSystemId
                }, function (data) {
                    if (data.exception) {
                        $window.location.href = '/oidc/error/connect';
                    }
                    $window.location = "/cast/id-connect/" + ctrl.connectSystemId;
                }, function (err) {
                    errorHandler.handle(err);
                    $window.location.href = '/oidc/error/connect';
                });
            }
        }]);
})();
