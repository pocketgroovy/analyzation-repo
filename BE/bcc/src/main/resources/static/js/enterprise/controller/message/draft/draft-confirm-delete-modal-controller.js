(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('DraftConfirmDeleteModalController',
        ['$modalInstance', '$window', 'draftDetail', 'enterpriseSnsDraftResource',
            function ($modalInstance, $window, draftDetail ,enterpriseSnsDraftResource) {
                var ctrl = this;
                ctrl.draftDetail = draftDetail;

                ctrl.deletePostDraft = function() {
                    enterpriseSnsDraftResource.deletePostDraft({snsPostDraftId: ctrl.draftDetail.snsPostDraftId, jobId: ctrl.draftDetail.jobId, modelId: ctrl.draftDetail.modelId}, function (data) {
                        $modalInstance.dismiss();
                        $window.history.back();
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                };


                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();