(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('TagIdEditController', ['errorHandler', '$scope', '$modal', '$q', '$window', 'bootstrapModal', 'genreConnectionResource', '$modalInstance', 'id','value',
        function (errorHandler, $scope, $modal, $q, $window, bootstrapModal, genreConnectionResource, $modalInstance, id, value) {
            var ctrl = this;
            ctrl.tagId = value;
            ctrl.save = function () {
                genreConnectionResource.editTagId({
                    id: id,
                    tagId: ctrl.tagId
                }, function () {
                    $window.location.reload();
                })
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }])
})();