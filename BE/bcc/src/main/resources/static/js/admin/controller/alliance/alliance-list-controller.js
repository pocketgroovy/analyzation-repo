(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AllianceListController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$window','allianceResource',
        function(errorHandler, $scope, $modal, $q, bootstrapModal, $window, allianceResource) {
            var ctrl = this;

            ctrl.load = function() {
                allianceResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            ctrl.openCreateModal = function() {
                $modal.open({
                    templateUrl: 'create_modal',
                    controller: 'AllianceRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static'
                });
            }
            ctrl.openEditModal = function (id) {
                allianceResource.get({id : id}, function (data) {
                    $modal.open({
                        templateUrl: 'edit_modal',
                        controller: 'AllianceEditController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            allianceCustom : function () {
                                return angular.copy(data);
                            }
                        }
                    });    
                }, function (err) {
                    errorHandler.handle(err);
                });

            };
            ctrl.openProfileSettingModal = function (id) {
                allianceResource.get({id : id}, function (data) {
                    $modal.open({
                        templateUrl: 'profile_setting_modal',
                        controller: 'AllianceSettingProfileController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            allianceCustom : function () {
                                return angular.copy(data);
                            }
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            };
            ctrl.save = function () {
            };
        }
    ]);
})();