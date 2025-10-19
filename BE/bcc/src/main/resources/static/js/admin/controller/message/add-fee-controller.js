(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AddFeeController',
    		['errorHandler', '$modalInstance', '$modal', 'messageResource', 'offerMessageResource', 'subscriber', 'message', 'bootstrapModal', '$window', '_', '$scope',
    		function(errorHandler, $modalInstance, $modal, messageResource, offerMessageResource, subscriber, message, bootstrapModal, $window, _, $scope) {
    		var ctrl = this;
				ctrl.increaseType = 1;
    		ctrl.subscriber = subscriber;
    		ctrl.message = message;
    		ctrl.paymentFlag = false;

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
            $scope.$watch('ctrl.subscriber.addFee', function(data) {
                var calc = parseInt(data) + parseInt(ctrl.subscriber.job.appearanceFee);
                if(calc < 0){
                	ctrl.paymentFlag = true;
                }else{
                	ctrl.paymentFlag = false;
                }
                if(data == "-"){
                	ctrl.paymentFlag = true;
            	}
            });

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
            ctrl.save = function () {
            	if(ctrl.subscriber.subscriberId != null){
	            	messageResource.updateFee({id:ctrl.subscriber.subscriberId, increaseType: ctrl.increaseType, addFee:ctrl.subscriber.addFee,increaseCondition:ctrl.subscriber.increaseCondition}, function (data) {
	                    bootstrapModal.alert('報酬が増額されました').result.then(function () {
	                        $window.location.reload();
	                    });
	                }, function (err) {
	                    errorHandler.handle(err);
	                    console.log(err);
	                });
            	}else if(ctrl.subscriber.offerId != null){
            		offerMessageResource.updateFee({id:ctrl.subscriber.offerId, increaseType: ctrl.increaseType, addFee:ctrl.subscriber.addFee,increaseCondition:ctrl.subscriber.increaseCondition}, function (data) {
	                    bootstrapModal.alert('報酬が増額されました').result.then(function () {
	                        $window.location.reload();
	                    });
	                }, function (err) {
	                    errorHandler.handle(err);
	                    console.log(err);
	                });
            	}
            }
        }
    ]);
})();