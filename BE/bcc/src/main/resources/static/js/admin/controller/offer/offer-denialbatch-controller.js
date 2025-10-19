(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OfferDenialBatchController', ['errorHandler', '$modalInstance', '$scope', '$modal', '$q', 'prefectureValue', 'offerResource', 'bootstrapModal', '$window', 'coffers',
        function(errorHandler, $modalInstance, $scope, $modal, $q, prefectureValue, offerResource, bootstrapModal, $window, coffers) {
            var ctrl = this;
            ctrl.coffers = coffers.coffers;

			// イベント監視(モーダル範囲外orESPクリック時の処理)
			$scope.$on('modal.closing', function(event, reason, closed) {
                if (reason == "backdrop click" || reason == "escape key press")
                {
                    event.preventDefault();
                    $modalInstance.close(ctrl.coffers);
                } 
            });

			ctrl.deleteCast = function(offerId) {
				delete ctrl.coffers[offerId];
			}

            ctrl.send = function () {

                var offerIds = [];

                angular.forEach(ctrl.coffers, function(value){
                    offerIds.push(value.offer.id);
                });
    
                ctrl.params = {
                    offerIds: offerIds, 
                    status: 5, 
                    passLevel: 0,
                    statusText: ctrl.params.statusText
                };

                offerResource.updateStatusBatch(ctrl.params, function (data) {
                    bootstrapModal.alert('ステータスが保存されました').result.then(function () {
                            $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.dismiss = function () {
                $modalInstance.dismiss(ctrl.coffers);
            }
        }
    ]);
})();