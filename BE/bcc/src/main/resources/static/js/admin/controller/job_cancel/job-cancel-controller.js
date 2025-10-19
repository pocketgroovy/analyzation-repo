(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobCancelController',
        ['errorHandler', '$scope', '$modal', '$q', '$window', 'jobCancelResource', 'modalResolver', 'bootstrapModal',
            function (errorHandler, $scope, $modal, $q, $window, jobCancelResource, modalResolver, bootstrapModal) {
                var ctrl = this;
                ctrl.chooseOrderId = false;
                ctrl.chooseProfileCode = false;
                ctrl.chooseJobId = false;
                ctrl.keyword = null;
                ctrl.jobCancelDetail = null;
                ctrl.isSearch = false;
                ctrl.typeahead_list = [];
                ctrl.hintList = [];
                ctrl.filteredData = [];
                ctrl.statusOptions = [
                    { value: 0, label: '未処理' },
                    { value: 1, label: '承認済' },
                    { value: 2, label: '否認' },
                ];

                ctrl.filterByStatus = function () {
                    const pageData = {
                        keyword: (ctrl.chooseOrderId || ctrl.chooseProfileCode || ctrl.chooseJobId) ? ctrl.keyword : null,
                        chooseOrderId: ctrl.chooseOrderId,
                        chooseProfileCode: ctrl.chooseProfileCode,
                        chooseJobId: ctrl.chooseJobId,
                        isSearch: ctrl.isSearch,
                        pageNumber: ctrl.page.metadata.pageNumber,
                        pageSize: ctrl.page.metadata.pageSize,
                        jobCancelStatus: ctrl.selectedStatus
                    };
                    jobCancelResource.getPage(pageData, function (data) {
                        ctrl.page = data;
                        ctrl.filteredData =  ctrl.page.data;
                        sessionStorage.setItem('jobPageData', JSON.stringify(pageData));
                    });
                };

                ctrl.selectedStatus = 3;

                ctrl.init = function (data, adminRole) {
                    ctrl.adminRole = adminRole;
                    ctrl.page = data;
                    ctrl.filteredData = ctrl.page.data;
                    ctrl.loadOfferId();
                }

                ctrl.updateHint = function () {
                    if(ctrl.chooseJobId && !ctrl.chooseOrderId && !ctrl.chooseProfileCode) {
                        ctrl.hintList = ctrl.typeahead_list;
                    } else {
                        ctrl.hintList = [];
                    }
                }

                ctrl.formatJobCancelStatus = function (status) {
                    if (status === 0) {
                        return '未処理';
                    } else if (status === 1) {
                        return '承認済';
                    } else if (status === 2) {
                        return '否認';
                    }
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

                ctrl.search = function () {
                    ctrl.isSearch = true;
                    ctrl.page.metadata.pageNumber = 1;
                    ctrl.load();
                }

                ctrl.load = function () {
                    const pageData = {
                        keyword: (ctrl.chooseOrderId || ctrl.chooseProfileCode || ctrl.chooseJobId) ? ctrl.keyword : null,
                        chooseOrderId: ctrl.chooseOrderId,
                        chooseProfileCode: ctrl.chooseProfileCode,
                        chooseJobId: ctrl.chooseJobId,
                        isSearch: ctrl.isSearch,
                        pageNumber: ctrl.page.metadata.pageNumber,
                        pageSize: ctrl.page.metadata.pageSize,
                        jobCancelStatus: ctrl.selectedStatus
                    };
                    jobCancelResource.getPage(pageData, function (data) {
                        ctrl.page = data;
                        ctrl.filteredData =  ctrl.page.data;
                        ctrl.metadata = data.metadata;
                        sessionStorage.setItem('jobPageData', JSON.stringify(pageData));
                    });
                }

                ctrl.loadOfferId = function () {
                    jobCancelResource.getAll({

                    }, function (data) {
                        for (let i = 0; i < data.length; i ++) {
                            ctrl.typeahead_list.push(ctrl.formatPrefixJobId(data[i].jobType, data[i].clientType) + data[i].jobId.toString().padStart(13, '0'));
                            ctrl.typeahead_list.push(data[i].jobToken);
                        }
                    });
                };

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

                ctrl.openJobCancelDetail = async function(jobCancelId ) {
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
                                        jobCancelDetail: ctrl.jobCancelDetail,
                                        setFilteredData: function (data) {
                                            ctrl.filteredData = data;
                                        },
                                        setMetaData: function (metadata) {
                                            ctrl.page.metadata.total = metadata.total;
                                            ctrl.page.metadata.pageNumber = metadata.pageNumber;
                                        }
                                    };
                                }
                            }
                        });
                    } catch (err) {
                        errorHandler.handle(err);
                    }
                }

                ctrl.openCreateJobCancelModal = function () {
                    $modal.open({
                        templateUrl: 'job_cancel_create_modal',
                        controller: 'JobCancelCreateController as ctrl',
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
                }

                ctrl.getJobDetail = function (jobId) {
                    var deferred = $q.defer();

                    jobCancelResource.getJobDetail({jobId: jobId},
                        function (res) {
                            deferred.resolve(res);
                        },
                        function (err) {
                            deferred.reject(err);
                        }
                    );

                    return deferred.promise;
                };

                ctrl.openJobDetailModal = async function (jobId) {
                    try {
                        ctrl.jobDetail = await ctrl.getJobDetail(jobId);
                        let modalInstance = $modal.open({
                            templateUrl: 'job_detail',
                            controller: 'JobDetailV2Controller as ctrl',
                            size: 'lg',
                            resolve: {
                                data: function () {
                                    return {
                                        jobDetail: ctrl.jobDetail
                                    };
                                }
                            }
                        });
                    } catch (err) {
                        errorHandler.handle(err);
                    }
                };
            }
        ]);
})();
