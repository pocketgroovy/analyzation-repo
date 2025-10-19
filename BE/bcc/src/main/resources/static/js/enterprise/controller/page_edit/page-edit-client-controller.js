(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('PageEditClientController',
    ['$scope', '$modal', 'bootstrapModal', '$window', 'errorHandler', 'pageEditResource',
    function ($scope, $modal, bootstrapModal, $window, errorHandler, pageEditResource) {

        let ctrl = this;

        ctrl.init = function (registPage, agencyCode) {

            ctrl.registPage = registPage;
            ctrl.agencyCode = agencyCode;
            //clear cache in cloudfront when change image
            if (ctrl.registPage != null) {
                if (ctrl.registPage.clientLogoImg != null) {
                    ctrl.registPage.clientLogoImg = ctrl.registPage.clientLogoImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.registPage.clientBackgroundImg != null) {
                    ctrl.registPage.clientBackgroundImg = ctrl.registPage.clientBackgroundImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.registPage.clientAboutImg1 != null) {
                    ctrl.registPage.clientAboutImg1 = ctrl.registPage.clientAboutImg1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.registPage.clientAboutImg2 != null) {
                    ctrl.registPage.clientAboutImg2 = ctrl.registPage.clientAboutImg2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
            }
        }

        ctrl.save = function () {
            bootstrapModal.confirm('クライアント登録ページを変更しますか？', 'クライアント登録ページの変更').result.then(function () {
                pageEditResource.editClient(ctrl.registPage,
                    function (data) {
                        bootstrapModal.alert('クライアント登録ページを変更しました', 'クライアント登録ページの変更').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            });
        }

    }
]);})();
