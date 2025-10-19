(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SnsDraftListController',
        ['$scope', 'errorHandler', '$modal', '$q', 'draftStatusDisplayValue', 'snsDraftResource', '$window', 'castlistResource', 'inputValidator', 'userMemoResource', 'jobResource', 'clientResource',
            function ($scope, errorHandler, $modal, $q, draftStatusDisplayValue, snsDraftResource, $window, castlistResource, inputValidator, userMemoResource, jobResource, clientResource) {
                var ctrl = this;


                ctrl.searchval = '';
                ctrl.csvOfferId = '';

                ctrl.check = {
                    offerIdSelected: false,
                    offerNameSelected: false,
                    clientNameSelected: false,
                    profileCodeSelected: false,
                    castNameSelected: false
                }
                ctrl.statusSearchValue = ""

                ctrl.searchText = ""

                ctrl.sarchPublication = {
                    '' : "すべて",
                    1 : "未回答",
                    2 : "確認完了",
                    3 : "修正依頼（再提出）",
                    4 : "修正依頼（再提出不要）"
                };

                ctrl.checkInputDownloadCSV = (str) => {
                    const regex = /^[a-zA-Z0-9]+$/;
                    if (regex.test(str) || !str) return true
                    return false
                }

                ctrl.init = function (page, draftTotal, agency, role) {
                    ctrl.page = page;
                    ctrl.draftTotal = draftTotal
                    ctrl.role = role
                    ctrl.agency = agency
                    ctrl.draftStatusDisplayValue = draftStatusDisplayValue

                    ctrl.mapValueStatus = function (status) {
                        return ctrl.draftStatusDisplayValue[status]
                    }
                }

                // ページ変換
                // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
                ctrl.load = function () {
                    var request = {
                        offerId: ctrl.check.offerIdSelected,
                        offerName: ctrl.check.offerNameSelected,
                        clientName: ctrl.check.clientNameSelected,
                        profileCode: ctrl.check.profileCodeSelected,
                        castName: ctrl.check.castNameSelected,
                        searchValue: ctrl.searchText,
                        status: ctrl.statusSearchValue,
                        pageNo: ctrl.page.number - 1
                    }
                    snsDraftResource.getPage(
                        request
                        , function (data) {
                            ctrl.page = data.data;
                            ctrl.page.number++;
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                };

                // 検索時設定
                ctrl.search = function () {
                    ctrl.page.number = 1;
                    ctrl.load();
                };


                // 詳細画面
                ctrl.openClientDetailModal = function (clientId) {
                    clientResource.get({id: clientId},
                        function (clientData) {
                            userMemoResource.get({userId: clientId},
                                function (userMemoData) {
                                    $modal.open({
                                        templateUrl: 'client_detail_modal',
                                        controller: 'ClientDetailController as ctrl',
                                        size: 'lg',
                                        resolve: {
                                            client: function () {
                                                return {
                                                    client: angular.copy(clientData),
                                                    agency: ctrl.agency,
                                                    adminRole: ctrl.role
                                                }
                                            },
                                            userMemo: function () {
                                                return {
                                                    info: angular.copy(userMemoData.userMemo)
                                                }
                                            }
                                        }
                                    });
                                })
                        })

                }

                // 詳細画面
                ctrl.openOfferDetailModal = function (jobId) {
                    jobResource.getJobById({id: jobId},
                        function (data) {
                            $modal.open({
                                templateUrl: 'job_detail_modal',
                                controller: 'JobDetailController as ctrl',
                                size: 'lg',
                                resolve: {
                                    job: function () {
                                        return angular.copy(data);
                                    }
                                }
                            })
                        }
                    )

                };
                // 詳細画面
                ctrl.openDraftDetailModal = function (draft) {
                    snsDraftResource.get({id: draft.id},
                        function (data) {
                            $modal.open({
                                templateUrl: 'draft_detail_modal',
                                controller: 'DraftDetailController as ctrl',
                                size: 'lg',
                                resolve: {
                                    offerId:function () {
                                        return angular.copy(draft.offerId);
                                    } ,
                                    offerName:function () {
                                        return angular.copy(draft.offerName);
                                    } ,
                                    castName:function () {
                                        return angular.copy(draft.castName);
                                    } ,
                                    draft: function () {
                                        return angular.copy(data.data);
                                    },

                                }
                            })

                        })

                };

                ctrl.generateJobId = function (jobId, jobType, typeId) {
                    let startType = "";
                    if(jobType == 0) {
                        if(typeId == 1) {
                            startType = "JB";
                        } else if(typeId == 3) {
                            startType = "PJ";
                        } else if(typeId == 8) {
                            startType = "AJ";
                        }
                    } else if (jobType == 1) {
                        if(typeId == 1) {
                            startType = "OF";
                        } else if(typeId == 3) {
                            startType = "PO";
                        } else if(typeId == 8) {
                            startType = "AO";
                        }
                    }
                    return startType + jobId.toString().padStart(13, '0')
                }

                ctrl.getCsv = function (){
                    var apiUrl = "/admin/sns-post-draft/export-csv?" +
                        "jobId=" + ctrl.csvOfferId

                    window.location.href = apiUrl;
                }

                ctrl.getnumber = function (searchkey){
                    let regex = /\d+/g; // Biểu thức chính quy để tìm các số trong chuỗi
                    let output = searchkey.match(regex);
                    return output && output[0] ? parseInt(output[0]) : "";
                }
            }
        ]);
})();