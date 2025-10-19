(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CsvListController', ['errorHandler', '$scope', '$window', '$modal', '$q', 'bootstrapModal', 'csvResource',
        function(errorHandler, $scope, $window,$modal, $q, bootstrapModal, csvResource) {

            var ctrl = this;

            ctrl.delete = function(list) {
                bootstrapModal.confirm('ファイルを削除します。よろしいですか？', '削除確認').result.then(function () {
                    csvResource.delete({type: list[2], filename : list[3]}, function (data) {
                        $window.location.reload();
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

        }
  ]);
})();