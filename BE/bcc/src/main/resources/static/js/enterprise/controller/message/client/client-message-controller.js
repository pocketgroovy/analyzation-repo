(function(){
    'use strict';

    let app = angular.module('BijinApp');

    app.controller('ClientMessageController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'enterpriseOfferTypeValueResource', '$localStorage', 'urlSmallService', '$http',
            function($scope, $modal, $window, bootstrapModal, enterpriseOfferTypeValueResource, $localStorage, urlSmallService, $http) {

                let ctrl = this;
                ctrl.page = null;
                ctrl.queryWord = ""; // 検索ワード
                ctrl.sortBy = "0"; // 並び替え
                ctrl.refineTarget = "0"; // 絞り込み
                ctrl.disableWarning = true;
                ctrl.disibleTag = false;

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function(page, queryString) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                    $scope.$storage = $localStorage;
                    if(queryString) {
                        if(queryString.query) ctrl.queryWord = queryString.query;
                        ctrl.sortBy = String(queryString.order);
                        ctrl.refineTarget = String(queryString.refine);
                    }

                }

                //【UIリニューアル】メッセージ編集
                ctrl.adjustMessageText = function (text) {
                    //テキスト整形
                    if (text != null) {
                        if (text.length > 30) {
                            return text.substr(0, 30) + "...";
                        } else {
                            return text;
                        }
                    } else {
                        return "＊添付ファイル";
                    }
                }

                /**
                 * 検索
                 */
                ctrl.search = function () {

                    var searchQueryArray = {
                        "q": ctrl.queryWord,
                        "o": ctrl.sortBy,
                        "r": ctrl.refineTarget
                    }
                    let encodeQuery = ctrl.encodeQueryData(searchQueryArray);
                    if (encodeQuery) encodeQuery = "?" + encodeQuery;
                    $window.location.href = "/enterprise/message-client" + encodeQuery;
                }

                /**
                 * ページ切り替え
                 */
                ctrl.changePagination = function () {
                    var searchQueryArray = {
                        "q": ctrl.queryWord,
                        "o": ctrl.sortBy,
                        "r": ctrl.refineTarget,
                        "p": ctrl.page.number,
                        "s": ctrl.page.size
                    }
                    let encodeQuery = ctrl.encodeQueryData(searchQueryArray);
                    if (encodeQuery) encodeQuery = "?" + encodeQuery;
                    $window.location.href = "/enterprise/message-client" + encodeQuery;
                }

                // 配列をエンコードする
                ctrl.encodeQueryData = function (data) {
                    let encodeQueryList = [];
                    for (let d in data) {
                        if (data[d] != null && data[d] != "") {
                            if (!(encodeURIComponent(d) == "o" && encodeURIComponent(data[d]) == 0)
                                && !(encodeURIComponent(d) == "r" && encodeURIComponent(data[d]) == 0)) {
                                encodeQueryList.push(encodeURIComponent(d) + '=' + encodeURIComponent(data[d]));
                            }
                        }
                    }
                    return encodeQueryList.join('&');
                };

                // hblab add 13/04/2021
                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for(var i = 0 ; i < response.length ; i++){
                        offerType[response[i].value] = response[i].tagName;
                    }
                });

                // 詳細画面
                ctrl.openJobDetailModal = function (message) {
                    $http.get('/enterprise/api/has-tax-code/').then(function (res){
                        ctrl.hasTaxCode = res.data;
                    });
                    $modal.open({
                        templateUrl: 'modal_offer',
                        controller: 'offerNominationDetailController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobId : function () {
                                return angular.copy(message.jobId);
                            },
                            userId : function () {
                                return angular.copy(message.userId);
                            },
                            jobType : function () {
                                return angular.copy(message.jobType);
                            },
                            listOfferType : function () {
                                return angular.copy(offerType);
                            },
                            hasTaxCode : function () {
                                return ctrl.hasTaxCode;
                            }
                        }
                    });
                };

                ctrl.offerStatusLabel = function (status) {
                    switch (status) {
                        case 2:
                        case 4:
                            return "不成立";
                        case 3:
                            return "辞退";
                        case 6:
                            return "回答待ち";
                        case 7:
                            return "キャスト検討中";
                        case 8:
                            return "承諾（選考待ち）";
                        case 9:
                            return "検討中";
                        case 10:
                            return "成立（合格）";
                    }
                }

                ctrl.changePage = function (path) {
                    $window.location.pathname = path;
                };

                ctrl.redirectMessageDetailPage = function (message) {
                    localStorage.setItem('messageDetail', JSON.stringify(message));
                    ctrl.changePage('/enterprise/message-client/message-detail')
                }

                ctrl.redirectOfferDetailPage = function (message) {
                    localStorage.setItem('messageDetail', JSON.stringify(message));
                    ctrl.changePage('/enterprise/message-client/offer-detail')
                }

                /**
                 * メッセージ
                 *
                 * @param userId
                 */
                ctrl.openMessage = function (message) {

                    ctrl.messageChoose = message;
                    ctrl.disableWarning = true;

                    let instance = $modal.open({
                        templateUrl: 'modal_message_client',
                        controller: 'MessageController as ctrl',
                        size: 'max900',
                        resolve: {
                            jobType: function () {
                                return angular.copy(message.jobType);
                            },
                            subscriberId: function () {
                                return angular.copy(message.subscriberId);
                            },
                            offerId: function () {
                                return angular.copy(message.offerId);
                            },
                            jobName: function () {
                                return angular.copy(message.jobName);
                            },
                            castName: function () {
                                return angular.copy(message.castName);
                            },
                            clientName: function () {
                                return angular.copy(message.clientName);
                            },
                            castImg: function () {
                                return angular.copy(message.bmsImageHash1);
                            },
                            jobToken: function () {
                                return angular.copy(message.jobToken);
                            }
                         }
                    });

                    instance.result.then(function () {

                    }, function () {
                        // modalを閉じた時にreload
                        $window.location.reload();
                    })


                };

                ctrl.clickDisibleTag = function () {
                    var disableWarnings =  $scope.$storage.disableWarning
                    if(!disableWarnings || disableWarnings == []){
                        disableWarnings = [];
                    }
                    var obj = { id : 'disableWarning' + ctrl.messageChoose.jobToken + ctrl.messageChoose.offerId , value : ctrl.disibleTag};
                    var oldData = disableWarnings.filter(function(warnning) {
                        if(warnning.id !== 'disableWarning' + ctrl.messageChoose.jobToken + ctrl.messageChoose.offerId){
                            return warnning;
                        }
                    });
                    disableWarnings = oldData;
                    disableWarnings.push(obj);
                    $scope.$storage.disableWarning = disableWarnings;
                };

                ctrl.closeModal = function($event){
                   if( !$event || $('#modalContent').has($event.target).length === 0 ){
                       $('#myModal').css('display','none');
                   }
                };

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                };
                ctrl.calcFee = function(fee, tax) {
                    return Math.floor(fee * (1 + (tax / 100)));
                };
            }

        ]);
})();
