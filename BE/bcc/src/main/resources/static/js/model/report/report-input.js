(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ReportController',["$scope","$rootScope", '$localStorage', "errorHandler", "$window", "reportResource",
        function($scope, $rootScope, $localStorage, errorHandler, $window, reportResource){
            var ctrl = this;
            $scope.$storage = $localStorage;

            //localStorageに保存されていたものをcontrollerの変数として定義
            if($scope.$storage.job != null){
                ctrl.job = $scope.$storage.job;

                //localStorageを初期化
                $scope.$storage = $localStorage.$default({
                    job: null
                });
            }

            //「実際お仕事した日」のプルダウンの値
            var time = new Date();
            var year = time.getFullYear();
            var month = time.getMonth();
            var day = time.getDate();
            ctrl.operatedYear = year;
            ctrl.operatedMonth = month + 1;
            ctrl.operatedDay = day;
            ctrl.year = [];
            ctrl.month = [];
            ctrl.day = [];
            ctrl.NowYear = year;

            for(var y = year; y >= 1900; y--){
                ctrl.year.push(y);
            }
            for(var m = 1; m <= 12; m++){
                ctrl.month.push(m);
            }
            for(var d = 1; d <= 31; d++){
                ctrl.day.push(d);
            }

            //完了報告を行う
            ctrl.reportPost = function(report){
                if (report !== 'undefined' && report instanceof Object && 'evaluation' in report) {
                   var dateString = ctrl.operatedYear + "-" + (ctrl.operatedMonth < 10 ? '0' + ctrl.operatedMonth : ctrl.operatedMonth) + "-" + (ctrl.operatedDay < 10 ? '0' + ctrl.operatedDay : ctrl.operatedDay);
                   report.operatedDatetime = dateString;
                   if(ctrl.job)report.jobId = ctrl.job.jobToken;
                } else {
                    ctrl.hasError = true;
                    var elem = document.getElementById("star");
                    elem.setAttribute("style", "border:solid 1px red;");
                    return false;
                }

                reportResource.save(report, function (data) {
                    var newReport = data;
                    $window.location.pathname = '/cast/report/confirm/' + newReport.id;
                }, function (err) {
                    errorHandler.castUiHandle(err);
                    console.log(err);
                });
            }

            // 戻る
            ctrl.return = function(){
                $window.history.back();
            }
            
            // 詳細に遷移
            ctrl.jobDetailLink = function() {
            	$window.location = ctrl.job.jobDetailUrl;
            }

            // メッセージに遷移
            ctrl.MessageLink = function() {
            	$window.location = ctrl.job.MessageUrl;
            }

        }])
})();