(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientCastConfirmController',
        ['$modalInstance', 'bootstrapModal', 'client', '$modal', 'clientCastConfirmResource', 'clientCastConfirmDeleteResource', '$window', 'errorHandler',
        function($modalInstance, bootstrapModal, client, $modal, clientCastConfirmResource, clientCastConfirmDeleteResource, $window, errorHandler) {
            let ctrl = this;

            ctrl.page = {}; // By default
            ctrl.page.number = 1; // By default
            ctrl.page.size = 25; // By default
            ctrl.client = client.client;
            ctrl.castConfirm = []; // By default
            ctrl.listErrorProfileCode = []; // By default
            ctrl.init = function() {
                clientCastConfirmResource.getPage({
                    id : ctrl.client.id,
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number ++;
                })
            };

            ctrl.castDelete = function(castId) {
                clientCastConfirmDeleteResource.castDelete({
                    id: castId
                }, function (data) {
                    ctrl.init();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.registerCast = function() {
                clientCastConfirmResource.registerCast({
                    "clientId" : ctrl.client.id,
                    "profileCodes" : (ctrl.profileCodes ? ctrl.profileCodes : ",")
                }, function (data) {
                    ctrl.listErrorProfileCode = data.listFailToRegister.length ? data.listFailToRegister : "";
                    ctrl.init();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();