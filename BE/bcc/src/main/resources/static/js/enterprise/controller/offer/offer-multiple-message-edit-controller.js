(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobMultipleMessageEditController',
        ['$scope', '$modalInstance', 'job', 'selectedSubscribers', 'subscribers', '$modal', '$window', 'errorHandler', 'bootstrapModal', 'jobSubscriberSendAllMessage', 'messageReplaceValue', 'editClientMessageTemplateService', 'messageUrlService',
        function($scope, $modalInstance, job, selectedSubscribers, subscribers, $modal, $window, errorHandler, bootstrapModal, jobSubscriberSendAllMessage, messageReplaceValue, editClientMessageTemplateService, messageUrlService) {
            var ctrl = this;

            //job-detail-controllerから受け渡し
            ctrl.job = job;
            ctrl.selectedSubscribers = selectedSubscribers;
            ctrl.subscribers = subscribers;

            //【UIリニューアル】選択中キャスト削除
            ctrl.removeSelect = function(id) {
                var subscriberArea = document.getElementById('subscriber_' + id);
                var subscriberElem = angular.element(subscriberArea);
                for (var i = 0; i < ctrl.selectedSubscribers.length; i++) {
                    if (ctrl.selectedSubscribers[i].id == id) {
                        ctrl.selectedSubscribers.splice(i, 1);
                        subscriberElem.remove();
                    }
                }
            }

            ctrl.messageReplaceValue = messageReplaceValue;

            //【UIリニューアル】定型文タイトル取得
            ctrl.templateType = editClientMessageTemplateService.templateType;

            //【UIリニューアル】定型文取得
            ctrl.templateSelect = function(){
                var template = editClientMessageTemplateService.getMessageTemplate(ctrl.job.templateType, ctrl.job.jobName, null);
                ctrl.allSendMessage = template;
            }

            // 一括メッセージ送信
            ctrl.sendMessage = function(jobType) {
                // replace url with link tag
                ctrl.allSendMessage = messageUrlService.replaceURLs(ctrl.allSendMessage);
                ctrl.sendSubscribers = [];
                for (var i = 0; i < ctrl.selectedSubscribers.length; i++) {
                    ctrl.sendSubscribers.push(ctrl.selectedSubscribers[i].id);
                }
                if(ctrl.allSendMessage != null && ctrl.sendSubscribers.length > 0){
                    jobSubscriberSendAllMessage.save({
                        id: ctrl.job.id,
                        jobType: ctrl.job.jobType,
                        subscriberIds: ctrl.sendSubscribers,
                        message: ctrl.allSendMessage
                    },
                    function(data) {
                        bootstrapModal.alert('メッセージを送信しました').result.then(function () {
                            ctrl.allSendMessage = null;
                            $window.location.reload();
                        });
                    },
                    function (err) {
                        errorHandler.handle(err);
                        console.log(err);
                    });
                }
            }

            //【UIリニューアル】メッセージ一括送信モーダル遷移
            ctrl.openSendMessageModal = function(){
                $modalInstance.dismiss();
                $modal.open({
                    templateUrl: 'modal_job_multiple_message_list',
                    controller: 'JobMultipleMessageListController as ctrl',
                    size: 'lp',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscribers : function () {
                            return angular.copy(ctrl.subscribers);
                        }
                    }
                });
            }

            // 戻る
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

        }
    ]);
})();