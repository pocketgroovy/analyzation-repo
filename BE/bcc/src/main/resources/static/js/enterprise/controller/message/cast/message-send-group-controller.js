(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * メッセージのキャスト一覧
     */
    app.controller('MessageSendGroupController',
        ['$scope', '$modal', '$window', '$modalInstance', 'bootstrapModal', 'errorHandler', 'fileChecker', 'castMessageResource', 'messageReplaceValue', 'templates', 'enterpriseTagsResource', 'senderId', 'stringUtil', 'messageUrlService',
            function($scope, $modal, $window, $modalInstance, bootstrapModal, errorHandler, fileChecker, castMessageResource, messageReplaceValue, templates, enterpriseTagsResource, senderId, stringUtil, messageUrlService) {

                let ctrl = this;
                ctrl.maxFileSize = 10;

                ctrl.tmp = {};
                ctrl.tmp.unreadMessages = [];

                ctrl.selectedAll = false;
                ctrl.selectedTags = {};
                ctrl.profileCodes = '';
                ctrl.sendMessage = '';
                ctrl.messageReplaceValue = messageReplaceValue;
                ctrl.templates = templates;

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function() {
                    enterpriseTagsResource.get(function(tags) {
                        ctrl.tags = tags;
                    }, function(err) {

                    })
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function() {
                    $window.location.reload();
                    $modalInstance.dismiss();
                }

                /**
                 * 【全員】をチェック
                 */
                ctrl.selectAll = function() {
                    // 全員を押した段階でタグは削除
                    ctrl.selectedTags = {};
                }

                /**
                 * タグをチェック
                 */
                ctrl.selectTag = function() {
                    let hasTag = Object.keys(ctrl.selectedTags).find(tagId => ctrl.selectedTags[tagId] === true);
                    if (typeof hasTag !== 'undefined') {
                        ctrl.selectedAll = false;
                    }
                }

                /**
                 * テンプレートを選択
                 */
                ctrl.selectTemplate = function() {
                    ctrl.sendMessage = ctrl.tmp.template;
                }

                /**
                 * 画像を削除
                 */
                ctrl.removeImage = function() {
                    ctrl.removePath();
                    ctrl.tmp.img = null;
                }

                ctrl.clearFile = function() {
                    ctrl.removePath();
                }

                ctrl.removePath = function() {
                    $('#picture').val('');
                }

                ctrl.hasTag = function() {
                    let hasTag = Object.keys(ctrl.selectedTags).find(tagId => ctrl.selectedTags[tagId] === true);
                    return typeof hasTag !== 'undefined' ? true : false;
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
                            id: null,
                            all: ctrl.selectedAll,
                            tagIds: Object.keys(ctrl.selectedTags).filter(key => { return ctrl.selectedTags[key]}),
                            profileCodes: ctrl.profileCodes,
                            message : ctrl.sendMessage,
                            attached: ctrl.tmp.img,
                            hasRead: false,
                            createdAt : nowDate
                        }

                        castMessageResource.sendMultiple({senderId: senderId, body: ctrl.messageSendData},
                            function(data) {
                                //bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                    ctrl.tmp.img = null;
                                    ctrl.sendMessage = "";
                                    ctrl.messages = data;
                                    $window.location.reload();
                                //});
                            },
                            function(err) {
                                errorHandler.handle(err);
                            }
                        );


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
                }


            }
        ]);
})();
