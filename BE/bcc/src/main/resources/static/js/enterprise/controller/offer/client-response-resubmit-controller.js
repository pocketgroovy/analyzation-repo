(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ResponseResubmitController',
        ['$scope', '$timeout', '$modalInstance', 'job', 'draftDetail', '$modal', 'enterpriseSnsDraftResource', '$window', 'hourValue', 'minValueShort', 'bootstrapModal', 'consumptionTaxValue', 'subscriber', 'settlementOrderService',
        function($scope, $timeout, $modalInstance, job, draftDetail, $modal, enterpriseSnsDraftResource, $window, hourValue, minValueShort, bootstrapModal, consumptionTaxValue, subscriber, settlementOrderService) {
            var ctrl = this;
            
            ctrl.hour = hourValue;
            ctrl.min = minValueShort;
            ctrl.contentEditRequest;
            ctrl.workStartDate;
            ctrl.workEndDate;

            ctrl.workStartTimeHour = '0';
            ctrl.workStartTimeMin = '0';
            ctrl.workEndTimeHour = '0';
            ctrl.workEndTimeMin = '0';
            ctrl.nowDate = new Date();
            ctrl.workEndMaxDate = null;
            ctrl.workEndMinDate = new Date();
            ctrl.workStartMaxDate = null;
            ctrl.workStartMinDate = new Date();
            ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
            
            //job-list-controllerから受け渡し
            ctrl.job = job;
            ctrl.subscriber = subscriber;
            ctrl.draftDetail = draftDetail;

            ctrl.checkNumber = function (value) {
                if (parseInt(value) < 10) return "0" + value
                return value
            }

            ctrl.checkDisable = function () {
                if (moment(ctrl.workStartDate).format('YYYY/MM/DD') < moment(ctrl.nowDate).format('YYYY/MM/DD') || 
                    moment(ctrl.workEndDate).format('YYYY/MM/DD') < moment(ctrl.nowDate).format('YYYY/MM/DD') ||
                    `${moment(ctrl.workStartDate).format('YYYY-MM-DD')} ${ctrl.checkNumber(ctrl.workStartTimeHour)}:${ctrl.min[ctrl.workStartTimeMin]}:00` > `${moment(ctrl.workEndDate).format('YYYY-MM-DD')} ${ctrl.checkNumber(ctrl.workEndTimeHour)}:${ctrl.min[ctrl.workEndTimeMin]}:00`) return true
                return false
            }
            
            ctrl.submit = function () {
                bootstrapModal.confirm('メッセージを送信します。よろしいですか？', 'メッセージ送信').result.then(function () {
                    const data = {
                        draftId: ctrl.draftDetail.snsPostDraftId,
                        requestStartTime: `${moment(ctrl.workStartDate).format('YYYY-MM-DD')} ${ctrl.checkNumber(ctrl.workStartTimeHour)}:${ctrl.min[ctrl.workStartTimeMin]}:00`,
                        requestEndTime: `${moment(ctrl.workEndDate).format('YYYY-MM-DD')} ${ctrl.checkNumber(ctrl.workEndTimeHour)}:${ctrl.min[ctrl.workEndTimeMin]}:00`,
                        contentEditRequest: ctrl.contentEditRequest
                    }
                    enterpriseSnsDraftResource.clientResponseResubmit(data, function (data) {
                        if (data.data) {
                            bootstrapModal.alert('修正依頼の送信が完了いたしました。<br />ありがとうございました。').result.then(function () {
                                $modalInstance.close();
                            });
                        } else {
                            bootstrapModal.alert('修正依頼の送信を完了できませんでした。').result.then(function () {
                                $modalInstance.dismiss();
                            });
                        }
                    }, function (err) {
                        bootstrapModal.alert('修正依頼の送信を完了できませんでした。').result.then(function () {
                            // $window.location.reload();
                        });
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            $scope.$watchGroup(['ctrl.workStartDate', 'ctrl.workEndDate'], function (newValue, oldValue) {
            	if(newValue[0] != null){
            		ctrl.workEndMinDate = new Date(newValue[0]);
                    ctrl.workEndMaxDate = new Date(newValue[0]);
                    ctrl.workEndMaxDate.setDate(ctrl.workEndMaxDate.getDate() + 30);
            	}else{
                    ctrl.workEndMaxDate = null;
                    ctrl.workEndMinDate = new Date();
            	}
            	if(newValue[1] != null){
            		ctrl.workStartMinDate = new Date(newValue[1]);
                    ctrl.workStartMaxDate = new Date(newValue[1]);
                    ctrl.workStartMinDate.setDate(ctrl.workStartMinDate.getDate() - 30);
                    if(ctrl.workStartMinDate < new Date()){
                    	ctrl.workStartMinDate = new Date()
                    }
            	}else{
                    ctrl.workStartMaxDate = null;
                    ctrl.workStartMinDate = new Date();
            	}
            	if(ctrl.workStartDate != null && ctrl.workEndDate != null){
            		var dateDiff = ctrl.workEndDate.getTime() - ctrl.workStartDate.getTime();
            		var dayDiff = Math.floor(dateDiff / (1000 * 60 * 60 *24));
            		if(dayDiff >= 31){
            			ctrl.dateDiffError = true;
            		}else{
            			ctrl.dateDiffError = false;
            		}
            	}else{
        			ctrl.dateDiffError = false;
            	}
            });

            ctrl.datePicker = function($event, openFlag){
				// カレンダーUIの設定
				$event.preventDefault();
				$event.stopPropagation();
				$timeout(function () {
					ctrl[openFlag] = !ctrl[openFlag];
				});
			}
        }
    ]).config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
		// カレンダーUIの設定
		angular.extend(datepickerConfig, {
			showWeeks: false,
			formatDay: 'd'
		})

		angular.extend(datepickerPopupConfig, {
			currentText: '今日',
			clearText: 'クリア',
			closeText: '閉じる'
		});
	}]);
})();
