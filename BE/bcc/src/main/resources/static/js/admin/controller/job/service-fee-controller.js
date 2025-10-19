(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('ServiceFeeController',
		['$scope', '$modalInstance', 'errorHandler', 'job', 'clientType', '$modal', 'jobResource', 'bootstrapModal', '$window',
        function($scope, $modalInstance, errorHandler, job, clientType, $modal, jobResource, bootstrapModal, $window) {
			var ctrl = this;

			ctrl.serviceCastFeeFlag = {
			    0: '0%',
                10 : '10%'
            };

			ctrl.init = function() {
				// set job
				ctrl.job = job;
				ctrl.clientType = clientType;
				ctrl.canSubmit = true;

			}

            // 保存
            ctrl.save = function() {
                jobResource.saveCastServiceFee({id: ctrl.job.id, serviceCastFee: ctrl.job.serviceCastFee},
                    function (data) {
                        bootstrapModal.alert('サービス利用料が保存されました。').result.then(function () {
                            $window.location.reload();
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();
