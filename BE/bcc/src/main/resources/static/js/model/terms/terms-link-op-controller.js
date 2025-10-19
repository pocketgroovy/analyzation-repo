(function () {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('TermsLinkController', ['$scope', "$http", "$window", '$q', 'openProviderResource', 'errorHandler', '$localStorage', 'prefectureValue',
        function ($scope, $http, $window, $q, openProviderResource, errorHandler, $localStorage, prefectureValue) {
            var ctrl = this;
            $scope.$storage = $localStorage;
            ctrl.userId = $scope.$storage.castId;
            ctrl.prefectureValue = prefectureValue;

            ctrl.init = function (csrf, oAuth2User, systemId, isLinkAvailableCast) {

                ctrl.textSysArr = new Array()
                ctrl.textSysArr[171] = 'withLab';
                ctrl.textSysArr[384] = 'Aneひめ読者モデル';
                ctrl.textSysArr[101] = 'Unikey';

                ctrl.csrf = csrf;
                ctrl.oAuth2User = oAuth2User;
                ctrl.systemId = systemId;
                ctrl.isLinkAvailableCast = isLinkAvailableCast;
                ctrl.textSys =  ctrl.textSysArr[systemId];
                ctrl.oAuth2User.zip = oAuth2User.zip != null && oAuth2User.zip.length == 7 ? oAuth2User.zip.substr(0, 3) + '-' + oAuth2User.zip.substr(3, 4) : oAuth2User.zip;
                $scope.$storage.castId = null;
            }

            ctrl.linkOPAvailableCast = function () {
                openProviderResource.link({
                    userId: ctrl.userId,
                    uidHashed: ctrl.oAuth2User.uidHashed,
                    systemId: ctrl.systemId
                }, function (data) {
                    if (data.exception) {
                        $window.location.href = '/oidc/error/connect';
                    }else{
                        $window.location = "/cast/mypage";
                    }
                }, function (err) {
                    errorHandler.handle(err);
                    $window.location.href = '/oidc/error/connect';
                });
            }

            ctrl.backToMyPage = function (userId) {
                openProviderResource.disagreeTerms({
                    userId: userId,
                    uidHashed: ctrl.oAuth2User.uidHashed
                }, function (data) {
                    if (data.exception) {
                        $window.location.href = '/oidc/error/connect';
                    }else{
                        $window.location = "/cast/mypage";
                    }
                }, function (err) {
                    errorHandler.handle(err);
                    $window.location.href = '/oidc/error/connect';
                });
            }

            ctrl.linkOPNewCast = function () {
                openProviderResource.uploadData({
                        oAuth2User: ctrl.oAuth2User,
                        id: ctrl.systemId,
                        csrf: ctrl.csrf
                    }, function (data) {
                        if (data.exception) {
                            $window.location.href = '/oidc/error/connect';
                        }
                        if (data.success) {
                            $window.location.href = "oidc/view/register/success/" + ctrl.oAuth2User.uidHashed;
                        } else {
                            $window.location.href = "oidc/view/error?errorCode=1";
                        }

                    }
                    , function (err) {
                        errorHandler.handle(err);
                        $window.location.href = '/oidc/error/connect';
                    });
            }

            ctrl.backToLoginPage = function () {
                $window.location = "/cast/login-form";
            }

            ctrl.link = function (isLinkAvailableCast) {
                if (ctrl.checked) {
                    if (isLinkAvailableCast) {
                        ctrl.linkOPAvailableCast();
                    } else {
                        ctrl.linkOPNewCast();
                    }
                }
            }

            ctrl.back = function (isLinkAvailableCast) {
                if (isLinkAvailableCast) {
                    ctrl.backToMyPage(ctrl.userId);
                } else {
                    ctrl.backToLoginPage();
                }
            }
        }]);
})();
