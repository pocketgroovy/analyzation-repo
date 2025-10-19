(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('DraftDetailController',
        ['$modalInstance', 'draftStatusDisplayValue', '$modal','$window','draft','offerId', 'offerName', 'castName',
            function ($modalInstance, draftStatusDisplayValue, $modal, $window, draft, offerId,offerName, castName) {
                var ctrl = this;
                draft.offerId = offerId;
                draft.offerName = offerName;
                draft.castName = castName;
                ctrl.draft = draft;
                ctrl.draft.requestStartTime = new Date(ctrl.draft.requestStartTime)
                ctrl.draft.requestEndTime = new Date(ctrl.draft.requestEndTime)
                ctrl.draftStatusDisplayValue = draftStatusDisplayValue

                ctrl.mapValueStatus = function (status) {
                    return ctrl.draftStatusDisplayValue[status]
                }

                ctrl.convertHTML = function (value) {
                    if(value) {
                        return value.replace(/</g, '&lt;').replace(/>/g, '&gt;')
                    }
                }

                // 編集
                ctrl.openEditModal = function() {
                    $modalInstance.dismiss();
                    $modal.open({
                        templateUrl: 'draft_edit_modal',
                        controller: 'DraftEditController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            draft : function () {
                                return  angular.copy(ctrl.draft)
                            }
                        }
                    });
                };


                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();
