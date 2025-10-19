(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobListController', ['errorHandler', 'jobResource', '$scope', '$modal', '$q', 'approvalStatus', 'bootstrapModal', '$window', 'subscriberResource', 'userMemoResource', 'clientResource',
        function(errorHandler, jobResource, $scope, $modal, $q, approvalStatus, bootstrapModal, $window, subscriberResource, userMemoResource, clientResource) {
            var ctrl = this;

            // var now = new Date();

            // 承認ステータスの読み込み
            ctrl.approvalStatus = approvalStatus;

            //ドメイン名取得
            ctrl.domainNameGet = document.domain;

            ctrl.sarchPublication = {
                    0 : "全て",
                    1 : "申請中",
                    2 : "承認済み",
                    3 : "掲載中",
                    4 : "掲載終了",
                    5 : "否認",
                    6 : "取下げ",
                    7 : "下書き"
            };

            ctrl.searchval = {
            		clientName : null,
            		kanaClientName : null,
            		agentCode : null,
                    jobName : null,
                    jobId : null,
            		requestNum : null
            };

            ctrl.sort = {
                    column : null,
                    value : null
            };

            ctrl.check = {
					nameSelected : null,
					kanaSelected : null,
					agentSelected : null,
                    jobNameSelected : null,
                    jobIdSelected : null
            }

            ctrl.hintForId = {
                    num : /^[0-9０-９]*$/,
                    place : "部分一致"
            }

            // $scope.count = function(job){
            //
            // 	var now = new Date();
            // 	var calc = now.getTime() - job.job.selectionAnnouncement;
            //
            // 	var daysDiff = Math.floor(calc / (1000 * 60 * 60 *24));
            //
            // 	if(daysDiff > 1){
            // 		if(job.job.subscriberCheckStatusApp || job.job.subscriberCheckStatusSub){
            // 			return true;
            // 		}
            // 	}
            // 	return false;
            // }

            ctrl.settlementOrderAccountTypes = {
                0: "合否確定済",
                1: "決済確定済",
                2: "合否確定済"
            };

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
            	jobResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    requestNum : ctrl.searchval.requestNum,
                    clientName : ctrl.searchval.clientName,
                    kanaClientName : ctrl.searchval.kanaClientName,
                    agentCode : ctrl.searchval.agentCode,
                    jobName : ctrl.searchval.jobName,
                    jobId : ctrl.searchval.jobId,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            // 新規登録
            ctrl.openCreateModal = function () {
                $modal.open({
                    templateUrl: 'job_create_modal',
                    controller: 'JobRegisterController as ctrl',
                    size: 'lg',
                    resolve: {
                    	job : function () {
                            return null;
                        }
                    }
                });
            };

            // 詳細画面
            ctrl.openDetailModal = function (job) {
                jobResource.getJobById({id: job.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'job_detail_modal',
                            controller: 'JobDetailController as ctrl',
                            size: 'lg',
                            resolve: {
                                job : function () {
                                    return angular.copy({ ...data });
                                }
                            }
                        });
                    })
            };

            // クライアント詳細画面
            ctrl.openClientDetailModal = function (client) {
                clientResource.get({id: client.id},
                    function (clientData) {
                        userMemoResource.get({userId: client.id},
                            function (data) {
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
                                                info: angular.copy(data.userMemo)
                                            }
                                        }
                                    }
                                });
                            })
                    });
            }

         // 応募者CSV出力
            ctrl.outputCsv = function() {
                subscriberResource.outputCsv({id: "all"}, function (data) {
                    bootstrapModal.alert('応募者CSV出力処理を受け付けました。').result.then();
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            //　検索値設定
            ctrl.setSearchval = function () {
            	ctrl.searchval.requestNum = ctrl.search.requestNum;
            	ctrl.searchval.clientName = ctrl.check.nameSelected ? ctrl.searchText : null;
            	ctrl.searchval.kanaClientName = ctrl.check.kanaSelected ? ctrl.searchText : null;
            	ctrl.searchval.agentCode = ctrl.check.agentSelected ? ctrl.searchText : null;
                ctrl.searchval.jobName = ctrl.check.jobNameSelected ? ctrl.searchText : null;
                ctrl.searchval.jobId = ctrl.check.jobIdSelected ? ctrl.searchText : null;
            }

            // 検索時設定
            ctrl.search = function () {
            	ctrl.setSearchval();
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // 検索時設定 クライアント名
            ctrl.searchClientName = function () {
            	ctrl.setSearchval();
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // ソート時設定
            ctrl.sort = function (sortColumn,value) {
                ctrl.sort.column = sortColumn;
                ctrl.sort.value = value;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // 承認
            ctrl.decision = function (job) {
//                $modal.open({
//                    templateUrl: 'job_decision_modal',
//                    controller: 'JobDecisionController as ctrl',
//                    size: 'lg',
//                    resolve: {
//                        job : function () {
//                            return angular.copy(job);
//                        }
//                    }
//                });
            	ctrl.editData = {
                        id: job.id,
                        approvalStatus: 2,
                        passLevel: parseInt(0),
                        transportationFeeType: job.transportationFeeType,
                        applicantCount: job.applicantCount,
                        recruitmentAgeMin: job.recruitmentAgeMin,
                        recruitmentAgeMax: job.recruitmentAgeMax,
                        appearanceFee: job.appearanceFee,
                        transportationFee: job.transportationFee,
                        recommendLevel: job.recommendLevel,
                        recommendImg: job.recommendImg,
                        recommendRegisterDatetime: job.recommendRegisterDatetime,
                        version: job.version
                    }
            	jobResource.save(ctrl.editData, function (data) {
                    bootstrapModal.alert('ステータスが保存されました').result.then(function () {
                		$window.location.reload();
                    });
            	}, function (err) {
            		errorHandler.handle(err);
            		console.log(err);
            	});

            };

            // 否認画面
            ctrl.denial = function (job) {
                jobResource.getJobById({id: job.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'job_denial_modal',
                            controller: 'JobDenialController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return angular.copy(data);
                                }
                            }
                        });
                    })
            };

            // 取下げ画面
            ctrl.cancel = function (job) {
                jobResource.getJobById({id: job.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'job_cancel_modal',
                            controller: 'JobCancelController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return angular.copy(data);
                                }
                            }
                        });
                    })
            };

            //パスレベル
            ctrl.passLevel = function(job, genre, agency, production) {
                jobResource.getJobById({id: job.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'job_decision_modal',
                            controller: 'JobDecisionController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return angular.copy(data);
                                },
                                offerId: function () {
                                    return angular.copy(null);
                                },
                                genre: function () {
                                    return angular.copy(genre);
                                },
                                agency: function () {
                                    return angular.copy(agency);
                                },
                                production: function () {
                                    return angular.copy(production);
                                },
                                offer: function () {
                                    return angular.copy(data);
                                }
                            }
                        });
                    })
            }

            ctrl.openServiceFeeModal = function(job, client) {
                jobResource.getJobById({id: job.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'service_fee_update_modal',
                            controller: 'ServiceFeeController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return angular.copy(data);
                                },
                                clientType: function () {
                                    return angular.copy(client.typeId);
                                }
                            }
                        });
                    })
            }

            ctrl.changeDiscountNumber = function (cjob) {
                var recruitmentType = 0;
                $modal.open({
                    templateUrl: 'job_change_discount_number_modal',
                    controller: 'JobChangeDiscountNumberController as ctrl',
                    size: 'lg',
                    resolve: {
                        jobId : function () {
                            return angular.copy(cjob.job.id);
                        },
                        jobType : function () {
                            return angular.copy(recruitmentType);
                        },
                        offerName : function () {
                            return angular.copy(cjob.job.jobName);
                        },
                        clientType : function () {
                            return angular.copy(cjob.client.typeId);
                        },
                        discountNumber : function () {
                            return angular.copy(cjob.job.passLevel ? cjob.job.passLevel : 0)
                        }
                    }
                });
            }

            ctrl.checkClientName = function (client) {
                if (client.typeId === 1) {
                    if (client.usageCorporateAbbreviation === 0) {
                        return client.name;
                    }
                    if (client.usageCorporateAbbreviation === 1) {
                        return client.corporateAbbreviation + client.name;
                    }
                    if (client.usageCorporateAbbreviation === 2) {
                        return client.name + client.corporateAbbreviation;
                    }
                }
                if (client.typeId === 3) {
                    return "［P］ " + client.name;
                }
                if (client.typeId === 8) {
                    return "［A］ " + client.name;
                }
            }
        }
    ]);
})();
