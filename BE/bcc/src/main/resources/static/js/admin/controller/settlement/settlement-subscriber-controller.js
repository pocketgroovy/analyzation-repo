(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SettlementSubscriberController',
        ['$scope', '$modalInstance', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'prefectureValue', 'settlement', 'settlementSubscriberResource', '$modal', 'subscriberStatus', 'castStatus', 'subscriberResource',
        function($scope, $modalInstance, errorHandler, $timeout, bootstrapModal, $window, prefectureValue, settlement, settlementSubscriberResource, $modal, subscriberStatus, castStatus, subscriberResource) {
            var ctrl = this;
            var job = settlement.job;

            ctrl.jobId = job.id;
            ctrl.job = job;
            ctrl.subscriberStatus = subscriberStatus;
            ctrl.sortStatus = castStatus[ctrl.job.jobType];
            ctrl.settlement = settlement;

            if (ctrl.job.jobType == 1) {
                ctrl.subscriberStatusBefore = {
                    6 : "未判定",
                    2 : "不合格",
                    7 : "検討中",
                    8 : "合格"
                 };
                ctrl.subscriberStatusAfter = {
                    8 : "合格",
                    7 : "検討中",
                    2 : "不合格"
                };
            } else {
                ctrl.subscriberStatusBefore = {
                    0 : "未判定",
                    4 : "不合格",
                    3 : "検討中",
                    2 : "合格"
                 };
                ctrl.subscriberStatusAfter = {
                    2 : "合格",
                    3 : "検討中",
                    4 : "不合格"
                 };
            }

            //ドメイン名取得
            ctrl.domainNameGet = document.domain;

            settlementSubscriberResource.getPage(
                { id: settlement.id, jobId: ctrl.jobId, number: 0, size: 20 },
                function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                }
            );
            
            
         // 応募者一覧を取得する
            ctrl.subscriberSortBtn = function() {
            	ctrl.search.subscriberStatus = ctrl.search.subscriberStatus;
            	ctrl.search.subscriberName = ctrl.search.subscriberName;
                ctrl.load();
            }
            
            ctrl.subscriberSearchNameBtn = function() {
            	ctrl.search.subscriberStatus = ctrl.search.subscriberStatus;
            	ctrl.search.subscriberName = ctrl.search.subscriberName;
                ctrl.load();
            }
            
            ctrl.clear = function() {
            	ctrl.search.subscriberStatus = null;
            	ctrl.search.subscriberName = null;
                ctrl.load();
            }

            ctrl.updateSubscribersBtn = function() {
                settlementSubscriberResource.updateStatusByBatch({
                    jobId: job.id,
                    jobType: job.jobType,
                    before: ctrl.update.subscriberStatusBefore, 
                    after: ctrl.update.subscriberStatusAfter
                }, function(data) {
                    ctrl.update.subscriberStatusBefore = null;
                    ctrl.update.subscriberStatusAfter = null;
                    bootstrapModal.alert('ステータスを一括更新しました').result.then(function(){
                        ctrl.load();
                    });
                }, function(err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                settlementSubscriberResource.getPage({
                    id: settlement.id,
                    jobId: ctrl.jobId,
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
//                    sortColumn: ctrl.search.subscriberStatus,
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
                        subscriber : function () {
                            return {
                                subscriber : angular.copy(subscriber),
                                noReload : true
                            }
                        }
                    }
                });
                instance.result.then(function(){
                    ctrl.load();
                });
            };

            // 応募者CSV出力
            ctrl.outputCsv = function(jobId) {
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
                if(ctrl.page.number == 0) { ctrl.pageNumber = 1;}
                else if(ctrl.page.number >= 1) { ctrl.pageNumber = ctrl.page.number; }

                var instance = $modal.open({
                    templateUrl: 'message_details_modal',
                    controller: 'MessageDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        message : function () {
                            return angular.copy(subscriber);
                        }
                    }
                });
                instance.result.then(function(){
                    ctrl.page.number = ctrl.pageNumber;
                    ctrl.load();
                }, function(){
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
                  subscriber : function () {
                    return {
                      subscriber : angular.copy(subscriber),
                      noReload : true
                    }
                  }
                }
              }).result.then(function(){
                  ctrl.load();
              });
            };

            //判定画面(指名)
            ctrl.openOfferDecisionModal = function (offer) {
				var pageValue = [ctrl.page.number, 20];
				//メッセージ一覧から更新する場合のみ
				if(!offer.id && offer.offerId)offer.id = offer.offerId;
				$modal.open({
					templateUrl: 'offer_decision_modal',
					controller: 'OfferDecisionController as ctrl',
					size: 'lg',
					resolve: {
						offer : function () {
							return {
								offer : angular.copy(offer),
								noReload : true
							}
						}
					}
				}).result.then(function(){
					ctrl.load();
				});
			};
				
			// キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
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
                            return angular.copy(ctrl.settlement);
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


        }
    ]);
})();