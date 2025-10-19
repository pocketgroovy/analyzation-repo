(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('loginAfterTopController', ['errorHandler','$scope', '$modal', '$q', '$window', 'adminCountResource', 'csvResource', 'bootstrapModal',
        function(errorHandler, $scope, $modal, $q, $window, adminCountResource, csvResource, bootstrapModal) {
            var ctrl = this;
            
            //生年月日用のプルダウンの値
            var time = new Date();
            var year = time.getFullYear();
            var month = time.getMonth();
            ctrl.selectCastYear = year;
            ctrl.selectCastMonth = month + 1;
            ctrl.selectClientYear = year;
            ctrl.selectClientMonth = month + 1;
            ctrl.selectAppointmentYear = year;
            ctrl.selectAppointmentMonth = month + 1;
            var clientFirstChange = false;
            var castFirstChange = false;
            var appointmentFirstChange = false;
            ctrl.year = [];
            ctrl.month = [];
            ctrl.day = [];
            ctrl.NowYear = year;
            

            $scope.$watchGroup(["ctrl.selectCastYear", "ctrl.selectCastMonth"], function(){
                if(ctrl.selectCastYear && ctrl.selectCastMonth){
                	if(castFirstChange){
                		adminCountResource.getCastCount({
                			month: ctrl.selectCastMonth,
                			year: ctrl.selectCastYear
                		}, function (data) {
                			ctrl.count.sumAllMonthlyApplicationCount = data.sumAllMonthlyApplicationCount;
                			ctrl.count.sumAllMonthlyApplicationCastCount = data.sumAllMonthlyApplicationCastCount;
                			ctrl.count.sumAllMonthlyDesignationCount = data.sumAllMonthlyDesignationCount;
                			ctrl.count.sumAllMonthlyDesignationCastCount = data.sumAllMonthlyDesignationCastCount;
                		}, function (err) {
                			errorHandler.handle(err);
                		});
                	}else{
                		castFirstChange = true;
                	}
                }else {
                	
                }
            });

            $scope.$watchGroup(["ctrl.selectClientYear", "ctrl.selectClientMonth"], function(){
                if(ctrl.selectClientYear && ctrl.selectClientMonth){
                	if(clientFirstChange){
	                	adminCountResource.getClientCount({
	    					month: ctrl.selectClientMonth,
	    					year: ctrl.selectClientYear
	    				}, function (data) {
	    					ctrl.count.sumMonthlyClientApplicationCount = data.sumMonthlyClientApplicationCount;
	    					ctrl.count.sumMonthlyClientDesignationCount = data.sumMonthlyClientDesignationCount;
	    					ctrl.count.monthlyOfferClientCount = data.monthlyOfferClientCount;
	    				}, function (err) {
	    					errorHandler.handle(err);
	    				});
                	}else{
                		clientFirstChange = true;
                	}
                }else {
                	
                }
            });
            
            // 起用回数
            $scope.$watchGroup(["ctrl.selectAppointmentYear", "ctrl.selectAppointmentMonth"], function(){
                if(ctrl.selectAppointmentYear && ctrl.selectAppointmentMonth){
                	if(appointmentFirstChange){
	                	adminCountResource.getAppointmentCount({
	    					month: ctrl.selectAppointmentMonth,
	    					year: ctrl.selectAppointmentYear
	    				}, function (data) {
	    					ctrl.count.sumMonthlyAppointment = data.sumMonthlyAppointment;
	    					ctrl.count.sumMonthlyApplicationDesignationEstablishmentCount = data.sumMonthlyApplicationDesignationEstablishmentCount;
	    					ctrl.count.sumMonthlyApplicationEstablishmentCastCount = data.sumMonthlyApplicationEstablishmentCastCount;
	    					ctrl.count.sumMonthlyDesignationEstablishmentCastCount = data.sumMonthlyDesignationEstablishmentCastCount;
	    				}, function (err) {
	    					errorHandler.handle(err);
	    				});
                	}else{
                		appointmentFirstChange = true;
                	}
                }
            });

            /**
             * castCsv出力
             */
            ctrl.castCsv = function() {
                csvResource.castCsv(function (data) {
                    bootstrapModal.alert('CSV出力処理を受け付けました。').result.then();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            ctrl.clientCsv = function() {
                console.log('test');
            }

            ctrl.jobCsv = function() {
                console.log('test');
            }

            ctrl.offer = function() {
                console.log('test');
            }

            ctrl.subscriberCsv = function() {
                console.log('test');
            }

            for(var y = year; y >= 2017; y--){
                ctrl.year.push(y);
            }
            for(var m = 1; m <= 12; m++){
                ctrl.month.push(m);
            }
            
            ctrl.init = function (count) {
                ctrl.count = count;
            }

        }
    ]);
})();
