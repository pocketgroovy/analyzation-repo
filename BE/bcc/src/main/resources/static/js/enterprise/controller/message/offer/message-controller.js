(function(){
    'use strict';

    let app = angular.module('BijinApp');

    app.controller('ModalMessageOfferController',
        ['$scope', '$modal', '$window', '$timeout', 'bootstrapModal', 'errorHandler', '$modalInstance', 'messageResource', 'offerMessageResource', 'message', 'messageReplaceValueEnterprise', 'messageReplaceValueWithAnchorTag', 'fileChecker', 'userId', 'editClientMessageTemplateService', 'modalResolver', 'settlementOrderResource', 'stringUtil', 'urlSmallService', 'messageUrlService', '$localStorage', 'checkCancelJobResource',
            function ($scope, $modal, $window, $timeout, bootstrapModal, errorHandler, $modalInstance, messageResource, offerMessageResource, message, messageReplaceValueEnterprise, messageReplaceValueWithAnchorTag, fileChecker, userId, editClientMessageTemplateService, modalResolver, settlementOrderResource, stringUtil, urlSmallService, messageUrlService, $localStorage, checkCancelJobResource) {

                let ctrl = this;
                ctrl.messageListData = message;
                ctrl.userId = userId;
                ctrl.disableSendMessage = false;
                ctrl.messageReplaceValueWithAnchorTag = messageReplaceValueWithAnchorTag;

                localStorage.setItem('messageDetail', JSON.stringify(message));

                ctrl.load = function(){
                    // 詳細を取得
                    if (message.jobType == 0) {
                        ctrl.getMessageList(messageResource, message.subscriberId);
                    } else {
                        ctrl.getMessageList(offerMessageResource, message.offerId);
                    }
                    ctrl.checkCancelJob(message.jobId, message.userId);
                }

                ctrl.checkCancelJob = function (jobId, modelId) {
                    checkCancelJobResource.getPage({ jobId, modelId }, function (data) {
                        ctrl.disableSendMessage = data.jobCancel;
                    }, function (err) {
                        ctrl.disableSendMessage = false;
                    })
                };
                //メッセージの一覧を取得
                ctrl.getMessageList = function(resource, id){
                    resource.query({id: id}, function(data){
                        ctrl.messageDetail = data;
                        
                        // PDFかチェック
                        for (var i = 0; i < ctrl.messageDetail.length; i++) {
                            ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
                            ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
                        }
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    ctrl.getIsOpenFlag(id);
                }

                //メッセージ定型文タイトル取得
                ctrl.templateType = editClientMessageTemplateService.templateType;

                //テンプレート選択
                ctrl.templateSelect = function(){
                    var template = editClientMessageTemplateService.getMessageTemplate(ctrl.job.templateType, ctrl.messageListData.jobName, ctrl.messageListData.castName);
                    ctrl.message = template;
                }

                /**
                * 送信側かチェック
                * @param message
                * @returns {boolean}
                */
                ctrl.isSender = function (messageList) {
                    if (messageList.senderId == ctrl.userId && messageList.senderType == 1) {
                        return true;
                    } else {
                        return false;
                    }
                }

                //「リンクの挿入」用置換テキスト取得
                ctrl.messageReplaceValueEnterprise = messageReplaceValueEnterprise;

                //「リンクの挿入」入力エリア開閉
                ctrl.displayUrlTextArea = function() {
                    if ($('#urlArea').css('display') == 'none') {
                        $('#urlArea').show();
                    } else {
                        $('#urlArea').hide();
                    }
                }

                //リンクの挿入
                ctrl.addUrlMessage = function(keyCode){
                    //Enterキー押下
                    if (keyCode == 13) {
                        if (!ctrl.message) {
                            ctrl.message = "";
                        }
                        let caret =  ctrl.messageCaret.get;
                        let text = ctrl.message;

                        if (!!ctrl.messageUrl) {
                            if(caret){
                                let former = text.slice(0,caret)
                                let latter = text.slice(caret)
                                ctrl.message = former + ctrl.messageReplaceValueEnterprise.link.start + ctrl.messageUrl + ctrl.messageReplaceValueEnterprise.link.end + latter;
                            }else{
                                ctrl.message += ctrl.messageReplaceValueEnterprise.link.start + ctrl.messageUrl + ctrl.messageReplaceValueEnterprise.link.end;
                            }
                        }
                        ctrl.messageUrl = null;
                        $('#urlArea').hide();
                    }
                }

                // 送信
                ctrl.send = function() {
                    // replace url with link tag
                    ctrl.message = messageUrlService.replaceURLs(ctrl.message);
                    // HBLAB 210210525 Validate file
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
                        var request_id = message.jobType == 0 ? message.subscriberId : message.offerId;
                        ctrl.messageSendData = {
                            clientId : ctrl.userId,
                            senderId : ctrl.userId,
                            receiverId : request_id,
                            subscriberNickname : message.castName,
                            clientName : message.clientName,
                            message : ctrl.message,
                            img: ctrl.img,
                            senderDatetime : nowDate,
                            senderType : 1,
                            jobId: message.jobId,
                            modelId: ctrl.userId
                        }
                        if(message.jobType == 0) {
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

                                    $timeout(function(){
                                        ctrl.scroll();
                                    },500)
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

                                    $timeout(function(){
                                        ctrl.scroll();
                                    },500)
                                });
                            }, function (err) {
                                errorHandler.handle(err);
                            });
                        }
                    }, function(err) {
                        errorHandler.handle(err);
                    });
                };

                //報酬増額中フラグ取得
                ctrl.getIsOpenFlag = function(subscriberId) {
                    messageResource.getIncreaseRemunerationOpenFlag({id: subscriberId,jobType: message.jobType},
                        function (data) {
                            ctrl.isOpen = data.isopen;
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                    );
                }

                //増額報酬
                ctrl.openAddFeeModal = function () {
                    ctrl.addFeeForm = new Object();
                    ctrl.addFeeForm.job = new Object();

                    ctrl.addFeeForm.job.appearanceFee = message.appearanceFee;
                    
                    if (message.jobType == 0) {
                        ctrl.addFeeForm.id = message.subscriberId;
                        ctrl.addFeeForm.subscriberId = message.subscriberId;
                        ctrl.addFeeForm.offerId = null;
                    } else {
                        ctrl.addFeeForm.id = message.offerId;
                        ctrl.addFeeForm.subscriberId = null;
                        ctrl.addFeeForm.offerId = message.offerId;
                    }

                    $modal.open({
                        templateUrl: 'modal_increase',
                        controller: 'AddFeeController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber : function () {
                                return angular.copy(ctrl.addFeeForm);
                            },
                            message : function () {
                                return angular.copy(ctrl.addFeeForm);
                            }
                        }
                    });
                };

                //決済後の増額決済詳細画面遷移（カード以外）
                ctrl.openJobAddInvoiceDetailModal = function (messageId) {
                    let subscriber = new Object();
                    subscriber.messageId = messageId;
                    subscriber.nickname = message.castName;
                    subscriber.profileCode = message.profileCode;

                    let job = new Object();
                    job.jobName = message.jobName;
                    job.jobToken = message.jobToken;

                    $modal.open({
                        templateUrl: 'modal_increase_invoice_detail',
                        controller: 'JobAddInvoiceDetailsController as ctrl',
                        size: 'max600',
                        resolve: {
                            job : function () {
                                return angular.copy(job);
                            },
                            subscriber : function () {
                                return angular.copy(subscriber);
                            },
                            settlement : modalResolver.resolve(function(){
                                if(message.jobType == 0){
                                    return settlementOrderResource.getUpdateCaluculateJob({id : message.subscriberId, messageId: messageId});
                                }else{
                                    return settlementOrderResource.getUpdateCaluculateOffer({id : message.offerId, messageId: messageId});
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
                    subscriber.imagePath = ctrl.messageListData.bmsImageHash1;
                    subscriber.nickname = ctrl.messageListData.castName;
                    subscriber.subscriberStatus = ctrl.status;
                    subscriber.subscriberStatusText = ctrl.messageListData.subscriberStatusText;
                    subscriber.version = parseInt(ctrl.messageListData.subscriberVersion, 10);
                    return subscriber;
                }

                //オファーステータス更新
                ctrl.openUpdateStatusModal = function() {
                    if (!ctrl.status) {
                        bootstrapModal.alert('ステータスが選択されていません');
    
                    } else {
                        var subscriber = ctrl.editSubscriber();
                        
                        $modal.open({
                            templateUrl: 'modal_job_status_update',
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
                                    return angular.copy(ctrl.status);
                                }
                            }
                        });
                    }
                }

                //画像取り消し
                ctrl.removeImage = function() {
                    ctrl.img = null;
                    document.getElementById("picture").value = "";
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                }

                //最新メッセージまでスクロール
                ctrl.scroll = function() {
                    $('#messageArea').animate({scrollTop: $('.offer-cast__message--box__inner').innerHeight()}, 'fast');
                }

                ctrl.load();

                ctrl.dowloadFile = function (message) {
                    window.location.href = window.location.origin + "/download/file/" +  message.id;
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                };
            }
        ]);
})();
