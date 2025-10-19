(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('PageEditCastController',
        ['$scope', '$modal', 'bootstrapModal', '$window', 'errorHandler', 'pageEditResource',
            function ($scope, $modal, bootstrapModal, $window, errorHandler, pageEditResource) {

                let ctrl = this;

                ctrl.init = function (registPage, agencyCode) {

                    ctrl.registPage = registPage;
                    if (ctrl.registPage != null && ctrl.registPage.castPanelImg != null){
                        ctrl.registPage.castPanelImg = ctrl.registPage.castPanelImg + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    ctrl.agencyCode = agencyCode;

                }

                ctrl.clickDisplayCastPanelFlg = function () {
                    ctrl.registPage.displayCastPanelFlg = !ctrl.registPage.displayCastPanelFlg;
                }

                ctrl.save = function () {
                    bootstrapModal.confirm('キャスト登録ページを変更しますか？', 'キャスト登録ページの変更').result.then(function () {
                        pageEditResource.editCast(ctrl.registPage,
                            function (data) {
                                bootstrapModal.alert('キャスト登録ページを変更しました', 'キャスト登録ページの変更').result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        );
                    });
                }

            }
        ]);
})();
