(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('offerNominationDetailController',
        ['$modalInstance', '$window', '$modal', '$timeout', 'jobId', 'userId', 'offerNominationResource', 'offerRecruitmentResource', 'bootstrapModal', 'errorHandler', 'modalResolver', 'jobPrefectureUtil', 'listOfferType', 'jobType', 'urlSmallService' , '$http',
        function($modalInstance, $window,  $modal, $timeout, jobId, userId, offerNominationResource, offerRecruitmentResource, bootstrapModal, errorHandler, modalResolver, jobPrefectureUtil, listOfferType, jobType, urlSmallService, $http) {
            var ctrl = this;
            ctrl.cast = null;
            ctrl.job = null;
            ctrl.nowDate = new Date().getTime();
            ctrl.isEntryPossible = false;

            // modal閉じる
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            };
            $http.get('/enterprise/api/has-tax-code/').then(function (res){
                ctrl.hasTaxCode = res.data;
            });

            if (jobType == 0) {
                offerRecruitmentResource.getSubscriberCastInfo({ jobId: jobId }, function (data) {
                    ctrl.job = data.recruitmentOffer;
                    ctrl.appliedCast = data.appliedCast;
                    ctrl.confirmedCast = data.confirmedCast;

                    // 【都道府県】IDを分割
                    ctrl.setWorkPrefecture();
                    // 依頼主で用意するもの
                    ctrl.setClientPreparation();
                    ctrl.isEntryPossible = ctrl.job.recruitmentEndDatetime > ctrl.nowDate;

                    // slickの実行
                    ctrl.slick();
                    ctrl.checkStartCCInvoice();

                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

            } else {
                // cast情報取得
                offerNominationResource.getofferCastInfo({ jobId: jobId, userId: userId }, function (data) {
                    ctrl.cast = angular.copy(data);
                    delete ctrl.cast.job;
                    ctrl.job = angular.copy(data.job);
                    // 【都道府県】IDを分割
                    ctrl.setWorkPrefecture();
                    // 依頼主で用意するもの
                    ctrl.setClientPreparation();
                    // slickの実行
                    ctrl.slick();
                    ctrl.checkStartCCInvoice();

                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            ctrl.checkStartCCInvoice = function () {
                $http.get('/enterprise/api/get-start-cc-invoice-time').then(function (response){
                    ctrl.startCCInvoiceTime = response.data;
                    if (new Date(ctrl.job.workStartDatetime) < new Date(ctrl.startCCInvoiceTime)) {
                        ctrl.isStartCCInvoice = false;
                    }else{
                        ctrl.isStartCCInvoice = true;
                    }
                });
            };

            ctrl.slick = function () {

                // slick表示
                $timeout(function () {
                    $('.prt-modaloffer__slide').slick({
                        autoplay: true,
                        autoplaySpeed: 5000,
                        arrows: true,
                        dots: true,
                        infinite: true
                    });
                });

            }

            ctrl.setWorkPrefecture = function () {
                if (ctrl.job.workPrefectureId) {
                    var prefTempInit = true;
                    var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    for (var i = 1; i <= 47; i++) {
                        ctrl.job["workPrefectureId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
                        if (prefTempInit) {
                            prefTempInit = ctrl.job["workPrefectureId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                        }
                    }
                    ctrl.job["workPrefectureId0"] = prefTempInit;
                }
            }


            ctrl.setClientPreparation = function () {
                if (ctrl.job.clientPreparation) {
                    var clientPreparationArr = ctrl.job.clientPreparation.split(',');
                    var textArray = [];
                    var etc = false;
                    for (var i = 0; i < clientPreparationArr.length; i++) {
                        var tmp = (parseInt(clientPreparationArr[i]) == 1) ? true : false;
                        if (tmp) {
                            var text = '';
                            if (i == 0) { text = 'その他'; etc = true; }
                            else if (i == 1) { text = 'なし' }
                            else if (i == 2) { text = '衣装'; }
                            else if (i == 3) { text = 'ヘアメイク'; }
                            else if (i == 4) { text = '昼食'; }
                            else if (i == 5) { text = '宿泊施設'; }
                            else if (i == 6) { text = '機材'; }
                            else if (i == 7) { text = 'PA エンジニア'; }
                            else if (i == 8) { text = 'マイク'; }
                            textArray.push(text);
                        }
                    }
                    ctrl.job.clientPreparation = textArray.join('、');
                    ctrl.job.clientPreparationEtc = etc;
                }
            }



            // 稼働都道府県表示
            ctrl.getWorkPrefectures = function(workPrefectureId) {
                var text = "";
                if (workPrefectureId) {
                    text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                };
                return text;
            }

            // オファータイプラベル取得
            ctrl.getOfferTypeLabel = function(type) {
                return listOfferType[type];
            }
            
            // オファー回答
            ctrl.getOffeNominationListPage = function (status) {

                let text = '';
                if(status == 3) {
                    text = '「断る」';
                } else if (status == 7) {
                    text = '「保留してメッセージで確認する」';
                } else if (status == 8) {
                    text = '「受ける」';
                }                
                const offerStatus = parseInt(status, 10);
                bootstrapModal.confirm('オファーを'+ text +'で回答します。よろしいですか？').result.then(function () {
                    offerNominationResource.updateStatus({ id: ctrl.cast.id, status: offerStatus }, function (data) {
                        bootstrapModal.alert('オファーの回答が完了しました').result.then(function () {
                            if (offerStatus == 7) {
                                ctrl.openMessage();
                            } else {
                                $modalInstance.close();
                                $window.location.reload();
                            }
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                });

            };
                        
            
            ctrl.openMessage = function () {

                $modal.open({
                    templateUrl: 'modal_message_client',
                    controller: 'MessageController as ctrl',
                    size: 'max900',
                    resolve: {
                        jobType: function () {
                            return angular.copy(ctrl.job.jobType);
                        },
                        subscriberId: function () {
                            return 0;
                        },
                        offerId: function () {
                            return angular.copy(ctrl.cast.id);
                        },
                        jobName: function () {
                            return angular.copy(ctrl.job.jobName);
                        },
                        castName: function () {
                            return angular.copy(ctrl.cast.receiverName);
                        },
                        clientName: function () {
                            return angular.copy(ctrl.job.clientName);
                        },
                        castImg: function () {
                            return angular.copy(ctrl.cast.modelImage);
                        },
                        jobToken: function () {
                            return angular.copy(ctrl.job.jobToken);
                        },
                        jobId : function () {
                            return angular.copy(jobId);
                        },
                        userId : function () {
                            return angular.copy(userId);
                        },
                    }
                });
            }

            // 指名オファーを断った場合
            ctrl.openOfferRejectModal = function (offer, status) {
                $modal.open({
                    templateUrl: 'modal_offer_reject',
                    controller: 'OfferRejectModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        offer: function () {
                            return angular.copy(offer);
                        },
                        status: function () {
                            return angular.copy(status);
                        }
                    }
                });
            }
            
            // キャスト選択画面
            ctrl.castSelectModal = function () {
                console.log("job", ctrl.job);
                console.log("offerType", listOfferType);
                console.log("modelId", userId);
                console.log("jobId", jobId);
                $modal.open({
                    templateUrl: 'modal_entrycastselec',
                    controller: 'OfferEntryCastSelectController as ctrl',
                    size: 'max900',
                    resolve: {
                        job: function () {
                            return angular.copy(ctrl.job);
                        },
                        offerType: function () {
                            return angular.copy(listOfferType);
                        },
                        modelId : function () {
                            return angular.copy(userId);
                        },
                        jobId : function () {
                            return angular.copy(jobId);
                        }
                    }

                });
            }

            ctrl.changeUrlImageToIcon = function(url){
                return urlSmallService.changeUrlImageToIcon(url);
            }

            ctrl.calcFee = function(fee, tax) {
                return Math.floor(fee * (1 + (tax / 100)));
            };
        }
    ]);
})();
