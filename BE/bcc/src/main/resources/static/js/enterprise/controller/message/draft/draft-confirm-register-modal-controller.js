(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('DraftConfirmRegisterModalController',
        ['$modalInstance', '$window', 'snsPostDraftId', 'enterpriseSnsDraftResource',
            function ($modalInstance, $window, snsPostDraftId ,enterpriseSnsDraftResource) {
                var ctrl = this;

                ctrl.submitDraft = () => {
                    enterpriseSnsDraftResource.registerPostDraft({snsPostDraftId: snsPostDraftId}, function(data){
                        $modalInstance.dismiss();
                        $window.history.back();
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();