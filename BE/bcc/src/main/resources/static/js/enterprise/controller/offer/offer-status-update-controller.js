(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobStatusUpdateController',
        ['$modalInstance', '$window', '$modal', 'bootstrapModal', 'subscriber', 'subscriberForm', 'status', 'subscriberResource', 'jobSubscriberCheckAllStatusResource',
        function($modalInstance, $window, $modal, bootstrapModal, subscriber, subscriberForm, status, subscriberResource, jobSubscriberCheckAllStatusResource) {
            var ctrl = this;

            ctrl.subscriber = subscriber;
            ctrl.subscriberForm = subscriberForm;
            ctrl.status = status;
            ctrl.disableSaveBtn = false;

            //【UIリニューアル】ステータス更新
            ctrl.updateStatus = function() {
                ctrl.disableSaveBtn = true;
                subscriberResource.save(subscriber, function (data) {
                    ctrl.disableSaveBtn = false;
                    bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                        ctrl.dismiss();
                    });
                }, function (err) {
                    ctrl.disableSaveBtn = false;
                    errorHandler.handle(err);
                });
            }

            //【UIリニューアル】チェック一括応募者判定
            ctrl.checkSubscriberSave = function() {
                delete ctrl.subscriberForm.checkSubscriber;
                delete ctrl.checkAll;
                ctrl.disableSaveBtn = true;
                jobSubscriberCheckAllStatusResource.save(ctrl.subscriberForm, function (data) {
                    ctrl.disableSaveBtn = false;
                    bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                        ctrl.dismiss();
                    });
                }, function (err) {
                    ctrl.disableSaveBtn = false;
                    errorHandler.handle(err);
                });
            }

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
