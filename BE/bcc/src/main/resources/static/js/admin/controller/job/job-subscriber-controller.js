(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSubscriberController',
        ['$scope', '$modalInstance', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'prefectureValue', 'job', 'jobSubscriberResource', '$modal', 'subscriberStatus', 'castStatus', 'subscriberResource', 'urlSmallService',
            function ($scope, $modalInstance, errorHandler, $timeout, bootstrapModal, $window, prefectureValue, job, jobSubscriberResource, $modal, subscriberStatus, castStatus, subscriberResource, urlSmallService) {
                var ctrl = this;

                ctrl.dateNow = new Date();
                ctrl.jobId = job.id;
                ctrl.job = job;
                ctrl.subscriberStatus = subscriberStatus;
                ctrl.sortStatus = castStatus[ctrl.job.jobType];

                if (ctrl.job.jobType == 1) {
                    ctrl.subscriberStatusBefore = {
                        6: "未判定",
                        2: "不合格",
                        7: "検討中",
                        8: "合格"
                    };
                    ctrl.subscriberStatusAfter = {
                        8: "合格",
                        7: "検討中",
                        2: "不合格"
                    };
                } else {
                    ctrl.subscriberStatusBefore = {
                        0: "未判定",
                        4: "不合格",
                        3: "検討中",
                        2: "合格"
                    };
                    ctrl.subscriberStatusAfter = {
                        2: "合格",
                        3: "検討中",
                        4: "不合格"
                    };
                }

                //ドメイン名取得
                ctrl.domainNameGet = document.domain;

                jobSubscriberResource.getPage({ id: job.id, number: 0, size: 20 },
                    function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );


                // 応募者一覧を取得する
                ctrl.subscriberSortBtn = function () {
                    ctrl.search.subscriberStatus = ctrl.search.subscriberStatus;
                    ctrl.search.subscriberName = ctrl.search.subscriberName;
                    ctrl.load();
                }

                ctrl.subscriberSearchNameBtn = function () {
                    ctrl.search.subscriberStatus = ctrl.search.subscriberStatus;
                    ctrl.search.subscriberName = ctrl.search.subscriberName;
                    ctrl.load();
                }

                ctrl.clear = function () {
                    ctrl.search.subscriberStatus = null;
                    ctrl.search.subscriberName = null;
                    ctrl.load();
                }

                ctrl.updateSubscribersBtn = function () {
                    jobSubscriberResource.updateStatusByBatch({
                        jobId: job.id,
                        jobType: job.jobType,
                        before: ctrl.update.subscriberStatusBefore,
                        after: ctrl.update.subscriberStatusAfter
                    }, function (data) {
                        ctrl.update.subscriberStatusBefore = null;
                        ctrl.update.subscriberStatusAfter = null;
                        bootstrapModal.alert('ステータスを一括更新しました').result.then(function () {
                            ctrl.load();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                // 不成立詳細モーダル表示
                ctrl.openOfferRejectModal = function (offerReject, castName) {
                    $modal.open({
                        templateUrl: 'reject_detail_modal',
                        controller: 'RejectDetailModalController as ctrl',
                        size: 'lg',
                        resolve: {
                            offerReject: function () {
                                return angular.copy(offerReject);
                            },
                            castName: function () {
                                return angular.copy(castName);
                            }
                        }
                    });
                };

                // ページ変換
                // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
                ctrl.load = function () {
                    jobSubscriberResource.getPage({
                        id: job.id,
                        number: ctrl.page.number - 1,
                        size: ctrl.page.size,
                        sortColumn: ctrl.search.subscriberStatus,
                        subscriberName: ctrl.search.subscriberName
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                };

                // 応募者詳細
                ctrl.openStatusCommentModal = function (subscriber) {
                    var instance = $modal.open({
                        templateUrl: 'subscriber_detail_modal',
                        controller: 'SubscriberDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber: function () {
                                return {
                                    subscriber: angular.copy(subscriber),
                                    noReload: true
                                }
                            }
                        }
                    });
                    instance.result.then(function () {
                        ctrl.load();
                    });
                };

                ctrl.openWorkingTimeDetailModal = function (subscriber, modalName) {
                    $modalInstance.dismiss();
                    var instance = $modal.open({
                        templateUrl: 'working_time_detail_modal',
                        controller: 'WorkingTimeDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber: function () {
                                return angular.copy(subscriber);
                            },
                            job: function () {
                                return angular.copy(ctrl.job);
                            },
                            settlement: function () {
                                return null;
                            },
                            modalName: function () {
                                return angular.copy(modalName);
                            }
                        }
                    });
                    instance.result.then(function () {
                        ctrl.load();
                    });
                }

                // 応募者CSV出力
                ctrl.outputCsv = function (jobId) {
                    subscriberResource.outputCsv({ id: jobId }, function (data) {
                        bootstrapModal.alert('応募者CSV出力処理を受け付けました。').result.then();
                    }, function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                };

                // subscriberMessageHistory[応募者とクライアントのメッセージ送受信履歴モーダル]
                ctrl.subscriberMessageHistory = function (subscriber) {
                    // 現在のページ番号を取得
                    if (ctrl.page.number == 0) { ctrl.pageNumber = 1; }
                    else if (ctrl.page.number >= 1) { ctrl.pageNumber = ctrl.page.number; }

                    var instance = $modal.open({
                        templateUrl: 'message_details_modal',
                        controller: 'MessageDetailsController as ctrl',
                        size: 'lg',
                        resolve: {
                            message: function () {
                                return angular.copy(subscriber);
                            }
                        }
                    });
                    instance.result.then(function () {
                        ctrl.page.number = ctrl.pageNumber;
                        ctrl.load();
                    }, function () {
                        ctrl.page.number = ctrl.pageNumber;
                        ctrl.load();
                    });
                };

                // 判定画面(募集)
                ctrl.openDecisionModal = function (subscriber) {
                    var pageValue = [ctrl.page.number, 20];
                    $modal.open({
                        templateUrl: 'subscriber_decision_modal',
                        controller: 'SubscriberDecisionController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber: function () {
                                return {
                                    subscriber: angular.copy(subscriber),
                                    noReload: true
                                }
                            }
                        }
                    }).result.then(function () {
                        ctrl.load();
                    });
                };

                //判定画面(指名)
                ctrl.openOfferDecisionModal = function (offer) {
                    var pageValue = [ctrl.page.number, 20];
                    //メッセージ一覧から更新する場合のみ
                    if (!offer.id && offer.offerId) offer.id = offer.offerId;
                    $modal.open({
                        templateUrl: 'offer_decision_modal',
                        controller: 'OfferDecisionController as ctrl',
                        size: 'lg',
                        resolve: {
                            offer: function () {
                                return {
                                    offer: angular.copy(offer),
                                    noReload: true
                                }
                            }
                        }
                    }).result.then(function () {
                        ctrl.load();
                    });
                };

                // メッセージ一括送信モーダル表示
                ctrl.openMultipleMessageModal = function () {
                    $modal.open({
                        templateUrl: 'job_multiple_message_list_modal',
                        controller: 'JobMultipleMessageListController as ctrl',
                        size: 'lg',
                        resolve: {
                            job: function () {
                                return angular.copy(ctrl.job);
                            }
                        }
                    });
                };

                // キャンセル
                ctrl.dismiss = function () {
                    $modal.open({
                        templateUrl: 'job_detail_modal',
                        controller: 'JobDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            job: function () {
                                return angular.copy(job);
                            }
                        }
                    });
                    $modalInstance.dismiss();
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }

                ctrl.getSubscriberStatus = function (subscriberId, status, end_date) {
                    if (subscriberId === null) {
                        switch (status) {
                            case 2:
                                return "不成立";
                            case 3:
                                return "辞退";
                            case 4:
                                return "不成立";
                            case 6:
                                if (end_date < ctrl.dateNow) {
                                    return "回答期限切れ";
                                } else {
                                    return "回答待ち";
                                }
                            case 7:
                                return "キャスト検討中";
                            case 8:
                                return "キャスト承諾";
                            case 10:
                                return "成立（合格）";
                        }
                    }
                }

            }
        ]);
})();