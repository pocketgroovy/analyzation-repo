(function(){
    'use strict';

    let app = angular.module('BijinApp');

    app.controller('OfferMessageController',
        ['$localStorage', '$scope', '$modal', '$window', 'bootstrapModal', 'jobDetailResource','enterpriseOfferTypeValueResource', 'urlSmallService', '$http',
            function($localStorage, $scope, $modal, $window, bootstrapModal, jobDetailResource, enterpriseOfferTypeValueResource, urlSmallService, $http ) {

                let ctrl = this;
                ctrl.page = null;
                ctrl.queryWord = ""; // 検索ワード
                ctrl.status = "0"; // 絞り込み

                $scope.$storage = $localStorage.$default({
                    displayDetailMode: 0
                });

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function(page, queryString, userId) {
                    ctrl.page = page;
                    ctrl.page.number ++;
                    ctrl.userId = userId;
                    if(queryString) {
                        if(queryString.query) ctrl.queryWord = queryString.query;
                        ctrl.status = String(queryString.status);
                    }
                    ctrl.checkStartCCInvoice();
                }
                $http.get('/enterprise/api/has-tax-code/').then(function (res){
                    ctrl.hasTaxCode = res.data;
                });
                ctrl.checkStartCCInvoice = function () {
                    $http.get('/enterprise/api/get-start-cc-invoice-time').then(function (response) {
                        ctrl.startCCInvoiceTime = response.data;
                        if (new Date(ctrl.job.workStartDatetime) < new Date(ctrl.startCCInvoiceTime)) {
                            ctrl.isStartCCInvoice = false;
                        } else {
                            ctrl.isStartCCInvoice = true;
                        }
                    });
                };

                /**
                 * 検索
                 */
                ctrl.search = function () {

                    var searchQueryArray = {
                        "q": ctrl.queryWord,
                        "o": ctrl.status
                    }
                    let encodeQuery = ctrl.encodeQueryData(searchQueryArray);
                    if (encodeQuery) encodeQuery = "?" + encodeQuery;
                    $window.location.href = "/enterprise/message-offer" + encodeQuery;
                }
                
                /**
                 * ページ切り替え
                 */
                ctrl.changePagination = function () {
                    var searchQueryArray = {
                        "q": ctrl.queryWord,
                        "o": ctrl.status,
                        "p": ctrl.page.number,
                        "s": ctrl.page.size
                    }
                    let encodeQuery = ctrl.encodeQueryData(searchQueryArray);
                    if (encodeQuery) encodeQuery = "?" + encodeQuery;
                    $window.location.href = "/enterprise/message-offer" + encodeQuery;
                }

                // 配列をエンコードする
                ctrl.encodeQueryData = function (data) {
                    let encodeQueryList = [];
                    for (let d in data) {
                        if (data[d] != null && data[d] != "") {
                            if (!(encodeURIComponent(d) == "o" && encodeURIComponent(data[d]) == 0)) {
                                encodeQueryList.push(encodeURIComponent(d) + '=' + encodeURIComponent(data[d]));
                            }
                        }
                    }
                    return encodeQueryList.join('&');
                }

                /**
                 * メッセージ
                 *
                 * @param userId
                 */
                ctrl.openMessage = function(message) {

                    let instance = $modal.open({
                        templateUrl: 'modal_message_offer',
                        controller: 'ModalMessageOfferController as ctrl',
                        size: 'max900',
                        resolve: {
                            message: function() {
                                return angular.copy(message)
                            },
                            userId: function() {
                                return angular.copy(ctrl.userId)
                            }
                        }
                    });

                    instance.result.then(function () {

                    }, function () {
                        // modalを閉じた時にreload
                        $window.location.reload();
                    })
                }

                ctrl.closeModal = function($event){
                    if( !$event || $('#modalContent').has($event.target).length === 0 ){
                        $('#myModal').css('display','none');
                    }
                };
                var offerType = {};
                enterpriseOfferTypeValueResource.query({}, function (response) {
                    for (var i = 0; i < response.length; i++) {
                        offerType[response[i].value] = response[i].tagName;
                    }
                });

                // 詳細画面
                ctrl.openJobDetailModal = function (message) {
                    //モーダルオープン時に表示するタブをオファー詳細タブに指定
                    $scope.$storage.displayDetailMode = 0;

                    jobDetailResource.getPage({ jobToken: message.jobToken }, function (data) {

                        let instance = $modal.open({
                            templateUrl: 'modal_offerdetail',
                            controller: 'JobDetailController as ctrl',
                            size: 'max1300',
                            resolve: {
                                jobDetailMap : function () {
                                    return data;
                                },
                                offerType: function () {
                                    return angular.copy(offerType);
                                }
                            }
                        });

                        instance.result.then(function () {

                        }, function () {
                            // modalを閉じた時にreload
                            $window.location.reload();
                        });
    
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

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

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }
            }
        ]);
})();
