(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('EditAddFeeController',
    		['errorHandler', '$modalInstance', '$modal', 'increaseRemuneration', 'bootstrapModal', '$window', '_', '$scope', 'increaseRemunerationResource',
    		function(errorHandler, $modalInstance, $modal, increaseRemuneration, bootstrapModal, $window, _, $scope, increaseRemunerationResource) {
    		var ctrl = this;
    		ctrl.increaseRemuneration = increaseRemuneration;
    		ctrl.subscriber = increaseRemuneration.subscriber;
    		ctrl.message = increaseRemuneration.message;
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
                var increaseType = 1;
                if (ctrl.increaseRemuneration.increaseType === 1 || ctrl.increaseRemuneration.increaseType === '報酬の増額') increaseType = 1;
                if (ctrl.increaseRemuneration.increaseType === 2 || ctrl.increaseRemuneration.increaseType === '実費増額') increaseType = 2;
                increaseRemunerationResource.updateFee({id:ctrl.increaseRemuneration.id, addFee:ctrl.increaseRemuneration.addFee, increaseCondition:ctrl.increaseRemuneration.increaseCondition, increaseType: increaseType}, function (data) {
                    bootstrapModal.alert('報酬増額が変更されました').result.then(function () {
                        $window.location.reload();
	                });
	            }, function (err) {
	                errorHandler.handle(err);
	                console.log(err);
	            });
            }
        }
    ]);
})();
