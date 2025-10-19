(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('noticeDetailController', ['errorHandler', 'notice', 'noticeResource', '$scope', '$modal', '$modalInstance', '$q', '$window', 'bootstrapModal', 'userTypeValue',
        function (errorHandler, notice, noticeResource, $scope, $modal, $modalInstance, $q, $window, bootstrapModal, userTypeValue) {
            var ctrl = this;

            ctrl.notice = notice;
            // お知らせの配信対象ユーザーデータを取得
            ctrl.userTypeValue = userTypeValue;

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            //お知らせ削除
            ctrl.delete = function (id) {
                noticeResource.delete({id: id}, function (data) {
                    bootstrapModal.alert('お知らせを削除しました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.save = function (notice) {
                notice.targetUserType = parseInt(ctrl.notice.targetUserType);

                noticeResource.edit({id: notice.id, userType: notice.targetUserType}, function (data) {
                    bootstrapModal.alert('お知らせが保存されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

            }

            ctrl.openEditModal = function (notice) {
                $modal.open({
                    templateUrl: 'notice_edit_modal',
                    controller: 'noticeEditController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        notice: function () {
                            return angular.copy(notice);
                        }
                    }
                });
            };
        }
    ]);
})();
