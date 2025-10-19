(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobTemplateDetailController',
        ['$scope', '$modalInstance', 'errorHandler', '$timeout', '$modal', 'bootstrapModal', '$window', 'template', 'clientOfferTypeValueResource',
            function ($scope, $modalInstance, errorHandler, $timeout, $modal, bootstrapModal, $window, template, clientOfferTypeValueResource) {
                var ctrl = this;
                ctrl.template = template;

                // hblab add 01/04/2021
                var offerType = {};
                clientOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });
                // end hblab add 01/04/2021

                ctrl.offerTypeLabel = function(index) {
                    return offerType[index];
                }

                // 閉じる
                ctrl.close = function () {
                    $modalInstance.close();
                }
            }
        ]);
})();