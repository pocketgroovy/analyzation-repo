(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SubscriberDetailController',
        ['$modalInstance', 'errorHandler', 'subscriber', '$modal', 'prefectureValue', 'subscriberResource', 'bootstrapModal', '$window', 'subscriberStatus', 'offerStatusMap',
        function($modalInstance, errorHandler, subscriber, $modal, prefectureValue, subscriberResource, bootstrapModal, $window, subscriberStatus, offerStatusMap) {
            var ctrl = this;
            ctrl.subscriber = subscriber.subscriber;
            if(!ctrl.subscriber.id){
                ctrl.subscriber.id = ctrl.subscriber.subscriberId;
            }
            ctrl.subscriberStatus = subscriberStatus;
            ctrl.offerStatus = offerStatusMap;

            if(ctrl.subscriber.job.jobType == 0){
                subscriberResource.getSubscriberAddFee({id: ctrl.subscriber.subscriberId,jobType: ctrl.subscriber.job.jobType},
                        function (data) {
                            ctrl.addFee = data;
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                );
            }else{
                subscriberResource.getSubscriberAddFee({id: ctrl.subscriber.offerId,jobType: ctrl.subscriber.job.jobType},
                        function (data) {
                            ctrl.addFee = data;
                        }, function (err) {
                            errorHandler.handle(err);
                        }
                );
            }

            //キャスト公開プロフィールへ遷移
            ctrl.changeProfilePage = function (value) {
                $window.open("/profile/" + value, "_blank");
            }

            // 判定画面
            ctrl.openDecisionModal = function (subscriber) {
              $modal.open({
                templateUrl: 'subscriber_decision_modal',
                controller: 'SubscriberDecisionController as ctrl',
                size: 'lg',
                resolve: {
                  subscriber : function () {
                    return {
                      subscriber : angular.copy(subscriber),
                      noReload : false
                    }
                  }
                }
              }).result.then(function(){
                  ctrl.reload();
              });
            }

            // 保存
            ctrl.save = function() {
                console.log(ctrl.subscriber);
                subscriberResource.save(ctrl.subscriber, function (data) {
                    bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                      if(!subscriber.noReload){
                        $window.location.reload();
                      }else{
                        $modalInstance.close();
                      }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
        }
    ]);
})();