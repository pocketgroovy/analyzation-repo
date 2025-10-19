(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.directive('customOnChange', function() {
        return {
            restrict: 'A',
            link: function (scope, element, attrs) {
                var onChangeFunc = scope.$eval(attrs.customOnChange);
                element.bind('change', onChangeFunc);
            }
        };
    });
    app.controller('OfferEntryCastSuggestionController',
        ['$scope', '$modal', '$modalInstance', 'cast', 'job', 'castRecommendResource', '$timeout', 'hourValue', 'minValue', 'offerTypeValue', 'bootstrapModal','jobPrefectureUtil', '$window', 'urlSmallService',
            function ($scope, $modal, $modalInstance, cast, job, castRecommendResource, $timeout, hourValue, minValue, offerTypeValue, bootstrapModal,jobPrefectureUtil, $window, urlSmallService) {
                let ctrl = this;

                $scope.uploadFile = function(){
                    var fileSize = event.target.files[0].size;
                    if(this.name ==='movie'){
                        ctrl.movieIsOverSize = fileSize > 41943040;
                        ctrl.movieIsEmpty = false;
                    }else if(this.name ==='image1'){
                        ctrl.image1IsOverSize = fileSize > 5242880;
                        ctrl.image1IsEmpty = false;
                    }else if(this.name ==='image2'){
                        ctrl.image2IsOverSize = fileSize > 5242880;
                        ctrl.image2IsEmpty = false;
                    }
                    ctrl.validate();

                };

                ctrl.isConfirming = false;
                ctrl.cast = cast;
                ctrl.job = job;
                ctrl.hour = hourValue;
                ctrl.min = minValue;
                ctrl.recommend = {workStartTimeMin: '0', workEndTimeMin: '0'};
                ctrl.offerTypeValues = offerTypeValue;
                ctrl.nowDate = new Date()
                ctrl.nowDate =new Date(ctrl.nowDate.getFullYear(), ctrl.nowDate.getMonth(), ctrl.nowDate.getDate(), 0, 0, 0);
                castRecommendResource.get({jobId: ctrl.job.id, modelId: cast.userId}, function (castData) {
                    ctrl.castDetail = castData.cast;
                    ctrl.jobDetail = castData.job;
                    ctrl.clientDetail = castData.client;
                    ctrl.logo = castData.logo;
                    ctrl.recommend.introduction = ctrl.castDetail.myAppeal;
                });

                ctrl.isEmptyIntroduction = false;
                ctrl.isEmptyRequireRecommend = true;
                ctrl.isEmptyRequireJob = true;
                ctrl.workTimeCommentIsEmpty = false;
                ctrl.contractTimeCommentIsEmpty = false;
                ctrl.appearanceFeeCommentIsEmpty = false;
                ctrl.image1IsOverSize = false;
                ctrl.image2IsOverSize = false;
                ctrl.movieIsOverSize = false;
                ctrl.movieIsEmpty = true
                ctrl.image1IsEmpty = true;
                ctrl.image2IsEmpty = true;
                ctrl.freeAnswer1IsEmpty = true;
                ctrl.freeAnswer2IsEmpty = true;
                ctrl.freeAnswer3IsEmpty = true;
                ctrl.freeAnswer4IsEmpty = true;
                ctrl.freeAnswer5IsEmpty = true;
                ctrl.validateForm = false;
                ctrl.option = 0;

                ctrl.getWorkPrefectures = function(workPrefectureId) {
                    var text = "";
                    if (workPrefectureId) {
                        text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                    }
                    return text;
                }

                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };

                ctrl.confirm = function () {
                    // if (ctrl.validate()) {
                        ctrl.isConfirming = true;
                    // }
                };

                ctrl.back = function () {
                    ctrl.isConfirming = false;
                };

                ctrl.validate = function () {

                    if (!ctrl.recommend.introduction) {
                        ctrl.isEmptyIntroduction = true;
                    } else {
                        ctrl.isEmptyIntroduction = false;
                    }

                    if (!ctrl.recommend.workStartDate &&
                        !ctrl.recommend.workEndDate &&
                        !ctrl.recommend.contractStartTime &&
                        !ctrl.recommend.contractEndTime &&
                        !ctrl.recommend.appearanceFee &&
                        !ctrl.recommend.otherComment) {
                        ctrl.isEmptyRequireRecommend = true;
                    } else {
                        ctrl.isEmptyRequireRecommend = false;
                    }

                    if ((ctrl.jobDetail.picture1Caption && ctrl.image1IsEmpty) ||
                        (ctrl.jobDetail.picture2Caption && ctrl.image2IsEmpty) ||
                        // (ctrl.jobDetail.movieCaption && ctrl.movieIsEmpty) ||
                        (ctrl.jobDetail.freeQuestion1 && !ctrl.recommend.freeAnswer1) ||
                        (ctrl.jobDetail.freeQuestion2 && !ctrl.recommend.freeAnswer2) ||
                        (ctrl.jobDetail.freeQuestion3 && !ctrl.recommend.freeAnswer3) ||
                        (ctrl.jobDetail.freeQuestion4 && !ctrl.recommend.freeAnswer4) ||
                        (ctrl.jobDetail.freeQuestion5 && !ctrl.recommend.freeAnswer5)) {
                        ctrl.isEmptyRequireJob = true;
                    } else {
                        ctrl.isEmptyRequireJob = false;
                    }

                    if ((ctrl.recommend.workStartDate || ctrl.recommend.workEndDate) && !ctrl.recommend.workTimeComment) {
                        ctrl.workTimeCommentIsEmpty = true;
                    } else {
                        ctrl.workTimeCommentIsEmpty = false;
                    }

                    if ((ctrl.recommend.contractStartTime || ctrl.recommend.contractEndTime) && !ctrl.recommend.contractComment) {
                        ctrl.contractTimeCommentIsEmpty = true;
                    } else {
                        ctrl.contractTimeCommentIsEmpty = false;
                    }

                    if (ctrl.recommend.appearanceFee && !ctrl.recommend.appearanceFeeComment) {
                        ctrl.appearanceFeeCommentIsEmpty = true;
                    } else {
                        ctrl.appearanceFeeCommentIsEmpty = false;
                    }

                    if (ctrl.jobDetail.freeQuestion1 && !ctrl.recommend.freeAnswer1) {
                        ctrl.freeAnswer1IsEmpty = true;
                    } else {
                        ctrl.freeAnswer1IsEmpty = false;
                    }
                    if (ctrl.jobDetail.freeQuestion2 && !ctrl.recommend.freeAnswer2) {
                        ctrl.freeAnswer2IsEmpty = true;
                    } else {
                        ctrl.freeAnswer2IsEmpty = false;
                    }
                    if (ctrl.jobDetail.freeQuestion3 && !ctrl.recommend.freeAnswer3) {
                        ctrl.freeAnswer3IsEmpty = true;
                    } else {
                        ctrl.freeAnswer3IsEmpty = false;
                    }
                    if (ctrl.jobDetail.freeQuestion4 && !ctrl.recommend.freeAnswer4) {
                        ctrl.freeAnswer4IsEmpty = true;
                    } else {
                        ctrl.freeAnswer4IsEmpty = false;
                    }
                    if (ctrl.jobDetail.freeQuestion5 && !ctrl.recommend.freeAnswer5) {
                        ctrl.freeAnswer5IsEmpty = true;
                    } else {
                        ctrl.freeAnswer5IsEmpty = false;
                    }

                    if( ctrl.recommend.workEndDate && ctrl.recommend.workEndDate < ctrl.nowDate){
                        ctrl.isPastWorkEndDate = true;
                    }else{
                        ctrl.isPastWorkEndDate = false;
                    }

                    if(ctrl.recommend.workStartDate && ctrl.recommend.workStartDate < ctrl.nowDate){
                        ctrl.isPastWorkStartDate = true;
                    }else{
                        ctrl.isPastWorkStartDate = false;
                    }

                    if(ctrl.recommend.contractStartTime && ctrl.recommend.contractStartTime < ctrl.nowDate){
                        ctrl.isPastContractStartDate = true;
                    }else{
                        ctrl.isPastContractStartDate = false;
                    }

                    if(ctrl.recommend.contractEndTime  && ctrl.recommend.contractEndTime < ctrl.nowDate){
                        ctrl.isPastContractEndDate = true;
                    }else{
                        ctrl.isPastContractEndDate = false;
                    }

                    if(ctrl.recommend.contractEndTime &&
                        ctrl.recommend.contractStartTime &&
                        ctrl.recommend.contractEndTime < ctrl.recommend.contractStartTime){
                        ctrl.isSwapContractDate = true;
                    }else {
                        ctrl.isSwapContractDate = false;
                    }

                    if (ctrl.recommend.workEndDate &&
                        ctrl.recommend.workStartDate &&
                        ctrl.recommend.workEndDate < ctrl.recommend.workStartDate){
                        ctrl.isSwapWorkDate = true;
                    }else{
                        ctrl.isSwapWorkDate = false;
                    }

                    $scope.$watch('ctrl.option', function (value) {
                        if (value === 1) {
                            ctrl.movieIsOverSize = false;
                        }
                        if (ctrl.isEmptyIntroduction ||
                            ctrl.isEmptyRequireRecommend ||
                            ctrl.isEmptyRequireJob ||
                            ctrl.workTimeCommentIsEmpty ||
                            ctrl.contractTimeCommentIsEmpty ||
                            ctrl.appearanceFeeCommentIsEmpty ||
                            ctrl.image1IsOverSize ||
                            ctrl.image2IsOverSize ||
                            ctrl.movieIsOverSize ||
                            ctrl.freeAnswer1IsEmpty ||
                            ctrl.freeAnswer2IsEmpty ||
                            ctrl.freeAnswer3IsEmpty ||
                            ctrl.freeAnswer4IsEmpty ||
                            ctrl.freeAnswer5IsEmpty ||
                            ctrl.isPastWorkEndDate ||
                            ctrl.isPastWorkStartDate ||
                            ctrl.isPastContractStartDate ||
                            ctrl.isPastContractEndDate ||
                            ctrl.isSwapContractDate ||
                            ctrl.isSwapWorkDate ||
                            (ctrl.jobDetail.movieCaption && ctrl.option === 1 && ctrl.invalidVideoUrl) ||
                            (ctrl.jobDetail.movieCaption && ctrl.option === 1 && !ctrl.videoUrl) ||
                            (ctrl.jobDetail.movieCaption && ctrl.option === 0 && (!ctrl.recommend.movie || ctrl.movieIsOverSize))

                        ) {
                            ctrl.validateForm = false;
                        } else {
                            ctrl.validateForm = true;
                        }
                    });

                };

                ctrl.datePicker = function ($event, openFlag) {
                    // カレンダーUIの設定
                    $event.preventDefault();
                    $event.stopPropagation();
                    $timeout(function () {
                        ctrl[openFlag] = !ctrl[openFlag];
                    });
                };

                ctrl.sendCastRecommend = function () {
                    ctrl.recommend.jobId = ctrl.jobDetail.id;
                    ctrl.recommend.modelId = ctrl.castDetail.userId;
                    ctrl.recommend.workStartTime = ctrl.recommend.workStartDate !== undefined ? new Date(ctrl.recommend.workStartDate.setHours(ctrl.recommend.workStartTimeHour, ctrl.recommend.workStartTimeMin)) : null;
                    ctrl.recommend.workEndTime = ctrl.recommend.workEndDate !== undefined ? new Date(ctrl.recommend.workEndDate.setHours(ctrl.recommend.workEndTimeHour, ctrl.recommend.workEndTimeMin)) : null;
                    ctrl.recommend.videoUrl = ctrl.videoUrl;
                    castRecommendResource.recommendCast({data: ctrl.recommend}, function (castData) {
                        bootstrapModal.alert("提案を送信しました。", '<b>提案送信完了</b>').result.then(function () {
                            ctrl.dismiss();
                        });

                    }, function (err) {
                        bootstrapModal.alert(err.data.message, '<b>エラーが発生しました</b>').result.then(function () {
                            // $window.location.reload();
                        });
                    });
                }

                ctrl.maxlengthInputFee = function () {
                    if (ctrl.recommend.appearanceFee && ctrl.recommend.appearanceFee.toString().length > 10) {
                        ctrl.recommend.appearanceFee = parseInt(ctrl.recommend.appearanceFee.toString().slice(0,10));
                    }
                }

                ctrl.profile = function (urlCode) {
                    if (urlCode != null) {
                        $window.open("/castlist/" + urlCode, "_blank");
                    }
                };

                ctrl.resetValueImg1 = function () {
                    document.getElementById("image1").value = '';
                };

                ctrl.resetValueImg2 = function () {
                    document.getElementById("imag2").value = '';
                };

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }

                ctrl.openModalVideoSetting = function () {
                    $modal.open({
                        templateUrl: 'modal_setting_video_new',
                        controller: 'SettingVideoController as ctrl',
                        size: 'lg',
                        backdrop: 'static'
                    });
                }

                $scope.$watch('ctrl.option', function(value) {
                        ctrl.videoUrl = null;
                        ctrl.recommend.movie = null;
                });
                $scope.$watchGroup(['ctrl.option', 'ctrl.videoUrl', 'ctrl.recommend.movie'], function() {
                    if (ctrl.option === 1) {
                        if ((ctrl.isValidVideoUrl(ctrl.videoUrl) && !ctrl.containsEmoji(ctrl.videoUrl) && ctrl.videoUrl && !ctrl.containsBlank(ctrl.videoUrl))){
                            ctrl.invalidVideoUrl = false;
                        } else {
                            ctrl.invalidVideoUrl = true;
                        }

                    }
                });

                ctrl.isValidVideoUrl = function (videoUrl) {
                    const urlRegex = /^(http|https):\/\//;
                    if (videoUrl === '' || urlRegex.test(videoUrl)) {
                        return true;
                    }
                    return false;
                };

                ctrl.containsEmoji = function (str) {
                    return /(?:[\u2700-\u27bf]|(?:\ud83c[\udde6-\uddff]){2}|[\ud800-\udbff][\udc00-\udfff]|[\u0023-\u0039]\ufe0f?\u20e3|\u3299|\u3297|\u303d|\u3030|\u24c2|\ud83c[\udd70-\udd71]|\ud83c[\udd7e-\udd7f]|\ud83c\udd8e|\ud83c[\udd91-\udd9a]|\ud83c[\udde6-\uddff]|\ud83c[\ude01-\ude02]|\ud83c\ude1a|\ud83c\ude2f|\ud83c[\ude32-\ude3a]|\ud83c[\ude50-\ude51]|\u203c|\u2049|[\u25aa-\u25ab]|\u25b6|\u25c0|[\u25fb-\u25fe]|\u00a9|\u00ae|\u2122|\u2139|\ud83c\udc04|[\u2600-\u26FF]|\u2b05|\u2b06|\u2b07|\u2b1b|\u2b1c|\u2b50|\u2b55|\u231a|\u231b|\u2328|\u23cf|[\u23e9-\u23f3]|[\u23f8-\u23fa]|\ud83c\udccf|\u2934|\u2935|[\u2190-\u21ff])/.test(
                        str
                    )
                }

                ctrl.containsBlank = function (str) {
                    return str.includes(' ');
                }

            }
        ])    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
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
