(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobChangeDiscountNumberController',
        ['$modalInstance', 'errorHandler', 'jobId', 'jobType', 'adminJobResource', 'offerName', 'clientType', 'discountNumber', 'bootstrapModal', '$window',
        function($modalInstance, errorHandler, jobId, jobType, adminJobResource, offerName, clientType, discountNumber, bootstrapModal, $window) {
            var ctrl = this;
            ctrl.jobId = jobId;
            ctrl.jobType = jobType;
            ctrl.offerName = offerName;
            ctrl.clientType = clientType;
            ctrl.discountNumber = discountNumber;
            ctrl.beforeJobId = '';

            if (ctrl.jobType == 0) {
                if (ctrl.clientType == 1) {
                    ctrl.beforeJobId = 'JB';
                } else if (ctrl.clientType == 3) {
                    ctrl.beforeJobId = 'PJ';
                } else if (ctrl.clientType == 8) {
                    ctrl.beforeJobId = 'AJ';
                }
            } else if (ctrl.jobType == 1) {
                if (ctrl.clientType == 1) {
                    ctrl.beforeJobId = 'OF';
                } else if (ctrl.clientType == 3) {
                    ctrl.beforeJobId = 'PO';
                } else if (ctrl.clientType == 8) {
                    ctrl.beforeJobId = 'AO';
                }
            }

            // 保存
            ctrl.save = function() {

                adminJobResource.changeDiscountNumber({"jobId" :ctrl.jobId, "discountNumber" : ctrl.discountNumber}, function (data) {
                    bootstrapModal.alert('ディスカウント人数が保存されました。').result.then(function () {
                    $window.location.reload();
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
        }
    ]);
})();