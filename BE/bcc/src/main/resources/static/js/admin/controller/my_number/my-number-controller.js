(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('MyNumberController',
        ['$scope', 'errorHandler', '$modal', 'myNumberResource',
        function($scope, errorHandler, $modal, myNumberResource) {
            var ctrl = this;

            ctrl.search = {
                    column : null,
                    value : null
            };

            ctrl.sort = {
                    column : null,
                    value : null
            };

            /**
             * レコード・画像の削除
             *
             * @param id
             */
            ctrl.delete = function(id) {

                var message = '戻すことはできません。削除しますか？';
                if (window.confirm(message)) {
                    // delete
                    myNumberResource.delete({id: id},
                        function(data) {
                            alert('削除しました');
                            ctrl.page.number = 1;
                            ctrl.load();
                        }, function(err) {

                        }
                    );
                } else {
                }
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function() {
                myNumberResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    searchColumn : ctrl.search.column,
                    searchValue : ctrl.search.value,
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            // 検索時設定
            ctrl.searchMyNumber = function() {
                ctrl.search.value = ctrl.searchText;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // ソート時設定
            ctrl.sort = function (value, order) {
                ctrl.page.number = 1;
                ctrl.sort.column = value;
                ctrl.sort.value = order;
                ctrl.load();
            };

            // クリア時設定
            ctrl.clear = function () {
                ctrl.search.column = 'approvalStatus';
                ctrl.search.value = null;
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.agency.keyword = null;
                ctrl.page.number = 1;
                ctrl.load();
            };
        }
    ]);
})();