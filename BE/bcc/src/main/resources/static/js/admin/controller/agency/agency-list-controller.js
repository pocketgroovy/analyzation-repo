(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('AgencyListController',
        ['$scope', 'errorHandler', '$modal', 'agencyResource', 'agencyType', 'userMemoResource',
        function($scope, errorHandler, $modal, agencyResource, agencyType, userMemoResource) {
            var ctrl = this;

            ctrl.agencyType = agencyType;

            ctrl.search = {
                    column : null,
                    value : null
            };

            ctrl.sort = {
                    column : null,
                    value : null
            };
            

            var domain = window.location.hostname;
            if(domain == "localhost")domain += ":8080";
            ctrl.castIntroductionUrl = window.location.protocol + "//" + domain + "/cast/public/register?agencyCode=";
            ctrl.clientIntroductionUrl = window.location.protocol + "//" + domain + "/client/public/register/agency?code=";

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
              agencyResource.getPageWithAgencyLight({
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

            // 新規登録
            ctrl.openCreateModal = function () {
                $modal.open({
                    templateUrl: 'agency_create_modal',
                    controller: 'AgencyRegisterController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                      agency : function () {
                            return null;
                        },
                        userMemo: function () {
                            return null; 
                        }
                    }
                });
            };

            // 編集
            ctrl.openEditModal = function (agencyId, userId, adminRole) {
                agencyResource.get({id: agencyId},
                    function (data) {
                        console.log(adminRole);
                        ctrl.agency = data;
                        userMemoResource.get({userId: userId},
                            function (data) {
                                $modal.open({
                                    templateUrl: 'agency_edit_modal',
                                    controller: 'AgencyRegisterController as ctrl',
                                    size: 'lg',
                                    backdrop: 'static',
                                    resolve: {
                                        agency: function () {
                                            return {
                                                agency: angular.copy(ctrl.agency),
                                                adminRole: adminRole
                                            }
                                        },
                                        userMemo: function () {
                                            return {
                                                info: angular.copy(data.userMemo)
                                            }
                                        }
                                    }
                                });
                            })
                    }, function (e) {
                        errorHandler.handle(e);
                    }
                );
            };

            // 検索時設定
            ctrl.search = function () {
            	if(ctrl.check.agencyNameSelected && ctrl.check.agencyCodeSelected){
            		ctrl.search.column = 'all';
            	}else if(ctrl.check.agencyCodeSelected){
            		ctrl.search.column = 'agencyCode';
            	}else if(ctrl.check.agencyNameSelected){
            		ctrl.search.column = 'agencyName';
            	}
                
                ctrl.search.value = ctrl.searchText;
                ctrl.page.number = 1;
                ctrl.load();
            };

            // ソート時設定
            ctrl.sort = function (value,order) {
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