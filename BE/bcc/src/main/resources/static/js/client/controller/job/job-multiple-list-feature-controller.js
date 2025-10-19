(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobMultipleListFeatureController',
        ['$scope', '$modalInstance', 'job', 'subscribers', '$modal', '$window', 'errorHandler', 'bootstrapModal', 'subscriberStatusForClient', 'subscriberResource', 'offerStatusForClient',
            function ($scope, $modalInstance, job, subscribers, $modal, $window, errorHandler, bootstrapModal, subscriberStatusForClient, subscriberResource, offerStatusForClient) {
            var ctrl = this;

            //job-detail-controllerから受け渡し
            ctrl.job = job;
            ctrl.subscribers = subscribers;
            ctrl.selectedCount = 0;
            ctrl.countAll = ctrl.subscribers.length;
            ctrl.countAccept = 0;
            ctrl.countConsider = 0;
            ctrl.countApplier = 0;
            ctrl.checkAll = true;
            ctrl.checkApplier = false;
            ctrl.checkConsider = false;
            ctrl.checkAccept = false;
            ctrl.offerStatus = offerStatusForClient;

            for (var i = 0; i < ctrl.countAll; i++) {
                if(ctrl.subscribers[i].subscriberStatus == 0){
                    ctrl.countApplier++;
                }
                if(ctrl.subscribers[i].subscriberStatus == 2){
                    ctrl.countAccept++;
                }
                if(ctrl.subscribers[i].subscriberStatus == 3){
                    ctrl.countConsider++;
                }
            }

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
                var count = ctrl.subscribers.length;
                for (var i = 0; i < count; i++) {
                    if (ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id]) {
                        ctrl.selectedCount++;
                        ctrl.subscribers[i].checkpin = true;
                    }else {
                        ctrl.subscribers[i].checkpin = false;
                    }
                }
            }

            //【UIリニューアル】一括チェック制御
            $scope.$watchGroup(['ctrl.unreviewed', 'ctrl.underreview'], function(newValue, oldValue) {
                var count = ctrl.subscribers.length;
                for (var i = 0; i < count; i++) {
                    if (ctrl.subscribers[i].candidateFlag != 1) {
                        ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = ctrl.unreviewed;
                        ctrl.subscribers[i].checkpin = false;
                    }
                    if (ctrl.subscribers[i].candidateFlag == 1) {
                        ctrl.subscriberForm.checkSubscriber[ctrl.subscribers[i].id] = true;
                        ctrl.subscribers[i].checkpin = true;
                    }
                }
                ctrl.selectedCastCount();
            });

            var listSubscriber = ctrl.subscribers;
            ctrl.fillterStatusCast = function (status) {
                ctrl.checkAll = false;
                ctrl.checkApplier = false;
                ctrl.checkConsider = false;
                ctrl.checkAccept = false;
                var fillterSubscribers = [];
                var count = listSubscriber.length;
                if (status) {
                    if(status == 1){
                        status = 0;
                        ctrl.checkApplier = true;
                    }
                    if(status == 2){
                        ctrl.checkAccept = true;
                    }
                    if(status == 3){
                        ctrl.checkConsider = true;
                    }
                    for (var i = 0; i < count; i++) {
                        if (status == listSubscriber[i].subscriberStatus) {
                            fillterSubscribers.push(listSubscriber[i]);
                        }
                    }
                } else {
                    fillterSubscribers = listSubscriber;
                    ctrl.checkAll = true;
                }
                ctrl.subscribers = fillterSubscribers;
            }

            function sorts(a, b, propertyName) {
                switch (propertyName) {
                    case 'instagramFollowerCount':
                        return b.instagramFollowerCount - a.instagramFollowerCount;
                        break;
                    case 'twitterFollowerCount':
                        return b.twitterFollowerCount - a.twitterFollowerCount;
                        break;
                    case 'youtubeChannelRegisteredCount':
                        return b.youtubeChannelRegisteredCount - a.youtubeChannelRegisteredCount;
                        break;
                    case 'tiktokFollowerCount':
                        return b.tiktokFollowerCount - a.tiktokFollowerCount;
                        break;
                    case 'age':
                        return a.age - b.age;
                        break;
                    case 'height':
                        return a.height - b.height;
                        break;
                    case 'currentPrefecturesId':
                        return a.currentPrefecturesId - b.currentPrefecturesId;
                        break;
                    case 'appointments':
                        return a.appointments - b.appointments;
                        break;
                    default:
                        return a.id - b.id;

                }
            }

            ctrl.sortStatusCast = function (propertyName) {
                var subs = ctrl.subscribers;
                subs.sort(function (a, b) {
                    return sorts(a, b, propertyName);
                });
            }
            ctrl.checkPin = function (Subscriber) {
                if (Subscriber.checkpin) {
                    Subscriber.checkpin = false;
                } else {
                    Subscriber.checkpin = true;
                }
            }
            var updatesubscribers = [];
            ctrl.openUpdateStatusModal = function () {
                var count = ctrl.subscribers.length;
                for (var i = 0; i < count; i++) {
                    var subscriber = {};
                    if ((ctrl.subscribers[i].candidateFlag != 1 && ctrl.subscribers[i].checkpin)) {
                        subscriber.id = ctrl.subscribers[i].id;
                        subscriber.candidateFlag = 1;
                        subscriber.jobType = ctrl.subscribers[i].jobType;
                        updatesubscribers.push(subscriber);
                    }
                    if ((ctrl.subscribers[i].candidateFlag == 1 && !ctrl.subscribers[i].checkpin)) {
                        subscriber.id = ctrl.subscribers[i].id;
                        subscriber.candidateFlag = 0;
                        subscriber.jobType = ctrl.subscribers[i].jobType;
                        updatesubscribers.push(subscriber);
                    }
                }
                subscriberResource.updateCandidateFlag(updatesubscribers, function (data) {
                    ctrl.dismiss();
                }, function (err) {
                    errorHandler.handle(err);
                    ctrl.dismiss();
                });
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