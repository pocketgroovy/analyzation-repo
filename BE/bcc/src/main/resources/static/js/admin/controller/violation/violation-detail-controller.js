(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ViolationDetailController',
        ['$modalInstance', 'bootstrapModal', 'violation', '$modal', 'prefectureValue', 'violationResource', '$window',
        function($modalInstance, bootstrapModal, violation, $modal, prefectureValue, violationResource, $window) {
            var ctrl = this;

            //violation-list-controllerから受け渡し
            ctrl.violation = violation.violation;

            // js/admin/value/配下のJSから取得
            ctrl.prefecture = prefectureValue;

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();