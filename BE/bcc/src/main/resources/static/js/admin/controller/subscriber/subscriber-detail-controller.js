(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SubscriberDetailController',
        ['$modalInstance', 'errorHandler', 'subscriber', '$modal', 'prefectureValue', 'subscriberResource', 'bootstrapModal', '$window', 'subscriberStatus', 'hourValue', 'minValueShort', '$timeout', 'settlementSubscriberResource', '$sce', 'countryValue',
        function($modalInstance, errorHandler, subscriber, $modal, prefectureValue, subscriberResource, bootstrapModal, $window, subscriberStatus, hourValue, minValueShort, $timeout, settlementSubscriberResource, $sce, countryValue) {
            var ctrl = this;
            ctrl.subscriber = subscriber.subscriber;
            ctrl.subscriberStatus = subscriberStatus;
            ctrl.countryValue = countryValue;

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }

            ctrl.openStatusCommentModal = function () {
                var instance = $modal.open({
                    templateUrl: 'working_time_edit_modal',
                    controller: 'SubscriberDecisionController as ctrl',
                    size: 'lg',
                    resolve: {
                        subscriber: function () {
                            return {
                                subscriber: angular.copy(subscriber),
                                noReload: true
                            }
                        }
                    }
                });
                instance.result.then(function () {
                    ctrl.load();
                });
            };

            if(ctrl.subscriber.job.jobType == 0){
                settlementSubscriberResource.getSubscriberAddFee({
                        id: ctrl.subscriber.subscriberId,
                        jobType: ctrl.subscriber.job.jobType
                    },
                    function (data) {
                        console.log(data);
                        ctrl.addFee = data;
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }else{
                settlementSubscriberResource.getSubscriberAddFee({
                        id: ctrl.subscriber.offerId,
                        jobType: ctrl.subscriber.job.jobType
                    },
                    function (data) {
                        console.log(data);
                        ctrl.addFee = data;
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }

            subscriberResource.getSubscriberCountry({
                id: ctrl.subscriber.id,
                jobType: ctrl.subscriber.job.jobType
            },
                function (data) {
                    ctrl.subscriber.country = data.result;
                }, function (err) {
                    errorHandler.handle(err);
                }
            );

            ctrl.nowDate = new Date();
            ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
            
            ctrl.hour = hourValue;
            ctrl.min = minValueShort;

            //時間入力項目の初期値を設定
            ctrl.workEndTimeHour = '0';
            ctrl.workEndTimeMin = '0';
            
            function dateGet(ori){
                // Date型の値を日付・時・分に分解する
                if(ori){
                    var dateData = new Date(ori);
                    return {
                        date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
                        hour:  dateData.getHours(),
                        min: dateData.getMinutes()
                    };
                }
            }

            function dateSet(date,hour,min){
                // 日付・時・分をひとつのDate型の値に纏める
                if(!date) return null;
                return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
            }
            
            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
            }

            ctrl.pageChange = function(path,profileCode){
            	var domain = window.location.hostname;
            	if(domain == "localhost")domain += ":8080";
            	ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
            	$window.open(ctrl.castBijinProfile,"_blank");
            }
            
            var workEndDatetime = dateGet(ctrl.subscriber.workEndDatetime);
            if(workEndDatetime){
                ctrl.workEndDate = new Date(workEndDatetime.date);
                ctrl.workEndTimeHour = String(workEndDatetime.hour);
                ctrl.workEndTimeMin = String(workEndDatetime.min/5);
            }
            
            var moviePass = "/uploaded/subscriber/" + ctrl.subscriber.id + "/" + ctrl.subscriber.movie;
            ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);
            
            ctrl.save = function(){
            	["ctrl.workEndTimeHour", "ctrl.workEndTimeMin"].forEach(function (time) {
                    if(time && time != "null"){
                        time = parseInt(time, 10);
                    }else{
                        time = null;
                    }
                });
                ctrl.subscriber.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
            	var jobType;
            	var id;
            	if(ctrl.subscriber.subscriberId != null){
            		id = ctrl.subscriber.subscriberId;
            		jobType = 0;
            	}else{
            		id = ctrl.subscriber.offerId;
            		jobType = 1;
            	}
            	subscriberResource.updateSubscriber({id: id, jobType: jobType, workEndDatetime: ctrl.subscriber.workEndDatetime.getTime(), remarks: ctrl.subscriber.remarks}, function (data) {
					bootstrapModal.alert('稼働終了日時を登録しました').result.then(function () {
						$window.location.reload();
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
            }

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

            ctrl.redirect = function (videoUrl) {
                $window.open(videoUrl, '_blank');
            };
        }
    ])
    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
      angular.extend(datepickerConfig, {
        showWeeks: false,
        formatDay: 'd'
      });

      angular.extend(datepickerPopupConfig, {
        currentText: '今日',
        clearText: 'クリア',
        closeText: '閉じる'
      });
    }]);
})();