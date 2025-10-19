(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobTemplateListController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$window','jobTemplateResource', 'adminOfferTypeValueResource',
        function(errorHandler, $scope, $modal, $q, bootstrapModal, $window, jobTemplateResource, adminOfferTypeValueResource) {
            var ctrl = this;

            // hblab add 01/04/2021
            var offerType = {};
            adminOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerType[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            ctrl.offerTypeLabel = function(index) {
                return offerType[index];
            }

            ctrl.specialLabel = function (special) {
                return special ? "特別" : "通常";
            }

            ctrl.create = function () {
                $modal.open({
                    templateUrl: 'create_modal',
                    controller: 'JobTemplateRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        listOfferType : function () {
                            return angular.copy(offerType);
                        }
                    }
                });
            }

            ctrl.edit = function (id) {
                jobTemplateResource.get({id : id}, function (data) {
                    $modal.open({
                        templateUrl: 'edit_modal',
                        controller: 'JobTemplateEditController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            jobTemplate : function () {
                                return angular.copy(data);
                            },
                            listOfferType : function () {
                                return angular.copy(offerType);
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