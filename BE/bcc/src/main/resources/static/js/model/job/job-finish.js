(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('JobFinishController',["$scope", "$location", "errorHandler", "$window", "castOfferTypeValueResource", "prefectureValue",
    function($scope, $location, errorHandler, $window, castOfferTypeValueResource, prefectureValue){
    var ctrl = this;

    // hblab add 01/04/2021
    var offerTypeValue = {};
    castOfferTypeValueResource.query({}, function (response) {
        for(var i = 0 ; i < response.length ; i++){
            offerTypeValue[response[i].value] = response[i].tagName;
        }
    });
    // end hblab add 01/04/2021
    ctrl.offerTypeValues = offerTypeValue;

    // 稼働都道府県表示
    ctrl.getWorkPrefectures = function(workPrefectureId) {
        var prefectureList = workPrefectureId.split(',');
        var prefectures = "";
        var count = 0;
        for (var i = 0; i < prefectureList.length; i++) {
            if (prefectureList[i] == 1) {
                if (count == 0) {
                    prefectures = prefectures + prefectureValue[i + 1];
                } else {
                    prefectures = prefectures + "、" + prefectureValue[i + 1];
                }
                count += 1;
            }
        }
        if (count == 47) {
            return "全国";
        } else {
            return prefectures;
        }
    }

    // お仕事詳細
    ctrl.changeJobDetailPage = function (path, job) {
      $window.location.pathname = path + job.jobId;
    }


    // 画面遷移
    ctrl.changePage = function (path) {
      $window.location.pathname = path;
    }
  }]);
})();