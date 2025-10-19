(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('IncreaseRemunerationDetailController',
        ['$modalInstance', 'settlement', 'increaseRemuneration', '$modal', 'prefectureValue', 'approvalStatus', 'passLevel', 'errorHandler','bootstrapModal','$window', 'consumptionTaxValue', 'increaseRemunerationResource', 'settlementOrderService',
        function($modalInstance, settlement, increaseRemuneration, $modal, prefectureValue, approvalStatus, passLevel, errorHandler, bootstrapModal, $window, consumptionTaxValue, increaseRemunerationResource, settlementOrderService) {
            var ctrl = this;
            var now = new Date();

            // job-list-controllerから受け渡し
            ctrl.increaseRemuneration = increaseRemuneration;
            ctrl.settlement = settlement;
            //消費税率
            //ctrl.consumptionTaxValue = consumptionTaxValue;
            
            
            // subscriberMessageHistory[応募者とクライアントのメッセージ送受信履歴モーダル]
            ctrl.subscriberMessageHistory = function (subscriber) {
                // 現在のページ番号を取得

                var instance = $modal.open({
                    templateUrl: 'message_details_modal',
                    controller: 'MessageDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        message : function () {
                            return angular.copy(subscriber);
                        }
                    }
                });
            };
            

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
            

            // 報酬増額画面
            ctrl.openEditModal = function () {
                $modal.open({
                    templateUrl: 'edit_add_fee_modal',
                    controller: 'EditAddFeeController as ctrl',
                    size: 'lg',
                    resolve: {
                        increaseRemuneration : function () {
                            return angular.copy(ctrl.increaseRemuneration);
                        }
                    }
                });
            }

            // 取下げ
            ctrl.cancel = function () {
                increaseRemunerationResource.cancel({id:ctrl.increaseRemuneration.id}, function () {
                    bootstrapModal.alert('増額申請を取下げました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();