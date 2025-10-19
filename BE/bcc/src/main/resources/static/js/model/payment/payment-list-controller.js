(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('PaymentListController',["$scope", "$rootScope" , "paymentListResource", "$filter", "errorHandler", "$window", "$modal",
    function($scope, $rootScope , paymentListResource, $filter ,errorHandler, $window, $modal){
    var ctrl = this;

        ctrl.sortTypes = {
            //値は仮設定
        	0 : "降順",
            1 : "昇順"
        };

    ctrl.search = {
            column : null,
            value : null
    };
    
    //お仕事完了しているかチェック
    ctrl.jobfixCheck = function (job) {
        var check = false;
        if(job.castReportFlag){
        	check = true;
        }
        return check;
    }

    // ページ変換
    // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
    ctrl.load = function () {
    	
    	paymentListResource.getPage({
            number: ctrl.page.number - 1,
            size: ctrl.page.size,
            order: ctrl.sortTypeValue
        }, function (data) {
            ctrl.page = data;
            ctrl.page.number++;
        }, function (err) {
            errorHandler.castUiHandle(err);
        });
    };

    ctrl.getPaymentMonth  = function (jobList,workEndTimeList) {
    	var resultDate = null;
    	workEndTimeList.forEach(function(val,index){
    		if((val.id == jobList.id) && (val.jobType == jobList.jobType)){
                resultDate = new Date(val.workEndDatetime);
    		}
    	})
    	if(resultDate == null){
            resultDate = new Date(jobList.workEndDatetime);
    	}
        return new Date(resultDate.getFullYear(), resultDate.getMonth() + 2, 0);
    }

    // 検索時設定
    ctrl.search = function () {
    	if(ctrl.sortType == 1){
    		ctrl.sortTypeValue = "asc";
    	} else {
    		ctrl.sortTypeValue = "desc";
    	}
        ctrl.page.number = 1;
        ctrl.load();
    };

    // 明細書詳細画面
    ctrl.openPaymentDetail = function (job) {
        if(job.updateOrderFlag){
            $window.location.pathname = '/cast/payment/update/detail/' + job.jobToken + '/' + job.orderId;
        }else{
            $window.location.pathname = '/cast/payment/detail/' + job.jobToken;
        }
    };

	
  }]);
})();
