(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ViolationListController', ['errorHandler', 'violationResource', '$scope', '$modal', '$q', 'prefectureValue',
        function(errorHandler, violationResource, $scope, $modal, $q, prefectureValue) {
            var ctrl = this;

            ctrl.addActivateValue = function(violation) {
                if(violation.userStatus == 0){
                    return "nonActivate";
                }
            }
            
            ctrl.hintForId = {
                    num   : /^[0-9０-９]*$/,
                    place : "部分一致"
            };

            ctrl.searchColumn = {
                    word  : false,
                    cast  : false,
                    code  : false,
                    token : false,
                    value : null
            }

            ctrl.sort = {
                    column : null,
                    value  : null
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                violationResource.getPage({
                    number      : ctrl.page.number - 1,
                    size        : ctrl.page.size,
                    freeWord    : ctrl.searchColumn.word,
                    castName    : ctrl.searchColumn.cast,
                    profileCode : ctrl.searchColumn.code,
                    jobToken    : ctrl.searchColumn.token,
                    searchValue : ctrl.searchColumn.value,
                    sortColumn  : ctrl.sort.column,
                    order       : ctrl.sort.value
                }, function (data) {
                    console.log(data);
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // 詳細画面
            ctrl.openDetailModal = function (violation) {
                $modal.open({
                    templateUrl : 'violation_detail_modal',
                    controller  : 'ViolationDetailController as ctrl',
                    size        : 'lg',
                    resolve: {
                        violation : function () {
                            return {
                                violation : angular.copy(violation)
                            }
                        }
                    }
                });
            }

            // 検索時設定
            ctrl.search = function () {
                ctrl.searchColumn.word   = ctrl.violation.word;
                ctrl.searchColumn.cast   = ctrl.violation.cast;
                ctrl.searchColumn.code   = ctrl.violation.code;
                ctrl.searchColumn.token  = ctrl.violation.token;
                ctrl.searchColumn.column = ctrl.makeColumnName();
                ctrl.searchColumn.value  = ctrl.violation.keyword;
                ctrl.sort.column   = null;
                ctrl.sort.value    = null;
                ctrl.page.number   = 1;
                
                ctrl.load();
            }

            // ソート時設定
            ctrl.sort = function (value) {
                ctrl.searchColumn.word   = ctrl.violation.word;
                ctrl.searchColumn.cast   = ctrl.violation.cast;
                ctrl.searchColumn.code   = ctrl.violation.code;
                ctrl.searchColumn.token  = ctrl.violation.token;
                ctrl.searchColumn.column = ctrl.makeColumnName();
                ctrl.searchColumn.value  = ctrl.violation.keyword;
                ctrl.sort.column   = value;
                ctrl.sort.value    = ctrl.sort.value == "desc" ? "asc" : "desc"
                ctrl.page.number   = 1;

                ctrl.load();
            }

            // クリア時設定
            ctrl.clear = function () {
            	ctrl.searchColumn.word   = false;
                ctrl.searchColumn.cast   = false;
                ctrl.searchColumn.code   = false;
                ctrl.searchColumn.token  = false;
                ctrl.searchColumn.column = null;
                ctrl.searchColumn.value  = null;
                ctrl.sort.column   = null;
                ctrl.sort.value    = null;
                ctrl.page.number   = 1;
                
                ctrl.violation.word    = false;
                ctrl.violation.cast    = false;
                ctrl.violation.code    = false;
                ctrl.violation.token   = false;
                ctrl.violation.keyword = null;
                
                ctrl.load();
            }

            ctrl.makeColumnName = function() {
            	var rtnTxt = '';
            	var txtAnd = ' & ';
            	
            	var searchOpt    = [ctrl.searchColumn.word, ctrl.searchColumn.cast, ctrl.searchColumn.code, ctrl.searchColumn.token];
            	var searchOptTxt = ['フリーワード', 'キャスト名', 'プロフィールコード', '案件コード'];
            	
            	for (var i = 0; i < searchOpt.length; i++){
            		if (i == 0) {
            			if (searchOpt[i]) rtnTxt += searchOptTxt[i];
            		} else {
            			if (rtnTxt.length > 0 && rtnTxt.substring(rtnTxt.length-txtAnd.length) != txtAnd && searchOpt[i]) 
            				rtnTxt += txtAnd + searchOptTxt[i];
            			else if (searchOpt[i]) 
            				rtnTxt += searchOptTxt[i];
            		}
            	}
            	
            	return rtnTxt;
            }
        }
    ]);
})();
