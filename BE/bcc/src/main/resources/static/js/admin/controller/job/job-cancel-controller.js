(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobCancelController',
        ['$modalInstance', 'errorHandler', 'job', '$modal', 'prefectureValue', 'jobResource', 'approvalStatus', 'bootstrapModal', '$window',
        function($modalInstance, errorHandler, job, $modal, prefectureValue, jobResource, approvalStatus, bootstrapModal, $window) {
            var ctrl = this;
            ctrl.job = job;
            ctrl.prefecture = prefectureValue;

            ctrl.approvalStatus = approvalStatus;
            
         // 文字列を数値に変換
            ["ctrl.job.transportationFeeType", "ctrl.job.applicantCount", "ctrl.job.recruitmentAgeMin", "ctrl.job.recruitmentAgeMax", "ctrl.job.appearanceFee", "ctrl.job.transportationFee"].forEach(function (propData) {
                if(propData && propData != "null"){
                    propData = parseInt(propData, 10);
                }else{
                    propData = null;
                }
            });

            // 保存
            ctrl.save = function() {
                ctrl.editData = {
                    id: ctrl.job.id,
                    approvalStatus: 4,
                    approvalNotes: ctrl.job.approvalNotes,
                    passLevel: parseInt(ctrl.job.passLevel, 10),
                    transportationFeeType: ctrl.job.transportationFeeType,
                    applicantCount: ctrl.job.applicantCount,
                    recruitmentAgeMin: ctrl.job.recruitmentAgeMin,
                    recruitmentAgeMax: ctrl.job.recruitmentAgeMax,
                    appearanceFee: ctrl.job.appearanceFee,
                    transportationFee: ctrl.job.transportationFee,
                    recommendLevel: ctrl.job.recommendLevel,
                    recommendImg: ctrl.job.recommendImg,
                    recommendRegisterDatetime: ctrl.job.recommendRegisterDatetime,
                    version: ctrl.job.version
                }

                jobResource.save(ctrl.editData, function (data) {
                    bootstrapModal.alert('ステータスが保存されました').result.then(function () {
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