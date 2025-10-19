(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * メッセージのキャスト一覧
     */
    app.controller('MessageDetailController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', 'fileChecker', 'offerMessageClientResource', 'enterpriseSnsDraftResource', 'messageReplaceValue', 'messageClientResource', 'templateResource', 'castAcknowledgmentResource', '$localStorage', 'urlSmallService', 'messageUrlService', 'messageReplaceValueEnterprise', 'checkCancelJobResource', 'jobWorkingTimeEnterpriseResource',
            function ($scope, $modal, $window, bootstrapModal, errorHandler, fileChecker, offerMessageClientResource, enterpriseSnsDraftResource, messageReplaceValue, messageClientResource, templateResource, castAcknowledgmentResource, $localStorage, urlSmallService, messageUrlService, messageReplaceValueEnterprise, checkCancelJobResource, jobWorkingTimeEnterpriseResource) {

                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                let ctrl = this;
                ctrl.tmp = {};
                ctrl.tmp.unreadMessages = [];

                ctrl.messageReplaceValue = messageReplaceValue;
                ctrl.messageReplaceValueEnterprise = messageReplaceValueEnterprise;
                ctrl.hasUnreadMessage = false;
                ctrl.jobType = message.jobType;
                ctrl.subscriberId = message.subscriberId;
                ctrl.offerId = message.offerId;
                ctrl.jobName = message.jobName;
                ctrl.castName = message.castName;
                ctrl.castImg = message.castImg;
                ctrl.clientName = message.clientName;
                ctrl.jobToken = message.jobToken;
                ctrl.jobId = message.jobId;
                ctrl.userId = message.userId;
                ctrl.disableSendMessage = false;
                ctrl.mileStoneDate = new Date(2023, 9, 1);

                ctrl.messageTemplate = {
                    1 : '【定型文】はい。承知いたしました。',
                    2 : '【定型文】いいえ。今回は参加を控えさせてください。',
                    3 : '【定型文】内容確認いたしました。問題ございません。よろしくお願いいたします。'
                };

                ctrl.load = function () {
                    // 詳細を取得

                    if (ctrl.jobType == 0) {
                        messageClientResource.query({ id: ctrl.subscriberId }, function (data) {
                            ctrl.messageDetail = data;
                            // PDFかチェック
                            for (var i = 0; i < ctrl.messageDetail.length; i++) {
                                ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
                                ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
                            }
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    } else {

                        offerMessageClientResource.getStatus( {id : ctrl.offerId}, function (data) {
                            ctrl.status = data.offerId;
                            if(ctrl.jobType === 1 && (ctrl.status == 7 || ctrl.status == 8) && !ctrl.showNotificationMessage() ){
                                $('#myModal').css('display','block');
                            }
                        }, function (err) {
                            errorHandler.handle(err);
                        });

                        offerMessageClientResource.query({ id: ctrl.offerId }, function (data) {
                            ctrl.messageDetail = data;

                            // PDFかチェック
                            for (var i = 0; i < ctrl.messageDetail.length; i++) {
                                ctrl.messageDetail[i].hasPdf = fileChecker.isPdf(ctrl.messageDetail[i].img);
                                ctrl.messageDetail[i].hasPicture = fileChecker.isPicture(ctrl.messageDetail[i].img);
                            }
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }

                    templateResource.getList( function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    // 原稿一覧を取得
                    ctrl.draftList = []
                    enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.jobId, modelId: ctrl.userId}, function(data){
                        ctrl.draftList = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    ctrl.checkShowDot = function () {
                        if (ctrl.draftList && ctrl.draftList.length !== 0) {
                            const check = ctrl.draftList.some((item) => {
                                return (item.status == 2 || item.status == 3 || item.status == 4) && !item.view
                            })
                            return check;
                        }
                        return false
                    }
                    ctrl.checkCancelJob(message.jobId, ctrl.userId);

                    jobWorkingTimeEnterpriseResource.getDetail({
                            jobId: message.jobId,
                            modelId: ctrl.userId
                        },
                        function (data) {
                            ctrl.workStartDatetime = data.workStartDatetime;
                            ctrl.workEndDatetime = data.workEndDatetime;
                            ctrl.workMeetingDatetime = data.workMeetingDatetime;
                            ctrl.operationStartDatetime = data.operationStartDatetime;
                            ctrl.operationEndDatetime = data.operationEndDatetime;
                            ctrl.meetingDatetime = data.meetingDatetime;
                            ctrl.hasTaxCode = data.hasTaxCode;
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                    );

                    $scope.$watchGroup(['ctrl.workStartDatetime', 'ctrl.operationStartDatetime'], function () {
                        const workStartDate = ctrl.workStartDatetime ? new Date(ctrl.workStartDatetime) : null;
                        if (workStartDate) {
                            workStartDate.setHours(0);
                            workStartDate.setMinutes(0);
                            workStartDate.setSeconds(0);
                            workStartDate.setMilliseconds(0);
                        }

                        const operationStartDate = ctrl.operationStartDatetime ? new Date(ctrl.operationStartDatetime) : null;
                        if (operationStartDate) {
                            operationStartDate.setHours(0);
                            operationStartDate.setMinutes(0);
                            operationStartDate.setSeconds(0);
                            operationStartDate.setMilliseconds(0);
                        }

                        if (!operationStartDate && workStartDate) {
                            if (workStartDate < ctrl.mileStoneDate) {
                                ctrl.showTaxText = true;
                            } else {
                                ctrl.showTaxText = false;
                            }
                        } else if (operationStartDate && workStartDate) {
                            if (operationStartDate < ctrl.mileStoneDate) {
                                ctrl.showTaxText = true;
                            } else {
                                ctrl.showTaxText = false;
                            }
                        }
                    });
                };

                ctrl.checkCancelJob = function (jobId, modelId) {
                    checkCancelJobResource.getPage({ jobId, modelId }, function (data) {
                        ctrl.disableSendMessage = data.jobCancel;
                    }, function (err) {
                        ctrl.disableSendMessage = false;
                    })
                };

                ctrl.showNotificationMessage = function () {
                    var listWarnning = $scope.$storage.disableWarning;

                    if(listWarnning && listWarnning != []){

                        var disableWarning = listWarnning.filter(function(warnning) {
                            if(warnning.id == 'disableWarning' + ctrl.jobToken + ctrl.offerId){
                                return warnning;
                            }
                        });

                        return disableWarning[0] ? disableWarning[0].value : false;

                    }

                }
                
                ctrl.load();    

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function() {
                }

                /**
                 * 送信側かチェック
                 * @param message
                 * @returns {boolean}
                 */
                ctrl.isSender = function(message) {
                    if (message.senderType == 2 || message.senderType == 3) {
                        return true;
                    } else {
                        return false;
                    }
                }

                ctrl.adjustMessageText = function (text) {
                    //テキスト整形
                    if (text != null) {
                        if (text.length > 40) {
                            return text.substr(0, 40) + "...";
                        } else {
                            return text;
                        }
                    } else {
                        return "＊添付ファイル";
                    }
                }

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                ctrl.selectTemplate = function() {
                    ctrl.sendMessage = ctrl.tmp.template;
                }

                ctrl.selectTemplate2 = function(value) {
                    ctrl.sendMessage = value;
                }

                ctrl.removeImage = function() {
                    ctrl.tmp.img = null;
                }

                // 送信
                ctrl.send = function (allError) {
                    //HBLAB 20210330 Handle content type error and max size error

                    if (!fileChecker.validateFile(ctrl.tmp.img)) {
                        $modal.open({
                            templateUrl: 'job_message_alert_modal',
                            controller: 'AlertModalController as ctrl',
                            size:'max420'
                        });
                        return false;
                    }

                    //HBLAB 20210330 End

                    var nowDate = new Date();
                    var request_id = ctrl.subscriberId != 0 ? ctrl.subscriberId : ctrl.offerId;
                    // replace url with link tag
                    ctrl.sendMessage = messageUrlService.replaceURLs(ctrl.sendMessage);
                    ctrl.messageSendData = {
                        clientId: 1,
                        senderId: 1,
                        receiverId: request_id,
                        subscriberNickname: ctrl.castName,
                        clientName: ctrl.clientName,
                        message: ctrl.sendMessage,
                        img: ctrl.tmp.img,
                        senderDatetime: nowDate,
                        senderType: 3,
                        modelId: ctrl.userId,
                        jobId: ctrl.jobId
                    }
                    if (ctrl.subscriberId != 0) {
                        ctrl.messageSendData.subscriberId = request_id;
                        messageClientResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.load();
                                ctrl.messageSendData = null;
                                ctrl.sendMessage = null;
                                ctrl.tmp.img = null;
                                angular.element(document.getElementById('picture')).val(null);
                                angular.element(document.getElementById('upload_img')).val(null);
                                $('#upload_img').text("");
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    } else {
                        ctrl.messageSendData.offerId = request_id;
                        offerMessageClientResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.load();
                                ctrl.messageSendData = null;
                                ctrl.sendMessage = null;
                                ctrl.tmp.img = null;
                                angular.element(document.getElementById('picture')).val(null);
                                angular.element(document.getElementById('upload_img')).val(null);
                                $('#upload_img').text("");
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }
                };

                //【UIリニューアル】リンクURLテキストボックス制御
                ctrl.displayUrlTextArea = function() {
                    if ($('#urlArea').css('display') == 'none') {
                        $('#urlArea').show();
                        $('#urlAreaInsert').show();
                    } else {
                        $('#urlArea').hide();
                        $('#urlAreaInsert').hide();
                    }
                }

                // 報酬増額の回答
                ctrl.updateCastAcknowledgmentFlag = function (messageId, status) {
                    var text = "";
                    if (status == 1) {
                        text = "報酬増額を了承いたします。よろしいですか？";
                    } else {
                        text = "報酬増額を拒否いたします。よろしいですか？";
                    }
                    bootstrapModal.confirm(text, '増額申請への回答').result.then(function () {
                        castAcknowledgmentResource.update({ id: messageId, status: status }, function (data) {
                            bootstrapModal.alert('増額申請に回答しました').result.then(function () {
                                ctrl.load();
                                ctrl.messageSendData = null;
                                ctrl.sendMessage = null;
                                ctrl.tmp.img = null;
                                angular.element(document.getElementById('picture')).val(null);
                                angular.element(document.getElementById('upload_img')).val(null);
                                $('#upload_img').text("");
                            });
                        }, function (err) {
                            errorHandler.castUiHandle(err);
                        });
                    });
                }

                ctrl.addUrl = function() {
                    if (!ctrl.message) {
                        ctrl.message = "";
                    }
                    ctrl.message += ctrl.messageReplaceValue.link.start + ctrl.messageUrl + ctrl.messageReplaceValue.link.end;
                }

                ctrl.addUrlMessage = function(keyCode){
                    if (keyCode == 13) {
                        if (!ctrl.sendMessage) {
                            ctrl.sendMessage = "";
                        }
                        let caret =  ctrl.messageCaret.get;
                        let text = ctrl.sendMessage;

                        if (ctrl.tmp.messageUrl) {
                            if(caret){
                                let former = text.slice(0,caret)
                                let latter = text.slice(caret)
                                ctrl.sendMessage = former + ctrl.messageReplaceValue.link.start + ctrl.tmp.messageUrl + ctrl.messageReplaceValue.link.end + latter;
                            }else{
                                ctrl.sendMessage += ctrl.messageReplaceValue.link.start + ctrl.tmp.messageUrl + ctrl.messageReplaceValue.link.end;
                            }
                        }
                        ctrl.tmp.messageUrl = null;
                        $('#urlArea').hide();
                        $('#urlAreaInsert').hide();
                    }
                }

                ctrl.dowloadFile = function (message) {
                    window.location.href = window.location.origin + "/download/file/" +  message.id;
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }

                ctrl.redirect =  function (url){
                    window.location.pathname = url;
                }
                ctrl.getAddFee = function (message) {
                    if (message.increaseType === 2 || (!ctrl.hasTaxCode || ctrl.showTaxText)) {
                        return message.addFee;
                    }

                    return Math.floor(message.addFee * 1.1)
                }
            }
        ]);
})();
