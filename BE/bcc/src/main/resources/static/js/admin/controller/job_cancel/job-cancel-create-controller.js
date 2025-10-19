(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobCancelCreateController',
        ['$modalInstance', 'errorHandler', '$scope', '$modal', '$q', '$window', 'jobCancelResource', 'modalResolver', 'bootstrapModal',
            function ($modalInstance, errorHandler, $scope, $modal, $q, $window, jobCancelResource, modalResolver, bootstrapModal) {
                var ctrl = this;

                ctrl.jobCancel = {
                    jobToken: null,
                    cancelType: null,
                    rate: null,
                    amount: null,
                    reason: null,
                    remarks: null,
                    profilesCode: null
                }

                ctrl.integerRegex = new RegExp('^[0-9]+$');
                ctrl.isFormError = false;
                ctrl.isJobTokenError = false;
                ctrl.isCancelTypeError = false;
                ctrl.isRateRequiredError = false;
                ctrl.isRateError = false;
                ctrl.isAmountError = false;
                ctrl.isProfileCodeError = false;

                $scope.$watchGroup([
                    'ctrl.jobCancel.jobToken',
                    'ctrl.jobCancel.cancelType',
                    'ctrl.jobCancel.rate',
                    'ctrl.jobCancel.amount',
                    'ctrl.jobCancel.profilesCode'
                ], function (newval, data) {
                    ctrl.validateForm();
                });

                ctrl.validateJobToken = function (field) {
                    ctrl.isJobTokenError = !(field);
                }

                ctrl.validateCancelType = function (field) {
                    ctrl.isCancelTypeError = !(field);
                }

                ctrl.validateRateRequired = function (field) {
                    ctrl.isRateRequiredError = !(field);
                }

                ctrl.validateRate = function (field) {
                    if (field) {
                        ctrl.isRateError = !(field && ctrl.integerRegex.test(field) && field >= 0 && field <= 100);
                        ctrl.isRateRequiredError = false;
                    } else {
                        ctrl.isFormError = true;
                    }
                }

                ctrl.validateAmount = function (field) {
                    if (field) {
                        ctrl.isAmountError = !(ctrl.integerRegex.test(field));
                    } else {
                        ctrl.isAmountError = false;
                    }
                }

                ctrl.validateProfileCode = function (field) {
                    ctrl.isProfileCodeError = !(field);
                }

                ctrl.validateForm = function () {
                    ctrl.isFormError = false;

                    if (ctrl.jobCancel.jobToken) {
                        ctrl.validateJobToken(ctrl.jobCancel.jobToken);
                    } else {
                        ctrl.isFormError = true;
                    }

                    if (ctrl.jobCancel.cancelType) {
                        ctrl.validateCancelType(ctrl.jobCancel.cancelType);
                    } else {
                        ctrl.isFormError = true;
                    }

                    if (parseInt(ctrl.jobCancel.cancelType) === 0) {
                        ctrl.isRateError = false;
                        ctrl.isRateRangeError = false;
                    } else if (parseInt(ctrl.jobCancel.cancelType) === 1) {
                        ctrl.validateRate(ctrl.jobCancel.rate);
                    } else {
                        ctrl.isFormError = true;
                    }

                    ctrl.validateAmount(ctrl.jobCancel.amount);

                    if (ctrl.jobCancel.profilesCode) {
                        ctrl.validateProfileCode(ctrl.jobCancel.profilesCode);
                    } else {
                        ctrl.isFormError = true;
                    }

                    if (ctrl.isFormError) return;

                    ctrl.isFormError = ctrl.isJobTokenError ||
                        ctrl.isCancelTypeError ||
                        ctrl.isRateError ||
                        ctrl.isAmountError ||
                        ctrl.isProfileCodeError;
                }

                ctrl.save = function () {
                    ctrl.jobCancelNew = {
                        jobToken: ctrl.jobCancel.jobToken.trim(),
                        profilesCode: new Array(ctrl.jobCancel.profilesCode.trim()),
                        cancelType: ctrl.jobCancel.cancelType,
                        rate: parseInt(ctrl.jobCancel.cancelType) === 1 ? ctrl.jobCancel.rate : null,
                        amount: ctrl.jobCancel.amount,
                        reason: ctrl.jobCancel.reason ? ctrl.jobCancel.reason : null,
                        remarks: ctrl.jobCancel.remarks ? ctrl.jobCancel.remarks : null
                    };

                    jobCancelResource.createJobCancel(ctrl.jobCancelNew, function (res) {
                        bootstrapModal.alert('該当のオファーのキャンセル申請が作されました。').result.then(function () {
                            $window.location.reload();
                        })
                    }, function (err) {
                        if (err.data.errorCode === 'JOB_NOT_FOUND') {
                            bootstrapModal.alert('対象のオファーIDが無効です。 再度確認してください。').result.then(function () {
                            });
                        } else if (err.data.errorCode === 'JOB_NOT_PAID') {
                            bootstrapModal.alert('クライアントがこのオファーをCloud Castingに決済しないため、キャンセル申請ができません。').result.then(function () {
                            });
                        } else if (err.data.errorCode === 'PROFILE_CODE_NOT_EXIST') {
                            bootstrapModal.alert('該当のキャストが存在しません。').result.then(function () {
                            });
                        } else if (err.data.errorCode === 'PROFILE_CODE_NOT_EXIST_IN_JOB') {
                            bootstrapModal.alert('キャストは対象のオファーIDに関連付けられていません。 再度確認してください。').result.then(function () {
                            });
                        } else if (err.data.errorCode === 'JOB_START_DATE_INVALID') {
                            bootstrapModal.alert('キャストの稼動開始日が10月1日以降のオファーに対してのみキャンセル申請を作成することができます。').result.then(function () {
                            });
                        }
                    })
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();
