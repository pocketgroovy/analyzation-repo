(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobAddInvoiceDetailsController',
        ['$modalInstance', 'job', 'settlement', '$modal', 'settlementOrderResource', '$window', 'bootstrapModal', 'consumptionTaxValue', 'subscriber', 'settlementOrderService',
        function($modalInstance, job, settlement, $modal, settlementOrderResource, $window, bootstrapModal, consumptionTaxValue, subscriber, settlementOrderService) {
            var ctrl = this;

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.settlement = settlement;
            ctrl.subscriber = subscriber;
            //消費税率
            //ctrl.consumptionTaxValue = consumptionTaxValue;
            ctrl.credit = {
                token: null,
                creditCompanyName: null
            }
            
            //表示項目の計算を行う
            ctrl.calculate = function(){
                ctrl.consumptionTaxValue = settlementOrderService.getConsumptionTax(ctrl.settlement.transactionDatetime);

                if(ctrl.settlement.matchingCommissionFreeCount == null){
                    ctrl.settlement.matchingCommissionFreeCount = 0;
                }
                if(ctrl.settlement.addFeeTotal == null){
                    ctrl.settlement.addFeeTotal = 0;
                }
                //消費税
                ctrl.settlement.consumptionTaxCost = (ctrl.settlement.remuneration * ctrl.settlement.count) + (ctrl.settlement.matchingCommissionCost * (ctrl.settlement.count-ctrl.settlement.matchingCommissionFreeCount)) + ctrl.settlement.addFeeTotal + ctrl.settlement.overMatchingCommissionCost;
                ctrl.settlement.consumptionTaxCost = ctrl.settlement.consumptionTaxCost * (ctrl.consumptionTaxValue[0]);
            }
            ctrl.calculate();

            // 合否確定
            ctrl.passConfirm = function () {
                ctrl.credit.creditCompanyName = "INVOICE";
                settlementOrderResource.updatePayment({
                    id : ctrl.subscriber.messageId,
                    credit : ctrl.credit
                }, function(data){
                    if(data.result){
                        bootstrapModal.alert('追加決済を完了しました').result.then(function () {
                            $window.location.reload();
                        });
                    }else{
                        bootstrapModal.alert('追加決済を完了できませんでした').result.then(function () {
                            $window.location.reload();
                        });
                    }
                }, function (err) {
                    bootstrapModal.alert('追加決済を完了できませんでした').result.then(function () {
                        $window.location.reload();
                    });
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();