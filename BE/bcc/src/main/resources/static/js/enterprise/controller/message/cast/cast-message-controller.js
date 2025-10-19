(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * メッセージのキャスト一覧
     */
    app.controller('CastMessageController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'castMessageResource', 'messageReplaceValue', 'urlSmallService',
            function($scope, $modal, $window, bootstrapModal, castMessageResource, messageReplaceValue, urlSmallService) {

                let ctrl = this;
                ctrl.tmp = {};

                ctrl.messageReplaceValue = messageReplaceValue;
                // サーバーの定数から設定
                let basePath;

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function(page, query, order, templates, url) {
                    ctrl.page = page;
                    ctrl.page.number++;
                    ctrl.tmp.query = query;
                    ctrl.sortBy = order;
                    ctrl.templates = templates;
                    basePath = url;
                }

                ctrl.changePagination = function() {
                    $window.location.href = ctrl.makeUrl();
                }

                ctrl.makeUrl = function() {

                    let url = basePath;

                    // page
                    if (ctrl.page.number) {
                        url = url + '?p=' + ctrl.page.number;
                    }

                    // size
                    if (ctrl.page.size) {
                        url = url + '&s=' + ctrl.page.size;
                    }

                    // query
                    if (ctrl.tmp.query) {
                        url = url + '&q=' + ctrl.tmp.query;
                    }

                    // order
                    if (ctrl.sortBy) {
                        url = url + '&o=' + ctrl.sortBy;
                    }

                    return url;
                }

                /**
                 * 検索
                 */
                ctrl.search = function(query) {
                    let url = basePath;
                    if (typeof query !== "undefined" && query !== null && query !== '') {
                         url = url + '?q=' + query;
                    }
                    $window.location.href = url;
                }

                /**
                 * ソート
                 */
                ctrl.sort = function() {
                    $window.location.href = ctrl.makeUrl();
                }

                /**
                 * メッセージ
                 *
                 * @param userId
                 */
                ctrl.openMessage = function(senderId, cast) {

                    castMessageResource.getThread({senderId: senderId, receiverId: cast.userId},
                        function(messages) {

                            let instance = $modal.open({
                                templateUrl: 'message',
                                controller: 'MessageController as ctrl',
                                size: 'max900',
                                resolve: {
                                    cast : function() {
                                        return angular.copy(cast);
                                    },
                                    templates : function() {
                                        return angular.copy(ctrl.templates);
                                    },
                                    messages : function() {
                                        return angular.copy(messages);
                                    },
                                    senderId: function() {
                                        return angular.copy(senderId);
                                    },
                                    receiverId: function() {
                                        return angular.copy(cast.userId);
                                    }
                                }
                            });

                            instance.result.then(function() {

                            }, function() {
                                // modalを閉じた時にreload
                                $window.location.reload();
                            })


                        }, function(err) {

                        })
                }

                ctrl.openSendGroupMessage = function(senderId) {
                    let instance = $modal.open({
                        templateUrl: 'message-send-group',
                        controller: 'MessageSendGroupController as ctrl',
                        size: 'max900',
                        resolve: {
                            senderId: function() {
                                return angular.copy(senderId);
                            },
                            message : function() {
                                return angular.copy();
                            },
                            templates : function() {
                                return angular.copy(ctrl.templates);
                            }
                        }
                    });

                    instance.result.then(
                        // close
                        function() {

                        },
                        // dismiss
                        function() {

                        }
                    )
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }
            }
        ]);
})();
