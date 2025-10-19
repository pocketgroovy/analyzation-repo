(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('TemplateCreateController',
        ['$scope', '$modal', 'bootstrapModal', '$modalInstance', 'templateResource', '$window', 'errorHandler',
            function ($scope, $modal, bootstrapModal, $modalInstance, templateResource, $window, errorHandler) {

                let ctrl = this;

                ctrl.template = {};

                // テンプレート作成
                ctrl.save = function () {
                    templateResource.create(ctrl.template, function () {
                        bootstrapModal.alert('テンプレートを作成しました', 'テンプレートの作成').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

            }
        ]);
})();
