(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobCancelDetailController',
        ['$q', '$modalInstance', 'bootstrapModal', '$modal', '$window', 'data', 'jobCancelResource', 'errorHandler',
            function ($q, $modalInstance, bootstrapModal, $modal, $window, data, jobCancelResource, errorHandler) {
                var ctrl = this;
                ctrl.adminRole = data.adminRole;
                ctrl.jobCancelDetail = data.jobCancelDetail;

                ctrl.paymentTypes = {
                    0: 'その他',
                    1: 'クレジットカード',
                    2: '銀行振込（請求書発行）',
                }

                ctrl.cancelTypes = {
                    0: 'キャスト都合',
                    1: 'クライアント都合'
                }

                // キャンセル
                ctrl.dismiss = function (dataFilterd, metadataFilred) {
                    $modalInstance.dismiss({
                        page: ctrl.page,
                        filteredData: ctrl.filteredData,
                    });
                    if(data.setFilteredData && dataFilterd && data.setMetaData) {
                        data.setFilteredData(dataFilterd);
                        data.setMetaData(metadataFilred);
                    }
                }

                ctrl.isApproveButtonDisabled = function () {
                    if (ctrl.jobCancelDetail.type === 0) {
                        if (ctrl.jobCancelDetail.amount === 0) {
                            return false;
                        }
                        return !ctrl.jobCancelDetail.amount;
                    } else if (ctrl.jobCancelDetail.type === 1) {
                        return ctrl.jobCancelDetail.rate == null;
                    }
                };

                ctrl.openJobCancelEditModal = function () {
                    ctrl.dismiss();
                    try {
                        $modal.open({
                            templateUrl: 'job_cancel_edit_modal',
                            controller: 'JobCancelEditController as ctrl',
                            size: 'lg',
                            resolve: {
                                data: function () {
                                    return {
                                        adminRole: ctrl.adminRole,
                                        jobCancelDetail: angular.copy(ctrl.jobCancelDetail)
                                    };
                                }
                            }
                        });
                    } catch (err) {
                        errorHandler.handle(err);
                    }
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

                ctrl.openJobCancelDetail = async function (jobCancelId) {
                    try {
                        ctrl.jobCancelDetail = await ctrl.getJobCancelDetail(jobCancelId);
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
                }

                ctrl.reject = function () {
                    jobCancelResource.reject({
                            jobCancelId: ctrl.jobCancelDetail.jobCancelId
                        }, null,
                        function (res) {
                            bootstrapModal.alert('否認に成功しました。').result.then(function () {
                                ctrl.openJobCancelDetail(ctrl.jobCancelDetail.jobCancelId);
                                const jobPageData = JSON.parse(sessionStorage.getItem('jobPageData'));
                                if (jobPageData) {
                                    jobCancelResource.getPage(jobPageData, function (data) {
                                        ctrl.page = data;
                                        ctrl.filteredData =  ctrl.page.data;
                                        ctrl.dismiss(ctrl.filteredData, data.metadata);
                                    });

                                }
                                ctrl.dismiss();
                            });
                        },
                        function (err) {
                            if (err.data.errorCode === 'REQUEST_CANCEL_REJECTED') {
                                bootstrapModal.alert('キャンセル申請が処理されたため。ページを再読み込みしてください。').result.then(function () {
                                    ctrl.dismiss();
                                    ctrl.openJobCancelDetail(ctrl.jobCancelDetail.jobCancelId);
                                });
                            }
                        });
                }

                ctrl.approve = function () {
                    jobCancelResource.approve({
                            jobCancelId: ctrl.jobCancelDetail.jobCancelId
                        }, null,
                        function (res) {
                            bootstrapModal.alert('承認に成功しました。').result.then(function () {
                                ctrl.dismiss();
                                ctrl.openJobCancelDetail(ctrl.jobCancelDetail.jobCancelId);
                            });
                        },
                        function (err) {
                            if (err.data.errorCode === 'REQUEST_CANCEL_APPROVED') {
                                bootstrapModal.alert('キャンセル申請が処理されたため。ページを再読み込みしてください。').result.then(function () {
                                    ctrl.dismiss();
                                    ctrl.openJobCancelDetail(ctrl.jobCancelDetail.jobCancelId);
                                });
                            } else if (err.data.errorCode === 'SONY_PAYMENT_ERROR') {
                                bootstrapModal.alert('トランザクションエラーが発生しました。').result.then(function () {
                                    ctrl.dismiss();
                                    ctrl.openJobCancelDetail(ctrl.jobCancelDetail.jobCancelId);
                                });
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