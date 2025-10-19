(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('NoticeListController',["$scope", "$rootScope", "$filter", "errorHandler", "$window","noticeGenreValue", "noticeCategoryType",
        function($scope, $rootScope, $filter ,errorHandler, $window, noticeGenreValue, noticeCategoryType){
            var ctrl = this;

            ctrl.noticeGenreValue = noticeGenreValue;
            ctrl.noticeCategoryType = noticeCategoryType;

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                noticeResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.castUiHandle(err);
                });
            };

            // 詳細画面
            ctrl.openDetailModal = function (notice) {
                $window.location.pathname = '/cast/notice/' + notice.id;
            };
        }]);
})();