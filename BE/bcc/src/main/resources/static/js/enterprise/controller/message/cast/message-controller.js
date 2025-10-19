(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * メッセージのキャスト一覧
     */
    app.controller('MessageController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', '$modalInstance', 'fileChecker', 'castMessageResource', 'messageReplaceValue', 'cast', 'templates', 'messages', 'senderId', 'receiverId', 'stringUtil', 'urlSmallService', 'messageUrlService',
            function($scope, $modal, $window, bootstrapModal, errorHandler, $modalInstance, fileChecker, castMessageResource, messageReplaceValue, cast, templates, messages, senderId, receiverId, stringUtil, urlSmallService, messageUrlService) {

                let ctrl = this;
                ctrl.tmp = {};
                ctrl.tmp.unreadMessages = [];

                ctrl.cast = cast;
                ctrl.messageReplaceValue = messageReplaceValue;
                ctrl.templates = templates;
                ctrl.messages = messages;
                ctrl.senderId = senderId;
                ctrl.receiverId = receiverId;
                ctrl.hasUnreadMessage = false;

                for (var i = 0; i < ctrl.messages.length; i++) {
                    if (receiverId == ctrl.messages[i].senderUserId && !ctrl.messages[i].hasRead) {
                        ctrl.tmp.unreadMessages.push(ctrl.messages[i].id);
                    }

                    if (ctrl.tmp.unreadMessages.length > 0) {
                        ctrl.hasUnreadMessage = true;
                    }

                    if (ctrl.messages[i].attached) {
                        ctrl.messages[i].hasPdf = fileChecker.isPdf(ctrl.messages[i].attached);
                        ctrl.messages[i].hasPicture = fileChecker.isPicture(ctrl.messages[i].attached);
                    }
                }

                //
                castMessageResource.read({messageIds: ctrl.tmp.unreadMessages}, function (hasRead) {
                    if (hasRead) {
                        // 更新が完了
                    }
                }, function (error) {

                });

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
                    if (message.senderUserId == ctrl.senderId && message.receiverUserId == ctrl.receiverId) {
                        return true;
                    } else if (message.senderUserId == ctrl.receiverId && message.receiverUserId == ctrl.senderId) {
                        return false;
                    } else {
                        return false;
                    }
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function() {
                    $window.location.reload();
                    $modalInstance.dismiss();
                }

                ctrl.selectTemplate = function() {
                    ctrl.sendMessage = ctrl.tmp.template;
                }

                ctrl.removeImage = function() {
                    ctrl.tmp.img = null;
                }

                /**
                 * メッセージ送信
                 */
                ctrl.send = function() {
                    // replace url with link tag
                    ctrl.sendMessage = messageUrlService.replaceURLs(ctrl.sendMessage);

                    bootstrapModal.confirm('メッセージを送信します。よろしいですか？', 'メッセージ送信').result.then(function () {

                        // PDFファイル名難読化
                        if (ctrl.tmp.img && fileChecker.isPdf(ctrl.tmp.img)) {
                            let randomString = stringUtil.generateRandomString(12);
                            ctrl.tmp.img.changedName = randomString;
                            ctrl.tmp.img.nameHasChanged = true;
                        }

                        let nowDate = new Date();
                        ctrl.messageSendData = {
                            senderId : ctrl.senderId,
                            receiverId : ctrl.receiverId,
                            message : ctrl.sendMessage !== null ? ctrl.sendMessage : "",
                            attached: ctrl.tmp.img,
                            createdAt : nowDate,
                            hasRead: false
                        }

                        castMessageResource.edit({senderId: ctrl.senderId, receiverId: ctrl.receiverId, body: ctrl.messageSendData}, function(data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.tmp.img = null;
                                ctrl.sendMessage = "";
                                ctrl.messages = data;
                                $window.location.reload();
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });

                    }, function (err) {
                        errorHandler.handle(err);
                    });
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


                ctrl.addUrl = function() {
                    if (!ctrl.sendMessage) {
                        ctrl.sendMessage = "";
                    }
                    ctrl.sendMessage += ctrl.messageReplaceValue.link.start + ctrl.messageUrl + ctrl.messageReplaceValue.link.end;
                }

                ctrl.addUrlMessage = function(keyCode) {
                    if (keyCode == 13) {
                        if (!ctrl.sendMessage) {
                            ctrl.sendMessage = "";
                        }
                        let caret =  ctrl.messageCaret.get;
                        let text = ctrl.sendMessage;

                        if (ctrl.tmp.messageUrl) {
                            if (caret) {
                                let former = text.slice(0, caret)
                                let latter = text.slice(caret)

                                ctrl.sendMessage = former + ctrl.messageReplaceValue.link.start + ctrl.tmp.messageUrl + ctrl.messageReplaceValue.link.end + latter;
                            } else {
                                ctrl.sendMessage += ctrl.messageReplaceValue.link.start + ctrl.tmp.messageUrl + ctrl.messageReplaceValue.link.end;
                            }
                        }
                        ctrl.tmp.messageUrl = null;
                        $('#urlArea').hide();
                        $('#urlAreaInsert').hide();
                    }
                };

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }
            }
        ]);
})();
