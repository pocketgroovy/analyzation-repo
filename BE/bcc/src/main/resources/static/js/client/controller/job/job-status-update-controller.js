(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobStatusUpdateController',
        ['$modalInstance', '$window', '$modal', 'bootstrapModal', 'subscriber', 'subscriberForm', 'status', 'jobType', 'subscriberResource', 'jobSubscriberCheckAllStatusResource', 'errorHandler',
        function($modalInstance, $window, $modal, bootstrapModal, subscriber, subscriberForm, status, jobType, subscriberResource, jobSubscriberCheckAllStatusResource, errorHandler) {
            var ctrl = this;

            ctrl.subscriber = subscriber;
            ctrl.subscriberForm = subscriberForm;
            ctrl.status = status;
            ctrl.jobType = jobType;
            if (subscriber != null) subscriber.jobType = jobType;

            //【UIリニューアル】ステータス更新
            ctrl.updateStatus = function() {
                if (jobType == 0) {
                    subscriberResource.save(subscriber, function () {
                        ctrl.showAlertSuccess();
                    }, function (err) {
                        ctrl.handleException(errorHandler, err);
                    });
                } else {
                    subscriberResource.changeOfferStatus({id:subscriber.id}, function () {
                        ctrl.showAlertSuccess();
                    }, function (err) {
                        ctrl.handleException(errorHandler, err);
                    })
                }
            }

            /**
             * Show message success and reload page
             */
            ctrl.showAlertSuccess = function() {
                bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                    $window.location.reload();
                    console.log('success!');
                });
            }

            /**
             * Handle exception
             * @param err
             */
            ctrl.handleException = function(errorHandler, err) {
                errorHandler.handle(err);
                console.log(err);
            }

            //【UIリニューアル】チェック一括応募者判定
            ctrl.checkSubscriberSave = function() {
                delete ctrl.subscriberForm.checkSubscriber;
                delete ctrl.checkAll;
                jobSubscriberCheckAllStatusResource.save(ctrl.subscriberForm, function (data) {
                    bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                        $window.location.reload();
                        console.log('success!');
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
