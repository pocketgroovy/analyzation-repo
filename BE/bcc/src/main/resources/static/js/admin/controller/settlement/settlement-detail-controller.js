(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('SettlementDetailController',
    ['errorHandler', '$scope', '$modal', '$q', '$modalInstance','settlement', 'consumptionTaxValue', 'bootstrapModal', '$window', 'settlementOrderResource', 'settlementOrderService',
    function(errorHandler, $scope, $modal, $q, $modalInstance, settlement, consumptionTaxValue, bootstrapModal, $window, settlementOrderResource, settlementOrderService) {
      var ctrl = this;

      ctrl.settlement = settlement.settlement;
      ctrl.role = settlement.adminRole;
      //消費税率
      //ctrl.consumptionTaxValue = consumptionTaxValue;
      
      // キャンセル
      ctrl.dismiss = function () {
          $modalInstance.dismiss();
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
          ctrl.settlement.consumptionTaxCost = Math.floor(ctrl.settlement.consumptionTaxCost * (ctrl.consumptionTaxValue[0]));
      }
      ctrl.calculate();

      // 保存
      ctrl.save = function() {
    	  settlementOrderResource.updateSettlementOrderRemarks({id: ctrl.settlement.id, remarks: ctrl.settlement.remarks}, function (data) {
				bootstrapModal.alert('決済情報メモを保存しました。').result.then(function () {
					$window.location.reload();
				});
			}, function (err) {
				errorHandler.handle(err);
				console.log(err);
			});
      };
    }
  ]);
})();