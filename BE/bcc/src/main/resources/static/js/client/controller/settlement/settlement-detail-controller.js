(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SettlementDetailController',
        ['$scope', 'settlementResource', 'consumptionTaxValue', 'settlementOrderService', '$window',
        function($scope, settlementResource, consumptionTaxValue, settlementOrderService, $window) {
            var ctrl = this;
            // 応募者リスト取得
            ctrl.windowOrigin = window.location.origin;
            ctrl.getSubscribers = function() {
                settlementResource.getSettledSubscriber({
                    id:ctrl.settlement.id
                }, function (data) {
                    ctrl.settlement.orderSubscriber = data.result?.filter(({ modelId }) => {
                        if(ctrl.jobCancelsIds.length === 0) {
                            return true
                        }
                        const isCheck = ctrl.jobCancelsIds.includes(modelId);
                        return !isCheck;
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // 領収証取得
            ctrl.getReceipt = function(settlementId, jobToken , creditCompanyName) {
            	var key = settlementId + '-' + jobToken;
            	var encodedKey = window.btoa(encodeURIComponent(escape(key)));
            	if(creditCompanyName){
            	window.open('client/receipt/' + encodedKey, '_blank');
            	}else{
            	window.open('client/bill/' + encodedKey, '_blank');
            	}
            }
            // 領収証取得
           ctrl.getReceiptOld = function(settlementId, jobToken) {
            	var key = settlementId + '-' + jobToken;
            	var encodedKey = window.btoa(encodeURIComponent(escape(key)));
            	window.open('client/receipt/' + encodedKey, '_blank');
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
                ctrl.settlement.consumptionTaxCost = (ctrl.settlement.remuneration * (ctrl.settlement.count - ctrl.countCancelByCast - ctrl.countCanCelByClient)) + (ctrl.settlement.matchingCommissionCost * ((ctrl.settlement.count - ctrl.countCancelByCast - ctrl.countCanCelByClient) - ctrl.getCountDiscount())) + ctrl.settlement.addFeeTotal + ctrl.settlement.overMatchingCommissionCost + ctrl.totalCancel;
                ctrl.settlement.consumptionTaxCost = Math.floor(ctrl.settlement.consumptionTaxCost * (ctrl.consumptionTaxValue[0]));
                const cost = (ctrl.settlement.remuneration * (ctrl.settlement.count - ctrl.countCancelByCast - ctrl.countCanCelByClient)) + (ctrl.settlement.matchingCommissionCost * ((ctrl.settlement.count - ctrl.countCancelByCast - ctrl.countCanCelByClient) - ctrl.getCountDiscount())) + ctrl.settlement.addFeeTotal + ctrl.settlement.overMatchingCommissionCost + ctrl.totalCancel;
                ctrl.settlement.invoiceAmount = cost + ctrl.settlement.consumptionTaxCost
            }
            ctrl.getCountDiscount = function (){
                const avaliblePerson = ctrl.settlement.count -  ctrl.countCancelByCast - ctrl.countCanCelByClient;
                return Math.min(ctrl.settlement.matchingCommissionFreeCount, avaliblePerson);
            }
            //【UIリニューアル】初期処理
            ctrl.init = function (settlement, jobCancels, lastDateCanCel, countCancelByCast, countCanCelByClient, isStartCCInvoice, settlementOrderCancels, cancelByCastDetails, cancelByClientDetails) {
                ctrl.settlement = settlement;
                ctrl.jobCancels = jobCancels;
                ctrl.lastDateCanCel = lastDateCanCel;
                ctrl.showDateCanCel = new Date(lastDateCanCel);
                ctrl.cancelByCastDetails = cancelByCastDetails;
                ctrl.cancelByClientDetails = cancelByClientDetails;

                const addSettlementFlag = settlement.addSettlementFlag;
                ctrl.cancelsGroupbyRate = settlementOrderCancels?.reduce((s, item) => {
                    const hasItem = s.find(({ rate }) => rate === item.cancelRate);
                    let amountItem = 0;
                    if(!addSettlementFlag) {
                        const matchingCommissionCost = !item?.matchingCommissionFreeCount ? item?.matchingCommissionCost || 0 : 0;
                        amountItem = Math.floor((settlement.remuneration + matchingCommissionCost) * item.cancelRate / 100);
                    } else {
                        const discountCost = !item?.matchingCommissionFreeCount ? item?.overMatchingCommissionCost || 0 : 0;
                        amountItem = Math.floor((settlement.remuneration + discountCost) * item.cancelRate / 100);
                    }
                    if(hasItem) {
                        const newHasItem = {
                            amount: hasItem.amount + amountItem,
                            people: hasItem.people + 1,
                            rate: hasItem.rate,
                        }
                        return s.map((item) => {
                            if(item.rate === newHasItem.rate) {
                                 return newHasItem;
                            }
                                return item;
                            });
                    }
                    return [...s,
                        {
                            amount: amountItem,
                            people: 1,
                            rate: item.cancelRate,
                        }
                    ];
                }, []);
                ctrl.countCancelByCast = countCancelByCast || 0;
                ctrl.countCanCelByClient = countCanCelByClient || 0;
                ctrl.isStartCCInvoice = isStartCCInvoice || false;
                ctrl.jobCancelsIds = jobCancels?.map(({modelId}) => modelId) || [];
                ctrl.getSubscribers(ctrl.settlement);
                ctrl.totalCancel = ctrl.cancelsGroupbyRate?.reduce((s, i) => s + i.amount, 0) || 0;
                if(ctrl.settlement.count -  ctrl.countCancelByCast - ctrl.countCanCelByClient === 0){
                    ctrl.settlement.overMatchingCommissionCost = 0;
                }
                ctrl.calculate();
            }

            ctrl.redirectJob = function (jobToken) {
                $window.open("/client/job/" + jobToken,"_blank");
            }

            ctrl.redirectJobTab = function (jobToken) {
                $window.open("/client/job/" + jobToken + "?tab=0","_blank");
            }

        }
    ]);
})();