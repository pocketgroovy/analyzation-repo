(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('noticeListController', ['errorHandler', 'noticeResource', '$scope', '$modal', 'prefectureValue', '$q', 
        function(errorHandler, noticeResource, $scope, $modal, prefectureValue, $q) {
            var ctrl = this;

            ctrl.titleSearch = null;
            ctrl.freewordChecked = false;
            ctrl.sortColumn = null;
            ctrl.sortValue = null;

            ctrl.sort = function (sortColumn, value) {
                ctrl.sortColumn = sortColumn;
                ctrl.sortValue = value;
                ctrl.page.number = 1;
                ctrl.load();
            };

            ctrl.search = function () {
                if (ctrl.freewordChecked === true) {
                    ctrl.sortColumn = null;
                    ctrl.sortValue = null;
                    ctrl.page.number = 1;
                    ctrl.load();
                }
            };

            ctrl.getTargetCount = function (targetCount) {
                if(targetCount){
                    return targetCount;
                }else{
                    return "-";
                }
            }

            ctrl.load = function () {
                noticeResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    title : ctrl.freewordChecked ? ctrl.titleSearch : null,
                    sortColumn: ctrl.sortColumn,
                    order: ctrl.sortValue
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            ctrl.openCreateModal = function (notice) {
                $modal.open({
                    templateUrl: 'notice_create_modal',
                    controller: 'noticeCreateController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        notice: function () {
                            return null;
                        }
                    }
                });
            };

            ctrl.openDetailModal = function (notice) {
                $modal.open({
                      templateUrl: 'notice_detail_modal',
                      controller: 'noticeDetailController as ctrl',
                      size: 'lg',
                      resolve: {
                          notice: function () {
                              return angular.copy(notice);
                          }
                    }
                });
            };
        }
    ]);
})();
