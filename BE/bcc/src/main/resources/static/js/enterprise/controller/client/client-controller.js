(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('ClientController',
        ['$scope', '$modal', '$location', 'clientResource',
            function($scope, $modal, $location, clientResource) {
                let ctrl = this;
                // 初期設定
                ctrl.clientList = {};
                ctrl.clientOffer = {};
                ctrl.isShowClientList = false;
                ctrl.isShowClientOffer = false;
                
                // sort 初期設定
                ctrl.clientList.sortColumn = 'created';
                ctrl.clientOffer.sortColumn = 'registerDatetime';
                
                ctrl.init = function(registedClientListPage, isShowClientList, registedClientOfferPage, isShowClientOffer) {
                    ctrl.clientList.page = registedClientListPage;
                    ctrl.isShowClientList = isShowClientList;
                    
                    ctrl.clientOffer.page = registedClientOfferPage;
                    ctrl.isShowClientOffer = isShowClientOffer;
                }
                
                //*********************************************
                // 登録されたクライアント一覧   STASRT
                //*********************************************
                
                ctrl.clientList.search = {
                        freeword : null
                };

                ctrl.clientList.sort = {
                        column : 'created',
                        value : 'desc'
                };
                
                // client list sort
                ctrl.clientList.sort = function(sortColumn,order){
                    if (ctrl.clientList.page == null) {
                        return;
                    }
                    ctrl.clientList.page.number = 1;
                    ctrl.clientList.sort.column = sortColumn;
                    if (sortColumn === 'name') {
                        ctrl.clientList.sort.value = 'asc';
                    } else {
                        ctrl.clientList.sort.value = order;
                    }
                    ctrl.clientList.clientListPage();
                }
                
                // client list freeword search
                ctrl.clientList.search = function () {
                    if (ctrl.clientList.page == null) {
                        return;
                    }
                    ctrl.clientList.page.number = 1;
                    ctrl.clientList.search.freeword = ctrl.clientList.search.freeword;
                    ctrl.clientList.clientListPage();
                };
                
                // client list api call
                ctrl.clientList.clientListPage = function () {
                    clientResource.getPage({
                        number: ctrl.clientList.page.number -1,
                        freeword : ctrl.clientList.search.freeword,
                        sortColumn: ctrl.clientList.sort.column,
                        order: ctrl.clientList.sort.value
                    }, function (data) {
                        ctrl.clientList.page = data;
                        ctrl.clientList.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };
                
                //*********************************************
                // 登録されたクライアント一覧   END
                //*********************************************
                
                //*********************************************
                // 登録されたクライアントのオファー START
                //*********************************************
                ctrl.clientOffer.search = {
                        searchValue : null
                };

                ctrl.clientOffer.sort = {
                        column : 'registerDatetime',
                        value : 'desc'
                };
                
                // client list offer sort
                ctrl.clientOffer.sort = function(sortColumn,order){
                    if (ctrl.clientOffer.page == null) {
                        return;
                    }
                    ctrl.clientOffer.page.number = 1;
                    ctrl.clientOffer.sort.column = sortColumn;
                    if (sortColumn === 'jobName') {
                        ctrl.clientOffer.sort.value = 'asc';
                    } else {
                        ctrl.clientOffer.sort.value = 'desc';
                    }
                    
                    ctrl.clientOffer.clientOfferPage();
                };
                
               // client list offer freeword search
                ctrl.clientOffer.search = function () {
                    if (ctrl.clientOffer.page == null) {
                        return;
                    }
                    ctrl.clientOffer.page.number = 1;
                    ctrl.clientOffer.search.searchValue = ctrl.clientOffer.search.searchValue;
                    ctrl.clientOffer.clientOfferPage();
                };
                
               // client list offer api call
                ctrl.clientOffer.clientOfferPage = function () {
                    clientResource.offerPage({
                        number: ctrl.clientOffer.page.number -1,
                        searchValue : ctrl.clientOffer.search.searchValue,
                        searchColumn: 'all',
                        sortColumn: ctrl.clientOffer.sort.column,
                        order: ctrl.clientOffer.sort.value
                    }, function (data) {
                        ctrl.clientOffer.page = data;
                        ctrl.clientOffer.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };
                
                //*********************************************
                // 登録されたクライアントのオファー END
                //*********************************************
                
            }
        ]);
})();
