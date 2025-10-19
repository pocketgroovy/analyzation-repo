(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobSubscriberListController',
        ['$scope', '$location', '$modalInstance', '$timeout', 'bootstrapModal', '$window', 'job', '$modal', 'jobOpenLimit', 'jobUtilService', 'operationUtilService',
        function ($scope, $location, $modalInstance, $timeout, bootstrapModal, $window, job, $modal, jobOpenLimit, jobUtilService, operationUtilService) {
            var ctrl = this;

            ctrl.job = job;

            // URLとパスワード生成
            ctrl.subscriberUrl = location.protocol + '//' + location.host + '/subscriber/' + ctrl.job.jobToken + '/login';

            // 表示終了日
            var dayAfter = jobOpenLimit; // 何日後に表示させないか
            var displayEndDatetime = new Date(ctrl.job.workEndDatetime);
            displayEndDatetime.setDate(displayEndDatetime.getDate() + dayAfter);
            ctrl.displayEndDatetime = displayEndDatetime;
            ctrl.canDisplay = jobUtilService.canDisplaySubscriber(ctrl.job, dayAfter);


            // リンクをコピーをクリック
            ctrl.copyToClipboard = function(text) {
                var hasCopied = operationUtilService.copyToClipboard(text);
                if (hasCopied) {
                    bootstrapModal.alert('パスワードをコピーしました').result.then(function() {})
                }
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            //helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                });
            }
        }
    ]);
})();