(function(){
	'use strict';

  var app = angular.module('BijinApp');
  app.controller('PaymentDetailController',["$scope","$window","$localStorage", "$timeout",
   function($scope, $window, $localStorage, $timeout){
       var ctrl = this;

       $scope.$storage = $localStorage;

       ctrl.locationOrigin = $window.location.origin;
        ctrl.monthConvert = new Date()
       ctrl.getTaxCost = function (value) {
           return Math.floor(value);
       }
       ctrl.addMonth = function (time,month) {
       ctrl.monthConvert = new Date(time).setMonth(new Date(time).getMonth() + month)
       }

       ctrl.castCost = function (increase) {
            var addFee = 0;
            for (var i=0; i<increase.length; i++) {
                if (increase[i].increaseFlag) {
                    addFee = addFee + increase[i].addFee; //増額
                } else {
                    addFee = addFee + (increase[i].addFee * -1); //減額
                }
            }
            return (ctrl.job.appearanceFee + addFee) - ctrl.getTaxCost(ctrl.job.taxCost);
       }

       //localStorageを初期化
       $scope.$storage = $localStorage.$default({
           job: null
       });

       ctrl.getPaymentMonth = function (date) {
           var resultDate = new Date(date);
           return new Date(resultDate.getFullYear(), resultDate.getMonth() + 2, 0);
       }

       //明細書画面に遷移
       ctrl.detailPage = function () {
           $window.location.pathname =  '/cast/payment/detail/'+ ctrl.job.jobToken;
       };

       //追加報酬画面に遷移
       ctrl.isDetailAddFee = [false, false];
       ctrl.addFeePage = function (index) {
            if (ctrl.isDetailAddFee[index]) {
                 ctrl.isDetailAddFee[index] = false;
            } else {
                 ctrl.isDetailAddFee[index] = true;
            }
       };

       //案件詳細画面に遷移
       ctrl.getJobDetailPage = function () {
           if(ctrl.job.jobType == 1){
               $window.location.pathname =  '/cast/offerDetail/'+ ctrl.job.jobToken;
           }else{
               $window.location.pathname =  '/cast/job/'+ ctrl.job.jobToken;
           }
       };
       
       // 戻る
       ctrl.getPaymentListPage = function () {
    	   $window.location.pathname = '/cast/payment/list';
       }

        //画面遷移
        ctrl.changePage = function (path) {
                $window.location.pathname = path;
        };

       // 完了報告画面
       ctrl.reportCheck = function (job) {
           $scope.$storage.job = job;

           $timeout(function () {
               $window.location.pathname = '/cast/report/';
           },1000);
       };
       
       // 表示報酬計算
       ctrl.calcFee = function(fee,ratio){
     	  if (100 == ratio){
     		  return fee;
     	  } else {
     		  //小数点以下切り捨て
     		  return Math.floor(fee * (ratio / 100));
     	  }
       }

       // CCサービス手数料計算
       ctrl.calcServiceCommission = function(commission, updateOrder) {
    	   var total = 0;
           var updateTotal = 0;

           for (var i = 0; i < updateOrder.length; i++) {
               if (updateOrder[i].increaseFlag) {
                   updateTotal += updateOrder[i].addFee;
               } else {
                   updateTotal -= updateOrder[i].addFee;
               }
           }
           total = commission + (updateTotal / 10);

    	   return total;
       }

  }]);
})();
