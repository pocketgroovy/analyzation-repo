(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobMultipleMessageListController',
        ['$scope', '$modalInstance', 'job', 'subscribers', '$modal', '$window', 'bootstrapModal', 'subscriberStatusForClient', 'offerStatusForClient',
        function($scope, $modalInstance, job, subscribers, $modal, $window, bootstrapModal, subscriberStatusForClient, offerStatusForClient) {
            var ctrl = this;

            //job-detail-controllerから受け渡し
            ctrl.job = job;
            ctrl.subscribers = subscribers;
            ctrl.selectedCount = 0;

            //【UIリニューアル】応募者ステータス表示編集
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementOrder) {
                var status = subscriberStatus;
                if (ctrl.job.jobType == 0) {
                    if (settlementOrder) {
                        status = 5;
                    }
                    return subscriberStatusForClient[status];
                } else {
                    return offerStatusForClient[status];
                }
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
            $scope.$watchGroup(['ctrl.passed', 'ctrl.underreview'], function(newValue, oldValue) {
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.job.jobType == 0) {
                        if (ctrl.subscribers[i].subscriberStatus == 2) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.passed;
                        }
                        if (ctrl.subscribers[i].subscriberStatus == 3) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.underreview;
                        }
                    } else {
                        if (ctrl.subscribers[i].subscriberStatus == 8 || ctrl.subscribers[i].subscriberStatus == 10) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.passed;
                        }
                        if (ctrl.subscribers[i].subscriberStatus == 6 || ctrl.subscribers[i].subscriberStatus == 7) {
                            ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.underreview;
                        }
                    }
                }
                ctrl.selectedCastCount();
            });

            // メッセージ一括送信編集画面遷移
            ctrl.openMessageEditModal = function () {
                var selectSubscribers = [];
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id]) {
                        selectSubscribers.push(ctrl.subscribers[i]);
                    }
                }
                if (selectSubscribers.length == 0) {
                    bootstrapModal.alert('キャストが選択されていません');
                } else {
                    $modalInstance.dismiss();
                    $modal.open({
                        templateUrl: 'modal_job_multiple_message_edit',
                        controller: 'JobMultipleMessageEditController as ctrl',
                        size: 'max600',
                        resolve: {
                            job : function () {
                                return angular.copy(ctrl.job);
                            },
                            selectedSubscribers : function () {
                                return angular.copy(selectSubscribers);
                            },
                            subscribers : function () {
                                return angular.copy(ctrl.subscribers);
                            }
                        }
                    });
                }
            }

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

        }
    ]);
})();