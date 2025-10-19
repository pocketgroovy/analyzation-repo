(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobCancelEditController',
        ['$modalInstance', '$q', '$scope', 'bootstrapModal', '$modal', '$window', 'data', 'jobCancelResource', 'errorHandler',
            function ($modalInstance, $q, $scope, bootstrapModal, $modal, $window, data, jobCancelResource, errorHandler) {
                var ctrl = this;
                ctrl.adminRole = data.adminRole;
                ctrl.jobCancelDetail = angular.copy(data.jobCancelDetail);
                ctrl.paymentTypes = {
                    0: 'その他',
                    1: 'クレジットカード',
                    2: '銀行振込（請求書発行）',
                }
                ctrl.cancelTypes = {
                    0: 'キャスト都合',
                    1: 'クライアント都合'
                }
                ctrl.integerRegex = new RegExp('^[0-9]+$');
                ctrl.isRateError = false;
                ctrl.isAmountError = false;
                ctrl.isFormError = false;
                ctrl.isAmountRequired = false;
                ctrl.isRateRequiredError = false;

                $scope.$watchGroup([
                    'ctrl.jobCancelDetail.type',
                    'ctrl.jobCancelDetail.rate',
                    'ctrl.jobCancelDetail.amount',
                ], function (newval, data) {
                    ctrl.validateForm();
                });

                ctrl.validateRate = function (field) {
                    ctrl.isRateError = !(field != null && field >= 0 && field <= 100 && ctrl.integerRegex.test(field));
                }

                ctrl.validateRateRequired = function (field) {
                    if (parseInt(ctrl.jobCancelDetail.type) === 1) {
                        ctrl.isRateRequiredError = !(field);
                    }
                }

                ctrl.validateAmount = function (field) {
                    if (field) {
                        ctrl.isAmountError = !(ctrl.integerRegex.test(field));
                    } else {
                        ctrl.isAmountError = false;
                    }
                }

                ctrl.validateForm = function () {
                    ctrl.isFormError = false;

                    if (parseInt(ctrl.jobCancelDetail.type) === 0) {
                        ctrl.isRateError = false;
                    } else if (parseInt(ctrl.jobCancelDetail.type) === 1) {
                        if (ctrl.jobCancelDetail.rate != null) {
                            ctrl.validateRate(ctrl.jobCancelDetail.rate);
                        } else {
                            ctrl.isFormError = true;
                        }
                    }

                    ctrl.validateAmount(ctrl.jobCancelDetail.amount);

                    if (ctrl.isFormError) return;

                    ctrl.isFormError = ctrl.isRateError || ctrl.isAmountError;
                }

                ctrl.getJobCancelDetail = function (jobCancelId) {
                    var deferred = $q.defer();

                    jobCancelResource.getDetail({cancelId: jobCancelId},
                        function (res) {
                            deferred.resolve(res);
                        },
                        function (err) {
                            deferred.reject(err);
                        }
                    );

                    return deferred.promise;
                };

                ctrl.save = function () {
                    ctrl.jobCancelUpdate = {
                        id: ctrl.jobCancelDetail.jobCancelId,
                        rate: parseInt(ctrl.jobCancelDetail.type) === 1 ? ctrl.jobCancelDetail.rate : null,
                        amount: ctrl.jobCancelDetail.amount ? ctrl.jobCancelDetail.amount : 0,
                        remarks: ctrl.jobCancelDetail.remarks ? ctrl.jobCancelDetail.remarks : null,
                        reason: ctrl.jobCancelDetail.reason ? ctrl.jobCancelDetail.reason : null,
                        type: ctrl.jobCancelDetail.type
                    };
                    jobCancelResource.updateJobCancel(ctrl.jobCancelUpdate, function (data) {
                        bootstrapModal.alert("キャンセル申請詳細を更新しました。").result.then(async function () {
                            ctrl.dismiss();
                            try {
                                ctrl.jobCancelDetail = await ctrl.getJobCancelDetail(ctrl.jobCancelUpdate.id);
                                $modal.open({
                                    templateUrl: 'job_cancel_detail_modal',
                                    controller: 'JobCancelDetailController as ctrl',
                                    size: 'lg',
                                    resolve: {
                                        data: function () {
                                            return {
                                                adminRole: ctrl.adminRole,
                                                jobCancelDetail: ctrl.jobCancelDetail
                                            };
                                        }
                                    }
                                });
                            } catch (err) {
                                errorHandler.handle(err);
                            }
                        })
                    }, function (err) {
                        if (err.data.errorCode === 'REQUEST_CANCEL_CANNOT_UPDATE') {
                            bootstrapModal.alert('キャンセル申請が処理されたため、編集できません。ページを再読み込みしてください。').result.then(function () {
                            });
                        }
                    })
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }

                ctrl.backToDetail = function () {
                    $modalInstance.dismiss();
                    $modal.open({
                        templateUrl: 'job_cancel_detail_modal',
                        controller: 'JobCancelDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            data: function () {
                                return {
                                    adminRole: ctrl.adminRole,
                                    jobCancelDetail: angular.copy(data.jobCancelDetail)
                                };
                            }
                        }
                    });
                }

                ctrl.formatPrefixJobId = function (jobType, clientType) {
                    if (jobType === 0 && clientType === 1) {
                        return 'JB';
                    }
                    if (jobType === 1 && clientType === 1) {
                        return 'OF';
                    }
                    if (jobType === 0 && clientType === 3) {
                        return 'PJ';
                    }
                    if (jobType === 1 && clientType === 3) {
                        return 'PO';
                    }
                    if (jobType === 0 && clientType === 8) {
                        return 'AJ';
                    }
                    if (jobType === 1 && clientType === 8) {
                        return 'AO';
                    }
                }
            }
        ]);
})();