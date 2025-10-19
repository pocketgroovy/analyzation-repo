(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PromotionZoomPartyController',
        ['$scope', '$window', '$timeout', '$modal', 'bootstrapModal',
            function ($scope, $window, $timeout, $modal, bootstrapModal) {
                var ctrl = this;

                ctrl.init = function (isLogin) {
                    ctrl.isLogin = isLogin;
                }

                ctrl.search = function (word) {
                    var path = "/client/home/search";
                    var query = "?keyword=";

                    //キーワード検索フォームに値が入力されているか判定
                    if (word != "" && word !== void 0) {
                        path = path + query + word;
                    }

                    $window.location.href = path;
                }

                ctrl.castOffer = function (code) {
                    if (ctrl.isLogin) {
                        $window.location.href = "/client/cast-offer?casts=" + code;
                    } else {
                        $modal.open({
                            templateUrl: 'login_modal',
                            controller: 'LoginModalController as ctrl',
                            size: 'lg'
                        })
                    }
                }
            }
        ])
})();
