(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('UserMemoModalController',
        ['$modalInstance', 'errorHandler', 'bootstrapModal', '$window', 'userId', 'userMemoResource', 'userMemo', '$modal',
            function ($modalInstance, errorHandler, bootstrapModal, $window, userId, userMemoResource, userMemo, $modal) {
                var ctrl = this;

                ctrl.userId = userId.userId;
                ctrl.userMemo = userMemo.info;
                ctrl.memo = ctrl.userMemo ? ctrl.userMemo.memo : null;

                ctrl.save = function () {
                    ctrl.memo = ctrl.memo === "" ? null : ctrl.memo;
                    if (ctrl.userMemo === null) {
                        if (ctrl.memo === null) {
                            $window.location.reload();
                        } else {
                            userMemoResource.save({userId: ctrl.userId, memo: ctrl.memo}, function (data) {
                                if (data !== null) {
                                    bootstrapModal.alert('メモが保存されました').result.then(function () {
                                        $window.location.reload();
                                    });
                                }
                            })
                        }
                    } else {
                        userMemoResource.update({
                                userMemoId: ctrl.userMemo.id,
                                memo: ctrl.memo
                            }, function (data) {
                            bootstrapModal.alert('メモが保存されました').result.then(function () {
                                $window.location.reload();
                            });
                                // window.location.reload();
                            }, function (err) {
                                errorHandler.handle(err);
                            }
                        )
                    }
                }

                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();