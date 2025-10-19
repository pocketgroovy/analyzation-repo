(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AddFeeController',
            ['errorHandler', '$modalInstance', '$modal', 'messageResource', 'offerMessageResource', 'subscriber', 'message', 'bootstrapModal', '$window', '_', '$scope','settlementOrderResource', 'modalResolver',
            function(errorHandler, $modalInstance, $modal, messageResource, offerMessageResource, subscriber, message, bootstrapModal, $window, _, $scope,settlementOrderResource, modalResolver) {
            var ctrl = this;
            ctrl.subscriber = subscriber;
            ctrl.message = message;
            ctrl.job = ctrl.message.job;
            ctrl.paymentFlag = false;
            console.log(ctrl.message)
                console.log(ctrl.subscriber)

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
            if(ctrl.message.subscriberId!=null) {
                messageResource.getPaymentType({id: ctrl.message.subscriberId}, function(data){
                    ctrl.payment = data.result;
                }, function(err){
                    errorHandler.handle(err);
                });
            } else {
                offerMessageResource.getPaymentType({id: ctrl.message.offerId}, function(data){
                    ctrl.payment = data.result;
                }, function(err){
                    errorHandler.handle(err);
                });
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

            $scope.$watch('ctrl.subscriber.increaseCondition', function(data) {
                var before = data;
                var after = data.replace("\n", "<br>");
                while(before !== after) {
                    before = before.replace("\n", "<br>");
                    after = after.replace("\n", "<br>");
                }
                ctrl.condition = after;
            });

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
            ctrl.save = function () {
                if(ctrl.subscriber.subscriberId != null){
                    messageResource.updateFee({id:ctrl.subscriber.subscriberId, increaseType: ctrl.increaseType, addFee:ctrl.subscriber.addFee,increaseCondition:ctrl.subscriber.increaseCondition, jobId: ctrl.job.id, modelId: ctrl.subscriber.id }, function (data) {
                        bootstrapModal.alert('報酬増額が申請されました').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }else if(ctrl.subscriber.offerId != null){
                    offerMessageResource.updateFee({id:ctrl.subscriber.offerId, increaseType: ctrl.increaseType, addFee:ctrl.subscriber.addFee,increaseCondition:ctrl.subscriber.increaseCondition, jobId: ctrl.job.id, modelId: ctrl.subscriber.id }, function (data) {
                        bootstrapModal.alert('報酬増額が申請されました').result.then(function () {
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
