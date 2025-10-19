(function () {
  "use strict";

  var app = angular.module("BijinApp");
  app.controller("CastPaymentStatementDetailController", ['prefectureValue',
    function (prefectureValue) {
      var ctrl = this;
      ctrl.prefectureValue = prefectureValue;
      ctrl.renderPrefecture = function(id){
        const a = ctrl.prefectureValue[id];
        return a;
      }
      ctrl.init = function(data){
        if(data) {
            ctrl.paymentDetail = data.paymentDetail || [];
            ctrl.paymentMonth = data.paymentMonth || {};
            ctrl.client = data.client || {};
            ctrl.organizerBank = data.organizerBank || {}
            ctrl.address0 = ctrl.prefectureValue[ctrl.client.prefectureId]
        } else {
            ctrl.paymentDetail = [];
            ctrl.paymentMonth = {};
            ctrl.client = {};
            ctrl.organizerBank ={};
        }
      };

      ctrl.getpaymentDetails = function () {
        if (ctrl.paymentDetail && ctrl.paymentDetail.length === 0) {
          return [];
        } else if(ctrl.paymentDetail && ctrl.paymentDetail.length < 6){
          return [...ctrl.paymentDetail,{},{},{},{},{},{}].slice(0,6)
        }
        return [...ctrl.paymentDetail];
      };
    },
  ]);
})();
   