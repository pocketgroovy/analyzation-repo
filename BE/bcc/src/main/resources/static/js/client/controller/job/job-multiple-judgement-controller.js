(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobMultipleJudgementController',
        ['$scope', '$modalInstance', 'job', 'subscribers', '$modal', '$window', 'errorHandler', 'bootstrapModal', 'subscriberStatusForClient',
        function($scope, $modalInstance, job, subscribers, $modal, $window, errorHandler, bootstrapModal, subscriberStatusForClient) {
            var ctrl = this;

            //job-detail-controllerから受け渡し
            ctrl.job = job;
            ctrl.subscribers = subscribers;
            ctrl.selectedCount = 0;

            //【UIリニューアル】応募者ステータス表示編集
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementOrder) {
                var status = subscriberStatus;
                if (settlementOrder) {
                    status = 5;
                }
                return subscriberStatusForClient[status];
            }

            //【UIリニューアル】選択中のキャスト数カウント
            ctrl.selectedCastCount = function() {
                ctrl.selectedCount = 0;
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id]) {
                        ctrl.selectedCount++;
                    }
                }
            }

            //【UIリニューアル】一括チェック制御
            $scope.$watchGroup(['ctrl.unreviewed', 'ctrl.underreview'], function(newValue, oldValue) {
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscribers[i].subscriberStatus == 0) {
                        ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.unreviewed;
                    }
                    if (ctrl.subscribers[i].subscriberStatus == 3) {
                        ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.underreview;
                    }
                }
                ctrl.selectedCastCount();
            });

            //【UIリニューアル】チェック一括応募者判定
            ctrl.openUpdateStatusModal = function() {
                ctrl.subscriberForm.id = ctrl.job.id;
                ctrl.subscriberForm.subscriberStatus = parseInt(ctrl.subscriberForm.subscriberCheckStatus, 10);
                // チェックボックスがtrueのidを格納する
                ctrl.subscriberForm.subscriberList = "";
                for(var checkId in ctrl.subscriberForm.checkSubscriber){
                    if(ctrl.subscriberForm.subscriberList != ""){
                        ctrl.subscriberForm.subscriberList += ","
                    }
                    if(ctrl.subscriberForm.checkSubscriber[checkId] == true){
                        ctrl.subscriberForm.subscriberList += checkId;
                    }
                }
                if (ctrl.subscriberForm.subscriberList == "") {
                    bootstrapModal.alert('キャストが選択されていません');
                } else {
                    $modal.open({
                        templateUrl: 'job_status_update_modal',
                        controller: 'JobStatusUpdateController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber : function () {
                                return angular.copy(null);
                            },
                            subscriberForm : function () {
                                return angular.copy(ctrl.subscriberForm);
                            },
                            status : function () {
                                return angular.copy(ctrl.subscriberForm.subscriberCheckStatus);
                            },
                            jobType : function () {
                                return angular.copy(0);
                            }
                        }
                    });
                }
            }

            //ネガティブタグが設定されているか
            ctrl.hasNegativeTag = function(subscriber) {
                for (var i = 0; i < subscriber.genretags.length; i++) {
                    if (subscriber.genretags[i].negativeFlag == 1) {
                        return true;
                    }
                }

                return false;
            }

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

        }
    ]);
})();