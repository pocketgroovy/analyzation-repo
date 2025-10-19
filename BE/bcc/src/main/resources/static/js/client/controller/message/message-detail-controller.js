(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('MessageDetailsController',
            ['$scope', '$localStorage', '$sessionStorage', '$modal', 'errorHandler', 'messageResource', 'offerMessageResource','offerMessageSendResource', 'messageReplaceValue', 'messageReplaceValueWithAnchorTag', 'bootstrapModal', '$timeout', '$window', '_', 'fileChecker', 'stringUtil', 'settlementOrderResource', 'modalResolver', 'subscriberResource', 'subscriberStatusForClient', 'offerStatusForClient', 'breakpointValue', 'urlSmallService', 'messageUrlService', 'checkCancelJobResource', 'editClientMessageTemplateService',
            function($scope, $localStorage, $sessionStorage, $modal, errorHandler, messageResource, offerMessageResource,offerMessageSendResource, messageReplaceValue, messageReplaceValueWithAnchorTag, bootstrapModal, $timeout, $window, _, fileChecker, stringUtil, settlementOrderResource, modalResolver, subscriberResource, subscriberStatusForClient, offerStatusForClient, breakpointValue, urlSmallService, messageUrlService, checkCancelJobResource, editClientMessageTemplateService) {
            var ctrl = this;
            ctrl.subscriberStatusForClient = subscriberStatusForClient;
            ctrl.offerStatusForClient = offerStatusForClient;
            ctrl.disableSendMessage = false;

                // デバイス判断
                $(window).on('load resize', function() {
                    var windowWidth = window.innerWidth;
                    if (windowWidth > breakpointValue.pc) {
                        // PCの処理
                        ctrl.device = 'pc';
                    } else {
                        // SPの処理
                        ctrl.device = 'sp';
                    }

                });

            $scope.$storage = $localStorage;
            //ローカルストレージをページに反映
            if($scope.$storage.messageListData != null){
                ctrl.messageListData = $scope.$storage.messageListData;

                $scope.$storage = $localStorage.$default({
                    messageListData: null,
                    searchType: 1
                });
            }

            //【UIリニューアル】初期表示
            ctrl.load = function(){
                // 詳細を取得
                if(ctrl.messageListData && ctrl.messageListData.subscriberId) {
                    messageResource.query({id: ctrl.messageListData.subscriberId}, function(data){
                        ctrl.messageDetail = data;
                        // PDFかチェック
                        for (var i = 0; i < ctrl.messageDetail.length; i++) {
                            ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
                            ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
                        }
                        $timeout(function(){
                        	ctrl.scroll();
                            ctrl.redirectLink(ctrl.messageListData.profileCode)
                        },500)
                    }, function(err){
                        errorHandler.handle(err);
                    });
                } else {
                    offerMessageResource.query({id: ctrl.messageListData.offerId}, function(data){
                        ctrl.messageDetail = data;
                        for (var i = 0; i < ctrl.messageDetail.length; i++) {
                            ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
                            ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
                        }
                        $timeout(function(){
                        	ctrl.scroll();
                            ctrl.redirectLink(ctrl.messageListData.profileCode)
                        },500)

                        //キャスト承認済み＆メッセージスレッド（クライアントがメッセージ画面で表示されているメッセージ）が５件以上の場合、決済を促すポップアップを出す
                        //ポップアップはキャンセル（右上クローズ）で消せるが条件が変わらない限り出続ける
                        if(ctrl.messageListData.job.jobType == 1){
                            if(ctrl.messageListData.subscriberStatus == 8 && ctrl.messageDetail.length >= 5){
                                $modal.open({
                                    templateUrl: 'job_prompt_payment_modal',
                                    controller: 'JobPromptPaymentController as ctrl',
                                    size: 'lg',
                                });
                            }
                        }

                    }, function(err){
                    errorHandler.handle(err);
                    });
                }
                ctrl.checkCancelJob(ctrl.messageListData.job.id, ctrl.messageListData.modelId)
            }
            ctrl.checkCancelJob = function (jobId, modelId) {
                checkCancelJobResource.getPage({ jobId, modelId }, function (data) {
                    ctrl.disableSendMessage = data.jobCancel;
                    ctrl.castMessageCancel = data.castMessageCancel;
                }, function (err) {
                    ctrl.disableSendMessage = false;
                })
            }
            ctrl.redirectLink = function (profileCode) {
                const elements = document.getElementsByClassName('linkId');
                if (elements) {
                    Array.from(elements).forEach((element) => {
                        const url = element.href
                        element.addEventListener('click', () => {
                            if (url.includes('tabReport=true')) {
                                sessionStorage.setItem('tabDraftList', '2');
                            } else {
                                sessionStorage.setItem('tabDraftList', '1');
                            }
                            sessionStorage.setItem('tabJobManager', '4');
                            sessionStorage.setItem('profileCode', `${profileCode}`);
                            sessionStorage.setItem('onReload', 'true');
                            sessionStorage.setItem('displayDetailMode' + ctrl.messageListData.job.id, '2');
                        });
                    });
                }
            }

            ctrl.getVersion = function(){
                if (ctrl.messageListData.subscriberId != null){
                    messageResource.getSubscriberVersion({subscriberId:ctrl.messageListData.subscriberId}, function (data) {
                        ctrl.version = data.version;
                        ctrl.messageListData.subscriberStatus = data.subscriberStatus;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }else {
                    messageResource.getOfferVersion({offerId:ctrl.messageListData.offerId}, function (data) {
                        ctrl.version = data.version;
                        ctrl.messageListData.subscriberStatus = data.status;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }
            }
            
            ctrl.load();
            ctrl.messageReplaceValue = messageReplaceValue;
            ctrl.messageReplaceValueWithAnchorTag = messageReplaceValueWithAnchorTag;
            ctrl.getVersion();

            //【UIリニューアル】応募者ステータス表示編集
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementStatus) {
                var status = subscriberStatus;
                if (settlementStatus == 1) {
                    status = 5;
                }
                return ctrl.subscriberStatusForClient[status];
            }

            ctrl.templateType = editClientMessageTemplateService.templateType;

            ctrl.templateSelect = function(){
                ctrl.message = editClientMessageTemplateService.getMessageTemplate(ctrl.job.templateType, ctrl.messageListData.job.jobName, ctrl.messageListData.subscriberNickname);
            };
            
            // 画像取り消し
            ctrl.removeImage = function() {
                ctrl.img = null;
                document.getElementById("picture").value = "";
                document.getElementById("picture-sp").value = "";
                document.getElementById("upload_imgSP").innerHTML = '';
            }

            // 投稿ボタン
            ctrl.responce = function() {
                ctrl.responceFlag = true;
            }
            ctrl.responceCansel = function() {
                ctrl.responceFlag = false;
            }

            ctrl.isSettlement = function() {
                return ctrl.messageListData.subscriberId!=null ? (ctrl.messageListData.subscriberStatus == 2 &&  ctrl.messageListData.settlementStatus != 0)
                        : ctrl.messageListData.subscriberStatus==10;
            }

            //【UIリニューアル】報酬の増額ボタン制御用
            var subscriberId = ctrl.messageListData.subscriberId != null ? ctrl.messageListData.subscriberId : ctrl.messageListData.offerId;
            messageResource.getIncreaseRemunerationOpenFlag({id: subscriberId,jobType: ctrl.messageListData.job.jobType},
                    function (data) {
                        ctrl.isOpen = data.isopen;
                    }, function (err) {
                        errorHandler.handle(err);
                    }
            );

            //【UIリニューアル】リンクURLテキストボックス制御
            ctrl.displayUrlTextArea = function() {
                if ($('#urlArea').css('display') == 'none') {
                    $('#urlArea').show();
                } else {
                    $('#urlArea').hide();
                }
            }

            //【UIリニューアル】送信
            ctrl.send = function() {
                // replace url with link tag
                ctrl.message = messageUrlService.replaceURLs(ctrl.message);
                //HBLAB 210210525 Validate file
                if (!fileChecker.validateFile(ctrl.img)) {
                    $modal.open({
                        templateUrl: 'job_message_alert_modal',
                        controller: 'AlertModalController as ctrl',
                        size:'max420'
                    });
                    return false;
                }
                bootstrapModal.confirm('メッセージを送信します。よろしいですか？', 'メッセージ送信').result.then(function () {
                    // PDFファイル名難読化
                    if (ctrl.img && fileChecker.isPdf(ctrl.img)) {
                        ctrl.img.changedName = stringUtil.generateRandomString(12);
                        ctrl.img.nameHasChanged = true;
                    }

                    var nowDate = new Date();
                    var request_id = ctrl.messageListData.subscriberId!=null ? ctrl.messageListData.subscriberId : ctrl.messageListData.offerId;
                    ctrl.messageSendData = {
                        clientId : ctrl.messageListData.clientId,
                        senderId : ctrl.messageListData.clientId,
                        receiverId : request_id,
                        subscriberNickname : ctrl.messageListData.subscriberNickname,
                        clientName : ctrl.messageListData.clientName,
                        message : ctrl.message,
                        img: ctrl.img,
                        senderDatetime : nowDate,
                        senderType : 1
                    }
                    if(ctrl.messageListData.subscriberId!=null) {
                        ctrl.messageSendData.subscriberId=request_id;
                        messageResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.load();
                                ctrl.messageSendData = null;
                                ctrl.message = null;
                                ctrl.img = null;
                                angular.element(document.getElementById('picture')).val(null);
                                angular.element(document.getElementById('upload_img')).val(null);
                                $('#upload_img').text()
                                ctrl.scroll();
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    } else {
                        ctrl.messageSendData.offerId=request_id;
                        offerMessageResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.load();
                                ctrl.messageSendData = null;
                                ctrl.message = null;
                                ctrl.img = null;
                                angular.element(document.getElementById('picture')).val(null);
                                angular.element(document.getElementById('upload_img')).val(null);
                                $('#upload_img').text("");
                                ctrl.scroll();
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }
                }, function() {
                    //Modal dismissed
                });
            };

            //【UIリニューアル】案件詳細画面
            ctrl.openDetailPage = function(displayType, job) {
                if (displayType == 1) {
                    $scope.$storage.displayDetailMode = 1;
                } else {
                    $scope.$storage.displayDetailMode = 0;
                }
                $timeout(function(){
                    $window.location.pathname = 'client/job/' + job.jobToken;
                },500)
            };

            //【UIリニューアル】報酬増額画面
            ctrl.openAddFeeModal = function () {
                if (ctrl.disableSendMessage) {
                    return null;
                }
                $modal.open({
                    templateUrl: 'add_fee_modal',
                    controller: 'AddFeeController as ctrl',
                    size: 'lg',
                    resolve: {
                        subscriber : function () {
                            return angular.copy(ctrl.messageListData);
                        },
                        message : function () {
                            return angular.copy(ctrl.messageListData);
                        }
                    }
                });
            };
            
            // 決済詳細画面
            ctrl.openJobAddSettlementDetailModal = function (messageId) {
              ctrl.messageListData.messageId = messageId;
              ctrl.messageListData.nickname = ctrl.messageListData.subscriberNickname;
              $modal.open({
                templateUrl: 'add_settlement_detail_modal',
                controller: 'JobAddSettlementDetailsController as ctrl',
                size: 'lg',
                resolve: {
                  subscriber : function () {
                        return angular.copy(ctrl.messageListData);
                  },
                  job : function () {
                      return angular.copy(ctrl.messageListData.job);
                  },
                  settlement : modalResolver.resolve(function(){
                      if(ctrl.messageListData.job.jobType == 0){
                          return settlementOrderResource.getUpdateCaluculateJob({id : ctrl.messageListData.subscriberId,messageId: messageId});
                      }else{
                          return settlementOrderResource.getUpdateCaluculateOffer({id : ctrl.messageListData.offerId,messageId: messageId});
                      }
                  })
                }
              });
            }

            // 決済内容詳細画面(カード決済しないアカウント用)
            ctrl.openJobAddInvoiceDetailModal = function (messageId) {
                ctrl.messageListData.messageId = messageId;
                ctrl.messageListData.nickname = ctrl.messageListData.subscriberNickname;
                $modal.open({
                    templateUrl: 'add_invoice_detail_modal',
                    controller: 'JobAddInvoiceDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.messageListData.job);
                        },
                        subscriber : function () {
                            return angular.copy(ctrl.messageListData);
                        },
                        settlement : modalResolver.resolve(function(){
                            if(ctrl.messageListData.job.jobType == 0){
                                return settlementOrderResource.getUpdateCaluculateJob({id : ctrl.messageListData.subscriberId,messageId: messageId});
                            }else{
                                return settlementOrderResource.getUpdateCaluculateOffer({id : ctrl.messageListData.offerId,messageId: messageId});
                            }
                        })
                    }
                });
            }

            //【UIリニューアル】決済詳細画面遷移
            ctrl.openJobSettlementDetailModal = function () {
                $modal.open({
                    templateUrl: 'settlement_detail_modal',
                    controller: 'JobSettlementDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.messageListData.job);
                        },
                        settlement : modalResolver.resolve(function(){
                            if(ctrl.messageListData.job.jobType == 0){
                                return settlementOrderResource.getCaluculateJob({id : ctrl.messageListData.job.id});
                            }else{
                                return settlementOrderResource.getCaluculateOffer({id : ctrl.messageListData.job.id});
                            }
                        })
                    }
                });
            }

            //合否判定用のsubscriberを作成
            ctrl.editSubscriber = function() {
                var subscriber = new Object();
                subscriber.id = parseInt(ctrl.messageListData.subscriberId, 10);
                subscriber.subscriberId = parseInt(ctrl.messageListData.subscriberId, 10);
                subscriber.imagePath = ctrl.messageListData.imagePath;
                subscriber.nickname = ctrl.messageListData.subscriberNickname;
                subscriber.subscriberStatus = ctrl.messageListData.subscriberStatus;
                subscriber.subscriberStatusText = ctrl.messageListData.subscriberStatusText;
                subscriber.version = parseInt(ctrl.messageListData.version, 10);
                return subscriber;
            }
            
            // 判定画面
            ctrl.openDecisionModal = function () {
              var subscriber = ctrl.editSubscriber();
              var instance = $modal.open({
                templateUrl: 'subscriber_decision_modal',
                controller: 'SubscriberDecisionController as ctrl',
                size: 'lg',
                resolve: {
                  subscriber : function () {
                    return {
                      subscriber : angular.copy(subscriber),
                      noReload : true
                    }
                  }
                }
              });
              instance.result.then(function(){
                ctrl.load();
              });
            }

            //【UIリニューアル】ステータス更新
            ctrl.openUpdateStatusModal = function() {
                if (!ctrl.subscriberStatus) {
                    bootstrapModal.alert('ステータスが選択されていません');

                } else {
                    var subscriber = ctrl.editSubscriber();
                    subscriber.subscriberStatus = ctrl.subscriberStatus;
                    subscriber.version = ctrl.version;
                    $modal.open({
                        templateUrl: 'job_status_update_modal',
                        controller: 'JobStatusUpdateController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber : function () {
                                return angular.copy(subscriber);
                            },
                            subscriberForm : function () {
                                return angular.copy(null);
                            },
                            status : function () {
                                return angular.copy(ctrl.subscriberStatus);
                            },
                            jobType: function () {
                                return angular.copy(0);
                            }
                        }
                    });
                }
            }

            ctrl.dowloadFile = function (message) {
                window.location.href = window.location.origin + "/download/file/" +  message.id;
            }

            // メッセージ領域をスクロール
            ctrl.scroll = function() {
            	$('#messageArea').animate({scrollTop: $('.messages-detail__body__inner').innerHeight()}, 'fast');
            }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
            }

            $scope.handleFileSP = function(file) {
                if(!$(file).val()) {
                    return;
                }
                $('#upload_imgSP').text($(file).val());
            }
        }
    ]);
})();
