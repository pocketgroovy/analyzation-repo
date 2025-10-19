(function(){
    'use strict';
    var app = angular.module('BijinApp');
		app.controller('CastlistCastController', ['$localStorage', '$scope', '$window', "prefectureGroupValue", "prefectureValue", 'urlSmallService',
			function($localStorage, $scope, $window, prefectureGroupValue, prefectureValue, urlSmallService) {
				var ctrl = this;
                $scope.$storage = $localStorage;

		        ctrl.prefectureValue = prefectureValue;
		        ctrl.useSearchValue = [];
                ctrl.prefectureGroupValue = [];

				ctrl.init = function(castlist, page){
					ctrl.castlist = castlist;
					ctrl.page = page;
                    ctrl.prefecture();

                    // クエリパラメータ取得（scope処理がうまくいかない場合があるので、２段構え）
                    var arg = new Object;
                    var pair=location.search.substring(1).split('&');
                    for(var i=0;pair[i];i++) {
                        var kv = pair[i].split('=');
                        arg[kv[0]]=kv[1];
                    }
					if ($scope.$storage.searchParam!=null && $scope.$storage.before=="search") {
                        ctrl.searchParam = $scope.$storage.searchParam;
                        ctrl.checkValue = $scope.$storage.checkValue;

                        if (!isEmpty(arg)) ctrl.searchParam.sortColumn=arg.c;

                        ctrl.searchCondition();
		                ctrl.page.number++;
					} else {
                        $scope.$storage = $localStorage.$default({
                            searchParam: null,
                            before: null,
                            checkValue: null
                        });

                        if (!isEmpty(arg)) {
                            ctrl.searchParam = {
                                minAge: (arg.ia!="" ? arg.ia : null),
                                maxAge: (arg.xa!="" ? arg.xa : null),
                                minHeight: (arg.ih!="" ? arg.ih : null),
                                maxHeight: (arg.xh!="" ? arg.xh : null),
                                regionIds: (arg.r!="" ? arg.r : [0]),
                                keyword: (arg.w!="" ? arg.w : null),
                                order: null,
                                sortColumn: (arg.c!="" ? arg.c : null)
                            }

                            var regions = (arg.r).split(',');
                            ctrl.checkValue = [];
                            for(var i=0; i<ctrl.prefectureGroupValue.length; i++){
                                var flag = false;
                                for(var j=1; j<regions[j]+1; j++) {
                                    if(regions[j]==i) {
                                        flag = true;
                                    }
                                }
                                ctrl.checkValue[i] = flag;
                            }

                            ctrl.searchCondition();
                            ctrl.page.number++;
                        } else {
                            ctrl.searchParam = {
                                minAge: null,
                                maxAge: null,
                                minHeight: null,
                                maxHeight: null,
                                regionIds: [0],
                                keyword: null,
                                order: null,
                                sortColumn: null
                            }
                        }
					}

                    ctrl.sortColumn = ctrl.searchParam.sortColumn != null ?  ctrl.searchParam.sortColumn : "priority";

                    //localStorageを初期化
                    $localStorage.$reset();
				}

                function isEmpty(obj){return !Object.keys(obj).length;}

                ctrl.prefecture = function() {
                    var area = null;
                    var area1 = null;
                    var i = 1;
                    for(var key in prefectureGroupValue){
                        area = prefectureGroupValue[key].group;
                        if (area1!=area) {
                            ctrl.prefectureGroupValue[i] = area;
                            area1 = area;
                            i++;
                        }
                    }
                }

                ctrl.searchCondition = function() {
                    if(ctrl.searchParam.keyword != null){
                        ctrl.useSearchValue.push(ctrl.searchParam.keyword);
                    }
                    if(ctrl.searchParam.minHeight != null && ctrl.searchParam.minHeight!=""){
                        ctrl.useSearchValue.push(ctrl.searchParam.minHeight + "cm以上");
                    }
                    if(ctrl.searchParam.maxHeight != null && ctrl.searchParam.maxHeight!=""){
                        ctrl.useSearchValue.push(ctrl.searchParam.maxHeight + "cm以下");
                    }
                    if(ctrl.searchParam.minAge != null && ctrl.searchParam.minAge!=""){
                        ctrl.useSearchValue.push(ctrl.searchParam.minAge + "歳以上");
                    }
                    if(ctrl.searchParam.maxAge != null && ctrl.searchParam.maxAge!=""){
                        ctrl.useSearchValue.push(ctrl.searchParam.maxAge + "歳以下");
                    }
                    // 再格納
                    if (ctrl.searchParam.regionIds.length>1 && !Array.isArray(ctrl.searchParam.regionIds)) {
                        var regionIds = ctrl.searchParam.regionIds.split(',');
                        ctrl.searchParam.regionIds=[];
                        if (regionIds.length>1) {
                            for(let i in regionIds) {
                                ctrl.searchParam.regionIds.push(regionIds[i]);
                            }
                        }
                    } else {
                        if (ctrl.searchParam.regionIds.length==1) ctrl.searchParam.regionIds=[0];
                    }

                    for(var i=0; i<ctrl.prefectureGroupValue.length+1; i++){
                        if(ctrl.checkValue!=null && ctrl.checkValue[i+1]){
                            ctrl.useSearchValue.push(ctrl.prefectureGroupValue[i+1]);
                        }
                    }
                }

		        ctrl.paddingZero = function (num, digit) {
		            return ('0000' + num).slice(-1 * digit);
		        }

		        ctrl.calcAge = function(date){
		            if(date){
		                var birth = new Date(date);
		                var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
		                var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
		                var d2 = ctrl.paddingZero(birth.getDate(), 2);

		                var today = new Date();
		                var y1 = ctrl.paddingZero(today.getFullYear(), 4);
		                var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
		                var d1 = ctrl.paddingZero(today.getDate(), 2);

		                return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + "歳";
		            }else{
		                return "";
		            }
		        }

		        //チェックボックスクリック時
		        ctrl.clickCheckBox = function(value){
                    if (ctrl.searchParam.regionIds.map(Number).includes(value)) {
                        ctrl.searchParam.regionIds = ctrl.searchParam.regionIds.map(Number).filter(e => e != value);
                    } else {
                        ctrl.searchParam.regionIds.push(value);
                    }
		        }

		        // ページ変換
		        // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
		        ctrl.load = function (castlist, page, searchParam, checkValue) {
                    $scope.$storage.searchParam = searchParam;
                    $scope.$storage.checkValue = checkValue;
                    $scope.$storage.before = "search";

                    var url="/castlist/search/"+ castlist.urlCode +"/"+ (page.number-1) +"/"+ page.size + "/"
                        + "?r="+ searchParam.regionIds
                        + "&ia="+ (searchParam.minAge!=null ? searchParam.minAge : "")
                        + "&xa="+ (searchParam.maxAge!=null ? searchParam.maxAge : "")
                        + "&ih="+ (searchParam.minHeight!=null ? searchParam.minHeight : "")
                        + "&xh="+ (searchParam.maxHeight!=null ? searchParam.maxHeight : "")
                        + "&w="+ (searchParam.keyword!=null ? searchParam.keyword : "")
                        + "&c=" + (searchParam.sortColumn!=null ? searchParam.sortColumn : "priority");

                    $window.location.href = url;
		        };

		        // 絞り込み検索時設定
		        ctrl.search = function () {
		            ctrl.useSearchValue = [];
		            ctrl.searchParam.keyword = null;
		            ctrl.searchParam.order = "desc";
		            ctrl.searchParam.sortColumn = null;
		            ctrl.page.number = 1;
		            ctrl.load(ctrl.castlist, ctrl.page, ctrl.searchParam, ctrl.checkValue);
		        };
		        
		        ctrl.sort = function (sortColumn,order){
		            ctrl.searchParam.order = order;
		            ctrl.searchParam.sortColumn = sortColumn;
		            ctrl.page.number = 1;
		            ctrl.load(ctrl.castlist, ctrl.page, ctrl.searchParam, ctrl.checkValue);
		        }

		        // キーワード検索時設定
		        ctrl.keywordSearch = function () {
		            ctrl.useSearchValue = [];
		            ctrl.searchParam.regionIdList = [0];
                    ctrl.searchParam.regionIds = [0];
                    ctrl.checkValue = [];
                    for(var i=0;i < 7;i++){
                        ctrl.checkValue[i+1] = false;
                    }
		            ctrl.searchParam.minAge = null;
		            ctrl.searchParam.maxAge = null;
		            ctrl.searchParam.minHeight = null;
		            ctrl.searchParam.maxHeight = null;
		            ctrl.searchParam.order = "desc";
		            ctrl.searchParam.sortColumn = null;
		            ctrl.page.number = 1;
		            ctrl.load(ctrl.castlist, ctrl.page, ctrl.searchParam, ctrl.checkValue);
		        }
		          
		        ctrl.clear = function(){
		        	ctrl.useSearchValue = [];
		            ctrl.searchParam.regionIdList = [0];
		            ctrl.searchParam.regionIds = [0];
		            ctrl.searchParam.keyword = null;
		            ctrl.searchParam.minAge = null;
		            ctrl.searchParam.maxAge = null;
		            ctrl.searchParam.minHeight = null;
		            ctrl.searchParam.maxHeight = null;
		            ctrl.page.number = 1;
                    ctrl.pageChange("/castlist/" + ctrl.castlist.urlCode);
		        }
		          
				ctrl.pageChange = function(path){
				    localStorage.clear();
                    $localStorage.$reset();
					$window.location.href = path;
				};

				ctrl.openPage = function(path){
					$window.open(path,"_blank");
				};

	            ctrl.words = function (input, chars) {
		            if (isNaN(chars)) return input;
		            if (chars <= 0) return '';
		            if (input && input.length > chars) {
		                input = input.substring(0, chars);
		                return input + '…';
		            }
		            return input;
		        };

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }
			}
		]);
})();