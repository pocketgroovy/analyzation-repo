(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastRecommendController', ['errorHandler', 'recommendResource', '$scope', '$modal', '$q', 'approvalStatus', 'bootstrapModal', '$window',
        function(errorHandler, recommendResource, $scope, $modal, $q, approvalStatus, bootstrapModal, $window) {
            var ctrl = this;

            ctrl.load = function() {
                recommendResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };
            ctrl.openDetailModal = function (recommend) {
                recommendResource.details({jobId:recommend.jobId,modelId:recommend.modelId}, function (data) {
                    $modal.open({
                        templateUrl: 'cast_recommend_detail_modal',
                        controller: 'RecommendDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            recommendDetail : function () {
                                return angular.copy(data);
                            }
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });

            };

            ctrl.checkClientName = function (client) {
                if (client.clientTypeId === 1) {
                    if (client.usageCorporateAbbreviation === 0) {
                        return client.clientName;
                    }
                    if (client.usageCorporateAbbreviation === 1) {
                        return client.corporateAbbreviation + client.clientName;
                    }
                    if (client.usageCorporateAbbreviation === 2) {
                        return client.clientName + client.corporateAbbreviation;
                    }
                }
                return client.clientName;
            };
        }
    ]);
})();