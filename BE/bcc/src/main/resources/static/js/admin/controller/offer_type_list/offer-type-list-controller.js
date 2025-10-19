(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferTypeListController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', '$window','offerTypeResource',
        function(errorHandler, $scope, $modal, $q, bootstrapModal, $window, offerTypeResource) {
            var ctrl = this;

            ctrl.statuslLabel = function (status) {
                return status == 1 ? "有効" : "無効";
            }

            ctrl.load = function() {
                offerTypeResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            ctrl.create = function () {
                $modal.open({
                    templateUrl: 'create_offer_type_modal',
                    controller: 'OfferTypeRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static'
                });
            }

            ctrl.edit = function (id) {
                offerTypeResource.get({id : id}, function (data) {
                    $modal.open({
                        templateUrl: 'edit_offer_type_modal',
                        controller: 'OfferTypeEditController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            offerType : function () {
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