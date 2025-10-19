(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientListController', ['errorHandler', 'clientResource', '$scope', '$modal', '$q', 'prefectureValue', 'bootstrapModal', 'userMemoResource',
        function(errorHandler, clientResource, $scope, $modal, $q, prefectureValue, bootstrapModal, userMemoResource) {
            var ctrl = this;

            ctrl.addActivateValue = function(client) {
                if(client.userStatus == 0){
                    return "nonActivate";
                }
            }
            
            ctrl.settlementOrderAccountTypes = {
                0: "合否確定済",
                1: "決済確定済",
                2: "合否確定済"
            };

            // js/client/value/配下のJSから取得
            ctrl.prefectureValue = prefectureValue;
            ctrl.accountType = {
                0: "その他",
                1: "従量",
                2: "定額"
            }


            ctrl.hintForId = {
                    num : /^[0-9０-９]*$/,
                    place : "部分一致"
            };

            ctrl.searchValue = {
                    cid : false,
                    cmail : false,
                    cname : false,
                    ckana : false,
                    caddr : false,
                    agent : false,
                    value : null
            }

            ctrl.sort = {
                    column : null,
                    value : null
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                clientResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    clientId : ctrl.searchValue.cid,
                    mailAddress : ctrl.searchValue.cmail,
                    companyName : ctrl.searchValue.cname,
                    kanaCompanyName : ctrl.searchValue.ckana,
                    companyAddress : ctrl.searchValue.caddr,
                    agentCode : ctrl.searchValue.agent,
                    searchValue : getClientId(ctrl.searchValue.value),
                    sortColumn: ctrl.sort.column,
                    order: ctrl.sort.value
                }, function (data) {
                    console.log(data);
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // Get client real id
            function getClientId(clientIdRaw) {
                if (clientIdRaw && clientIdRaw.includes("CC")) {
                    return clientIdRaw.split("CC")[1];
                }
                return clientIdRaw;
            }

            // 詳細画面
            ctrl.openDetailModal = function (client, adminRole) {
                userMemoResource.get({userId: client.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'client_detail_modal',
                            controller: 'ClientDetailController as ctrl',
                            size: 'lg',
                            resolve: {
                                client: function () {
                                    return {
                                        client: angular.copy(client),
                                        agency: ctrl.agency,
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
            }

            // 検索時設定
            ctrl.search = function () {
                ctrl.searchValue.cid = ctrl.client.cid;
                ctrl.searchValue.cmail = ctrl.client.cmail;
                ctrl.searchValue.cname = ctrl.client.cname;
                ctrl.searchValue.ckana = ctrl.client.ckana;
                ctrl.searchValue.caddr = ctrl.client.caddr;
                ctrl.searchValue.agent = ctrl.client.agent;
                ctrl.searchValue.column = ctrl.makeColumnName();
                ctrl.searchValue.value = ctrl.client.keyword;
                ctrl.sort.column = null;
                ctrl.sort.value = null;
                ctrl.page.number = 1;
                ctrl.load();
            }

            // ソート時設定
            ctrl.sort = function (value) {
                ctrl.searchValue.cid = ctrl.client.cid;
                ctrl.searchValue.cmail = ctrl.client.cmail;
                ctrl.searchValue.cname = ctrl.client.cname;
                ctrl.searchValue.ckana = ctrl.client.ckana;
                ctrl.searchValue.caddr = ctrl.client.caddr;
                ctrl.searchValue.agent = ctrl.client.agent;
                ctrl.searchValue.column = ctrl.makeColumnName();
                ctrl.searchValue.value = ctrl.client.keyword;
                ctrl.sort.column = value;
                ctrl.sort.value = ctrl.sort.value == "desc" ? "asc" : "desc"
                ctrl.page.number = 1;

                ctrl.load();
            }

            // クリア時設定
            ctrl.clear = function () {
                location.reload();
            }

            ctrl.makeColumnName = function() {
            	var rtnTxt = '';
            	var txtAnd = ' & ';
            	
            	if (ctrl.search.cid) rtnTxt += 'クライアントID';
            	
            	if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && ctrl.search.cmail) 
            		rtnTxt += txtAnd + 'メールアドレス';
            	else if (ctrl.search.cmail) 
                    rtnTxt += 'メールアドレス';
                    
            	if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && ctrl.search.cname) 
                    rtnTxt += txtAnd + '社名';
                else if (ctrl.search.cname) 
                    rtnTxt += '社名';

            	if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && ctrl.search.ckana) 
            		rtnTxt += txtAnd + '社名（カナ）';
            	else if (ctrl.search.ckana) 
            		rtnTxt += '社名（カナ）';
            	
            	if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && ctrl.search.caddr) 
            		rtnTxt += txtAnd + '住所';
            	else if (ctrl.search.caddr) 
            		rtnTxt += '住所';
            	
            	if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && ctrl.search.agent) 
            		rtnTxt += txtAnd + '所属';
            	else if (ctrl.search.agent) 
            		rtnTxt += '所属';
            	
            	return rtnTxt;
            }

            ctrl.outputCsv = function() {
                clientResource.outputCsv(function (data) {
                  bootstrapModal.alert('CSV出力処理を受け付けました。').result.then();
                }, function (err) {
                  errorHandler.handle(err);
                  console.log(err);
                });
            };

            ctrl.activate = function(client) {
                clientResource.activateClient({
                    id: client.id
                }, function (data) {
                    console.log(data);
                    bootstrapModal.alert('ステータスが更新されました').result.then(function () {
                        ctrl.search();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            ctrl.checkClientName = function (client) {
                if (client.typeId === 1) {
                    if (client.usageCorporateAbbreviation === 0) {
                        return client.name;
                    }
                    if (client.usageCorporateAbbreviation === 1) {
                        return client.corporateAbbreviation + client.name;
                    }
                    if (client.usageCorporateAbbreviation === 2) {
                        return client.name + client.corporateAbbreviation;
                    }
                }
                return client.name;
            }
        }
    ]);
})();
