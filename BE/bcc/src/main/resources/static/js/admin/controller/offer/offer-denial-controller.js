(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferDenialController', ['errorHandler', '$modalInstance', '$scope', '$modal', '$q', 'prefectureValue', 'offer', 'offerResource', 'bootstrapModal', '$window', 
        function(errorHandler, $modalInstance, $scope, $modal, $q, prefectureValue, offer, offerResource, bootstrapModal, $window) {
            var ctrl = this;
            ctrl.offer = offer.offer;
            ctrl.actionDescription = ctrl.offer.status == 0 ? '否認' : '取下げ';
            ctrl.params = {
                id: ctrl.offer.id, 
                status: ctrl.offer.status == 0 ? 5 : 1, 
                passLevel: ctrl.offer.job.passLevel==null ? 0 : parseInt(ctrl.offer.job.passLevel, 10),
                statusText: null
            };

            ctrl.send = function () {
                offerResource.updateStatus(ctrl.params, function (data) {
                    bootstrapModal.alert('ステータスが保存されました').result.then(function () {
                            $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
