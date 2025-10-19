(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.config(function(blockUIConfig) {
        blockUIConfig.requestFilter = function(config) {
            // If the request starts with '/api/quote' ...
            if(config.url.match(/^\/enterprise\/api\/offer\/entry\/edit($|\/).*/)) {
                return false; // ... don't block it.
            }
        };
    })
    app.controller('OfferEntryInputController', ["$scope", "$rootScope", "$location", "$anchorScroll", "$modalInstance", "prefectureValue", "ageValue", "errorHandler", "$modal", "$window", "offerTypeValue", "blockUI", "bootstrapModal", 'offerEntryInputResource', 'obfuscatedJobId', 'cast', 'urlSmallService',
        function ($scope, $rootScope, $location, $anchorScroll, $modalInstance, prefectureValue, ageValue, errorHandler, $modal, $window, offerTypeValue, blockUI, bootstrapModal, offerEntryInputResource, obfuscatedJobId, cast, urlSmallService) {
            var ctrl = this;

            // end hblab add 01/04/2021
            ctrl.offerTypeValues = offerTypeValue;
            ctrl.ageColumns = ageValue;
            ctrl.confirmFlg = false;
            ctrl.cast = cast;
            ctrl.option = 0;
            //HBLAB 20210209  add default movie
            ctrl.movie = {name : null};

            offerEntryInputResource.getOfferInputPage({
                obfuscatedJobId: obfuscatedJobId,
                profileCode: cast.profileCode
            }, function (data) {
                ctrl.job = data.job;
                if (data.subscriber) {
                    ctrl.subscriber = data.subscriber;
                }

                //都道府県IDを分割
                if (ctrl.job.workPrefectureId) {
                    ctrl.job.workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    ctrl.job.workPrefectureCount = 0
                    ctrl.job.workPrefectureIdList = "";

                    for (var j = 1; j <= 47; j++) {
                        if (j != 1) ctrl.job.workPrefectureIdList += " ";
                        ctrl.job["workPrefectureId" + j] = ctrl.job.workPrefectureIdArr[j - 1] > 0 ? true : false;
                        ctrl.job.workPrefectureIdArr[j - 1] == 1 ? ctrl.job.workPrefectureCount += 1 : false;
                        ctrl.job.workPrefectureIdList += ctrl.job["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
                    }

                    if (ctrl.job.workPrefectureCount == 47) {
                        ctrl.job.workPrefectureIdList = "全国";
                    }
                }


            }, function (err) {
                errorHandler.handle(err);
            });

            ctrl.jobFormModalToggle = function (error1, error2, error3, invalid, subscriber) {

                //Hblab 20210225 check type video
                var movieNames = null;
                if (ctrl.movie === null) {
                        error3 = false;
                } else {
                    movieNames = (ctrl.movie.name && ctrl.movie.name != null) ? ctrl.movie.name.split('.') : null;
                }

                var type = null;
                if (movieNames != null){
                    type = (movieNames.length != 0) ? movieNames[movieNames.length - 1] : null;
                }

                if (error1 || error2) {
                    bootstrapModal.alert('画像サイズが上限を超えています', null, '閉じる').result.then(function () {
                    });
                } else if (error3){
                    bootstrapModal.alert('動画サイズが上限を超えています', null, '閉じる').result.then(function () {
                    });
                } else if (type != null && type != 'mp4' && type !='mov' && type != 'MP4' && type !='MOV') {
                    bootstrapModal.alert('動画の拡張子が指定のものではありません', null, '閉じる').result.then(function () {
                    });
                } else if (invalid  || !ctrl.subscriber.check1 || !ctrl.subscriber.check2 || !ctrl.subscriber.check3 || !ctrl.subscriber.check4 || !ctrl.subscriber.check5) {
                    bootstrapModal.alert('エントリー必須項目が入力されていません', null, '閉じる').result.then(function () {
                    });
                } else if (ctrl.option === 0 && ((movieNames === null) && (ctrl.job.movieCaption != null && ctrl.job.movieCaption != "")) ) {
                    bootstrapModal.alert('エントリー必須項目が入力されていません', null, '閉じる').result.then(function () {
                    });
                } else if (ctrl.option === 1 && (!ctrl.videoUrl || ctrl.videoUrl === '')) {
                    bootstrapModal.alert('エントリー必須項目が入力されていません', null, '閉じる').result.then(function () {
                    });
                } else {
                    ctrl.subscriber.modelId = ctrl.cast.userId;
                    ctrl.subscriber.preview1 = subscriber.case1img ? subscriber.case1img.preview : null;
                    ctrl.subscriber.preview2 = subscriber.case2img ? subscriber.case2img.preview : null;
                    ctrl.subscriber.previewImagePath = ctrl.cast.bmsImageHash1;

                    ctrl.subscriber.picture1 = subscriber.case1img ? subscriber.case1img : null;
                    ctrl.subscriber.picture2 = subscriber.case2img ? subscriber.case2img : null

                    //HBLAB 20210209 add movie upload
                    if (ctrl.movie !== null) {
                        ctrl.subscriber.movie = ctrl.movie.name ? ctrl.movie.name : null;
                    }

                    offerEntryInputResource.offerValidation(subscriber, function (data) {
                        ctrl.confirmFlg = true;
                        var old = $location.hash();
                        $location.hash("entry_sheet");
                        $anchorScroll();
                        $location.hash(old);
                    }, function (err) {
                        ctrl.confirmFlg = false;
                        errorHandler.handle(err);
                    });
                }
            };

            ctrl.getAge = function (date) {
                let age = ctrl.calcAge(date);
                return age;
            }

            ctrl.calcAge = function (date) {

                if (date) {
                    var birth = new Date(date); // ここに誕生日を書いてください
                    var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
                    var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
                    var d2 = ctrl.paddingZero(birth.getDate(), 2);

                    var today = new Date();
                    var y1 = ctrl.paddingZero(today.getFullYear(), 4);
                    var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
                    var d1 = ctrl.paddingZero(today.getDate(), 2);

                    return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000);
                } else {
                    return null
                }
            }

            ctrl.paddingZero = function (num, digit) {
                return ('0000' + num).slice(-1 * digit);
            }

            // 修正する
            ctrl.return = function () {
                ctrl.confirmFlg = false;
                var old = $location.hash();
                $location.hash("entry_sheet");
                $anchorScroll();
                $location.hash(old);
            }

            // 無効
            ctrl.invalid = function (invalid) {
                if (!ctrl.subscriber.check1 || !ctrl.subscriber.check2 || !ctrl.subscriber.check3 || !ctrl.subscriber.check4 || !ctrl.subscriber.check5 || ctrl.isDisabled)  {
                    return true;
                } else {
                    return false;
                }
            }

            // 応募する
            ctrl.save = function (subscriber) {
                ctrl.subscriber.jobId = ctrl.job.jobId;
                ctrl.subscriber.videoUrl = ctrl.videoUrl;
                if (ctrl.movie != null && ctrl.movie.name && ctrl.movie.name != null) {
                    var loading = bootstrapModal.loading('動画をサーバーにアップロードしています。しばらくお待ちください。<br /><div class="cloud-upload"></div><div class="uploading-gif"></div><br/ >アップロードに時間がかかりすぎている場合は<br/>デバイスをWi-Fiネットワークに接続して再度アップロードを行ってください。', '動画アップロード中')
                } else {
                    blockUI.start();
                }
                offerEntryInputResource.edit({subscriber: ctrl.subscriber, movie: ctrl.movie}, function (data) {
                    if (ctrl.movie != null && ctrl.movie.name && ctrl.movie.name != null) {
                        loading.close();
                        bootstrapModal.alert('ご応募ありがとうございました。<br />ただいま、エントリー申請の処理中です。<br/ ><br/ ><b>エントリー完了後にご登録のメールアドレスにお知らせいたします。</b><br/>しばらくお待ち下さい。', 'エントリー申請中').result.then(function () {
                            ctrl.dismiss();
                        });
                    } else {
                        blockUI.stop();
                        bootstrapModal.alert('ご応募ありがとうございました。<br />選考結果発表までしばらくお待ち下さい。', 'エントリー完了').result.then(function () {
                            ctrl.dismiss();
                        });
                    }
                }, function (err) {
                    if (ctrl.movie != null && ctrl.movie.name && ctrl.movie.name != null) {
                        loading.close();
                    } else {
                        blockUI.stop();
                    }
                    errorHandler.handle(err);
                });
            }

            ctrl.cancelPolicy = function () {

                if (localStorage.getItem("ep_cancel_policy") == "true") {
                    ctrl.subscriber.check5 = !ctrl.subscriber.check5;
                } else {

                  let modal = $modal.open({
                    templateUrl: 'modal_cancel_policy',
                    controller: 'CancelPolicyController as ctrl',
                    size: 'max900'
                  });
                  modal.result.then(function () {
                      localStorage.setItem("ep_cancel_policy", true);
                      ctrl.subscriber.check5 = true;
                  }, function () {

                  })
                }

            };

            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            };

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            };

            ctrl.openModalVideoSetting = function () {
                $modal.open({
                    templateUrl: 'modal_setting_video_new',
                    controller: 'SettingVideoController as ctrl',
                    size: 'lg',
                    backdrop: 'static'
                });
            }

            $scope.$watch('ctrl.option', function(value) {
                if (value === 0) {
                    ctrl.videoUrl = null;
                } else {
                    ctrl.movie = null;
                }

            });

            $scope.$watchGroup(['ctrl.option', 'ctrl.videoUrl'], function() {
                if (ctrl.option === 1) {
                    if (ctrl.isValidVideoUrl(ctrl.videoUrl) && !ctrl.containsEmoji(ctrl.videoUrl) && !ctrl.containsBlank(ctrl.videoUrl) && ctrl.videoUrl !== ''){
                        ctrl.isDisabled = false;
                    } else {
                        ctrl.isDisabled = true;
                    }
                } else {
                    ctrl.isDisabled = false;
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

        }]);

})();
