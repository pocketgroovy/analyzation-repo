(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastDetailListController',
        ['errorHandler', '$scope', '$modal', '$q', "approvalStatus", 'prefectureValue', 'adminCastDetailResource', '$timeout', 'bootstrapModal', 'jobResource',
            function (errorHandler, $scope, $modal, $q, approvalStatus, prefectureValue, adminCastDetailResource, $timeout, bootstrapModal, jobResource) {
                var ctrl = this;

                ctrl.nowDate = new Date();

                ctrl.settlementDateType = {
                    '': "--",
                    1: "決済日時",
                    2: "出演日"
                };

                ctrl.searchval = {
                    profileCode: null,
                    modelName: null,
                    orderId: null,
                    jobId: null,
                    jobName: null,
                    lastName: null,
                    firstName: null,
                };

                ctrl.sort = {
                    column: null,
                    value: null
                };

                ctrl.check = {
                    profileCodeSelected: null,
                    modelNameSelected: null,
                    orderIdSelected: null,
                    jobIdSelected: null,
                    jobNameSelected: null,
                    lastNameSelected: null,
                    firstNameSelected: null
                };

                ctrl.setSearchval = function () {
                    ctrl.searchval.profileCode = ctrl.check.profileCodeSelected ? ctrl.searchText : null;
                    ctrl.searchval.modelName = ctrl.check.modelNameSelected ? ctrl.searchText : null;
                    ctrl.searchval.orderId = ctrl.check.orderIdSelected ? ctrl.searchText : null;
                    ctrl.searchval.jobId = ctrl.check.jobIdSelected ? ctrl.searchText : null;
                    ctrl.searchval.jobName = ctrl.check.jobNameSelected ? ctrl.searchText : null;
                    ctrl.searchval.lastName = ctrl.check.lastNameSelected ? ctrl.searchText : null;
                    ctrl.searchval.firstName = ctrl.check.firstNameSelected ? ctrl.searchText : null;
                };

                ctrl.search = function () {
                    ctrl.setSearchval();
                    ctrl.sort.column = null;
                    ctrl.sort.value = null;
                    ctrl.page.number = 1;
                    ctrl.load();
                };

                ctrl.searchType = function () {
                    return;
                };

                function getDateString(date) {
                    if (!date) {
                        return null;
                    }
                    return date.getFullYear() + "/" + ("0" + (date.getMonth() + 1)).slice(-2) + "/" + ("0" + date.getDate()).slice(-2);
                }

                ctrl.load = function () {
                    if (ctrl.page.number == 0) {
                        ctrl.page.number = 1;
                    }
                    adminCastDetailResource.getPage({
                        number: ctrl.page.number - 1,
                        size: ctrl.page.size,
                        profileCode: ctrl.check.profileCodeSelected ? ctrl.check.profileCodeSelected : false,
                        modelName: ctrl.check.modelNameSelected ? ctrl.check.modelNameSelected : false,
                        orderId: ctrl.check.orderIdSelected ? ctrl.check.orderIdSelected : false,
                        jobId: ctrl.check.jobIdSelected ? ctrl.check.jobIdSelected : false,
                        jobName: ctrl.check.jobNameSelected ? ctrl.check.jobNameSelected : false,
                        firstName: ctrl.check.firstNameSelected ? ctrl.check.firstNameSelected : false,
                        lastName: ctrl.check.lastNameSelected ? ctrl.check.lastNameSelected : false,
                        searchValue: ctrl.searchText ? ctrl.searchText.trim() : "",
                        searchDateType: ctrl.search.item ? ctrl.search.item : 0,
                        startDate: getDateString(ctrl.search.paymentPeriodStart),
                        endDate: getDateString(ctrl.search.paymentPeriodEnd),
                        startAmount: ctrl.search.startAmount,
                        endAmount: ctrl.search.endAmount,
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                };

                ctrl.sort = function (sortColumn, value) {
                    ctrl.sort.column = sortColumn;
                    ctrl.sort.value = value;
                    ctrl.page.number = 1;
                    ctrl.load();
                };

                // 詳細画面
                ctrl.openJobDetailModal = function (jobId) {
                    jobResource.getJobById({
                        id: jobId
                    }, function (data) {
                        $modal.open({
                            templateUrl: 'job_detail_modal',
                            controller: 'JobDetailController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return angular.copy(data);
                                }
                            }
                        });
                    });
                };

                ctrl.openDetailPage = function (jobId, modelId) {
                    window.open(`/admin/report/detail?jobId=${jobId}&modelId=${modelId}`, "_blank");
                };

                ctrl.openSettlementModal = function (settlement, adminRole) {
                    $modal.open({
                        templateUrl: 'settlement_detail_modal',
                        controller: 'SettlementDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            settlement: function () {
                                return {
                                    settlement: angular.copy(settlement),
                                    adminRole: adminRole
                                };
                            }
                        }
                    }).result.then(function () {
                        ctrl.load();
                    });
                };

                ctrl.openSubscriberModal = function (settlement) {
                    $modal.open({
                        templateUrl: 'settlement_subscriber_modal',
                        controller: 'SettlementSubscriberController as ctrl',
                        size: 'lg',
                        resolve: {
                            settlement: function () {
                                return angular.copy({...settlement});
                            }
                        }
                    });
                };

                ctrl.datePicker = function ($event, openFlag) {
                    $event.preventDefault();
                    $event.stopPropagation();
                    $timeout(function () {
                        ctrl[openFlag] = !ctrl[openFlag];
                    });
                };

                ctrl.dateUpdate = function (date, type) {
                    if (type == "start") {
                        ctrl.startLimit = date.getFullYear() + "" + ("0" + (date.getMonth() + 1)).slice(-2) + "" + ("0" + date.getDate()).slice(-2);
                    } else {
                        ctrl.endLimit = date.getFullYear() + "" + ("0" + (date.getMonth() + 1)).slice(-2) + "" + ("0" + date.getDate()).slice(-2);
                    }
                };

                ctrl.init = function () {
                    ctrl.csvPeriodStart = ctrl.nowDate;
                    ctrl.csvPeriodEnd = ctrl.nowDate;
                    ctrl.dateUpdate(ctrl.csvPeriodStart, 'start');
                    ctrl.dateUpdate(ctrl.csvPeriodEnd, 'end');
                };

                ctrl.checkClientName = function (client) {
                    if (client.typeId === 1) {
                        if (client.usageCorporateAbbreviation === 0) {
                            return client.companyName;
                        }
                        if (client.usageCorporateAbbreviation === 1) {
                            return client.corporateAbbreviation + client.companyName;
                        }
                        if (client.usageCorporateAbbreviation === 2) {
                            return client.companyName + client.corporateAbbreviation;
                        }
                    }
                    return client.companyName;
                };

            }
        ]).config(["datepickerConfig", "datepickerPopupConfig", function (datepickerConfig, datepickerPopupConfig) {
        angular.extend(datepickerConfig, {
            showWeeks: false,
            formatDay: 'd'
        });

        angular.extend(datepickerPopupConfig, {
            currentText: '今日',
            clearText: 'クリア',
            closeText: '閉じる'
        });
    }]);
})();
