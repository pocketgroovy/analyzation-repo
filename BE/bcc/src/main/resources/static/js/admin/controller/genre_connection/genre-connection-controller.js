(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('GenreConnectionController', ['errorHandler', '$scope', '$modal', '$q', '$window', 'bootstrapModal', 'genreConnectionResource',
        function (errorHandler, $scope, $modal, $q, $window, bootstrapModal, genreConnectionResource) {
            var ctrl = this;
            ctrl.load = function () {

                genreConnectionResource.getList({}, function (data) {
                    ctrl.industryTypeAndMaterialList = data.industryTypeAndMaterialList
                },function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

                ctrl.defaultTagId = 0;
                genreConnectionResource.getDefaultTagId({},function (data) {
                    if(data && data.defaultTagId){
                        ctrl.defaultTagId = data.defaultTagId
                    }
                })

            }

            ctrl.updateDefaultTagId = function () {
                genreConnectionResource.editDefaultTagId({tagId: ctrl.tagId}, function (data) {
                    ctrl.load()
                })
            }

            ctrl.edit = function (id, value) {
                $modal.open({
                    templateUrl: 'edit_tag_id_modal',
                    controller: 'TagIdEditController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        id: function () {
                            return angular.copy(id);
                        },
                        value: function () {
                            return angular.copy(value);
                        }
                    }
                });
            }
        }])
})();