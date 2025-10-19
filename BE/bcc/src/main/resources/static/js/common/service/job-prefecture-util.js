(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('jobPrefectureUtil', ['prefectureValue', function(prefectureValue) {

        //jobのworkPrefectureIdから稼働地域を取得
        this.getWorkPrefecturesText = function(workPrefectureId) {

            var workPrefecturesText = "";

            var workPrefectureIdArr = workPrefectureId.split(",");
            var workPrefecturesTextList = [];

            for (var i = 0; i < workPrefectureIdArr.length; i++) {
                if (workPrefectureIdArr[i] > 0) {
                    workPrefecturesTextList.push(prefectureValue[i + 1]);
                }
            }

            if (workPrefecturesTextList.length == 47) {
                workPrefecturesText = "全国";
            } else if (workPrefecturesTextList.length > 0) {
                workPrefecturesText = workPrefecturesTextList.join('/');
            }
            return workPrefecturesText;
        }
    }]);
})();