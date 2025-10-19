(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSettlementFinishController',
        ['$modalInstance', 'job', 'settlement', '$modal', '$window', 'consumptionTaxValue', 'settlementOrderService', 'typeId',
        function($modalInstance, job, settlement, $modal, $window, consumptionTaxValue, settlementOrderService, typeId) {
            var ctrl = this;

            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.settlement = settlement;
            ctrl.typeId = typeId;

            // 戻る
            ctrl.dismiss = function () {
                $window.location.reload();
            }
            //消費税率
            //ctrl.consumptionTaxValue = consumptionTaxValue;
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
                ctrl.settlement.consumptionTaxCost = Math.floor(ctrl.settlement.consumptionTaxCost * (ctrl.consumptionTaxValue[0]));
            }
            ctrl.calculate();
        }
    ]);
})();