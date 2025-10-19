(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PopupNotificationListController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$window', 'popupNotificationResource',
        function (errorHandler, $scope, $modal, $q, bootstrapModal, $window, popupNotificationResource) {
            var ctrl = this;
            ctrl.load = function () {
                popupNotificationResource.getPage({
                    pageNumber: ctrl.page.number - 1,
                    pageSize: ctrl.page.size,
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }
            ctrl.create = function () {
                $modal.open({
                    templateUrl: 'popup_notification_create_modal',
                    controller: 'PopupNotificationCreateController as ctrl',
                    size: 'lg',
                    backdrop: 'static'
                });
            }

            ctrl.edit = function (id) {
                popupNotificationResource.getDetail({ id: id }, function (data) {
                    $modal.open({
                        templateUrl: 'popup_notification_edit_modal',
                        controller: 'PopupNotificationEditController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            popupNotification: function () {
                                return angular.copy(data);
                            }
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });

            }

        }
    ]);
})();