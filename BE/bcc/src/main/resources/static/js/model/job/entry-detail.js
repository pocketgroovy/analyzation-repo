(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('EntryDetailController', ["$scope", "$rootScope", "$localStorage", "$routeParams", "$filter", "$location", "prefectureValue", "passLevel", "$modal", "$window", "$timeout", "offerListResource", "bootstrapModal", "jobUtilService", "castOfferTypeValueResource", '$sce',
        function ($scope, $rootScope, $localStorage, $routeParams, $filter, $location, prefectureValue, passLevel, $modal, $window, $timeout, offerListResource, bootstrapModal, jobUtilService, castOfferTypeValueResource, $sce) {
            var ctrl = this;
            $scope.$storage = $localStorage;

            // hblab add 01/04/2021
            var offerTypeValue = {};
            castOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021

            // HBLAB 20210120 add function control  entry detail page
            ctrl.init = function (job, subscriber,auth) {
                ctrl.cast = subscriber;
                ctrl.job = job;
                ctrl.offerTypeValues = offerTypeValue;
                ctrl.auth = auth;
                var moviePass = "/uploaded/subscriber/" + subscriber.id + "/" + subscriber.movie;
                ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);
            }

            $scope.$watch("ctrl.job", function(){
                //都道府県IDを分割
                if(ctrl.job.workPrefectureId){
                    ctrl.job.workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    ctrl.job.workPrefectureCount = 0
                    ctrl.job.workPrefectureIdList = "";

                    for(var j = 1;j <= 47;j++){
                        if(j != 1) ctrl.job.workPrefectureIdList += " ";
                        ctrl.job["workPrefectureId" + j] = ctrl.job.workPrefectureIdArr[j - 1] > 0 ? true : false;
                        ctrl.job.workPrefectureIdArr[j - 1] == 1 ? ctrl.job.workPrefectureCount += 1 : false ;
                        ctrl.job.workPrefectureIdList += ctrl.job["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
                    }

                    if (ctrl.job.workPrefectureCount == 47) {
                        ctrl.job.workPrefectureIdList = "全国";
                    }
                }
            });

            ctrl.movingJobHistory = function () {
                $window.location = '/cast/history/job/'+ ctrl.job.jobId;
            };

            ctrl.movingHistory = function () {
                $scope.$storage.searchType = 3;
                $window.location = '/cast/history/';
            };

            ctrl.browserDevice = function () {
                var userAgent = navigator.userAgent || navigator.vendor || window.opera;

                // Windows Phone must come first because its UA also contains "Android"
                if (/windows phone/i.test(userAgent)) {
                    return 0;
                }

                if (/Android/i.test(userAgent)) {
                    return 1;
                }

                // iOS detection from: http://stackoverflow.com/a/9039885/177710
                if (/iPad|iPhone|iPod/.test(userAgent) && !window.MSStream) {
                    return 2;
                }

                return -1;
            }
        }]);
})();
