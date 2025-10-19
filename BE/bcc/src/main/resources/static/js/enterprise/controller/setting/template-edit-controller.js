(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('TemplateEditController',
        ['$scope', '$modal', 'bootstrapModal', '$modalInstance', 'templateResource', 'templateId', '$window', 'errorHandler',
            function ($scope, $modal, bootstrapModal, $modalInstance, templateResource, templateId, $window, errorHandler) {

                let ctrl = this;
                ctrl.template = {};

                // テンプレート取得
                templateResource.get({ templateId: templateId },
                    function (data) {
                        ctrl.template = data;
                    }, function (err) {
                        errorHandler.handle(err);
                        $window.location.reload();
                    }
                );

                // テンプレート編集
                ctrl.edit = function () {
                    templateResource.edit(ctrl.template,
                        function () {
                            bootstrapModal.alert('テンプレートを編集しました', 'テンプレートの編集').result.then(function () {
                               $window.location.reload();
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                    );
                }

                // テンプレート削除
                ctrl.delete = function () {
                    bootstrapModal.confirm('テンプレートを削除しますか？', 'テンプレートの削除').result.then(function () {
                        templateResource.delete({ templateId: templateId },
                            function () {
                                bootstrapModal.alert('テンプレートを削除しました', 'テンプレートの削除').result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        );
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

            }
        ]);
})();
