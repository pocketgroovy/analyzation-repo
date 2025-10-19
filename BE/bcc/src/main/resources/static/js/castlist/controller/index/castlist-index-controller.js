(function(){
    'use strict';
    var app = angular.module('BijinApp');
		app.controller('CastListIndexController', ['$scope', '$window', "prefectureGroupeValue", "prefectureValue", "homeSearchResource",
			function($scope, $window, prefectureGroupeValue, prefectureValue, homeSearchResource) {
				var ctrl = this;
		        ctrl.prefectureGroupeValue = prefectureGroupeValue;
		        ctrl.prefectureValue = prefectureValue;
		        ctrl.useSearchValue = [];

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
		        

		        ctrl.paddingZero = function (num, digit) {
		            return ('0000' + num).slice(-1 * digit);
		        }

		        ctrl.calcAge = function(date){

		            if(date){
		                var birth = new Date(date); // ここに誕生日を書いてください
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
		        ctrl.clickCheckBox = function(checkBoxValueList, value){
		            if(checkBoxValueList.indexOf(value) >= 0){
		                checkBoxValueList.splice(checkBoxValueList.indexOf(value), 1)
		            }else{
		                checkBoxValueList.push(value);
		            }
		        }

		        // ページ変換
		        // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
		        ctrl.load = function () {

		            //キーワード検索フォームに値が入力されているか判定
		            if(ctrl.searchParam.keyword == "")ctrl.searchParam.keyword = null;

		            homeSearchResource.getPage({
		                agencyCode: ctrl.agencyCode,
		                number: ctrl.page.number - 1,
		                size: ctrl.page.size,
		                regionIds : ctrl.searchParam.regionIds,
		                minAge: ctrl.searchParam.minAge,
		                maxAge: ctrl.searchParam.maxAge,
		                minHeight: ctrl.searchParam.minHeight,
		                maxHeight: ctrl.searchParam.maxHeight,
		                keyword: ctrl.searchParam.keyword,
		                order: ctrl.searchParam.order,
		                sortColumn: ctrl.searchParam.sortColumn
		            }, function (data) {
		                ctrl.page = data;
		                ctrl.page.number++;
		                if(ctrl.searchParam.keyword != null){
		                    ctrl.useSearchValue.push(ctrl.searchParam.keyword);
		                }
		                if(ctrl.searchParam.minHeight != null){
		                    ctrl.useSearchValue.push(ctrl.searchParam.minHeight + "cm以上");
		                }
		                if(ctrl.searchParam.maxHeight != null){
		                    ctrl.useSearchValue.push(ctrl.searchParam.maxHeight + "cm以下");
		                }
		                if(ctrl.searchParam.minAge != null){
		                    ctrl.useSearchValue.push(ctrl.searchParam.minAge + "歳以上");
		                }
		                if(ctrl.searchParam.maxAge != null){
		                    ctrl.useSearchValue.push(ctrl.searchParam.maxAge + "歳以下");
		                }
		                for(var i=0;i < 7;i++){
		                    if(ctrl.checkValue[i]){
		                        ctrl.useSearchValue.push(ctrl.prefectureGroupeValue[i+1]);
		                    }
		                }
		            }, function (err) {
		                errorHandler.handle(err);
		            });
		        };

		        // 絞り込み検索時設定
		        ctrl.search = function () {
		            ctrl.useSearchValue = [];
		            ctrl.searchParam.keyword = null;
		            ctrl.searchParam.order = null;
		            ctrl.searchParam.sortColumn = null;
		            ctrl.page.number = 1;
		            ctrl.load();
		        };
		        
		        ctrl.sort = function (sortColumn,order){
		            ctrl.searchParam.order = order;
		            ctrl.searchParam.sortColumn = sortColumn;
		            ctrl.page.number = 1;
		            ctrl.load();
		        	
		        }

		        // キーワード検索時設定
		        ctrl.keywordSearch = function () {
		            ctrl.useSearchValue = [];
		            ctrl.searchParam.regionIdList = [0];
		            ctrl.searchParam.minAge = null;
		            ctrl.searchParam.maxAge = null;
		            ctrl.searchParam.minHeight = null;
		            ctrl.searchParam.maxHeight = null;
		            ctrl.searchParam.order = null;
		            ctrl.searchParam.sortColumn = null;
		            ctrl.page.number = 1;
		            ctrl.load();
		        }
		          
		        ctrl.clear = function(){
		        	ctrl.useSearchValue = [];
		            ctrl.searchParam.regionIdList = [0];
		            ctrl.searchParam.regionIds = [0];
		            for(var i=0;i < 7;i++){
		                ctrl.checkValue[i] = false;
		            }
		            ctrl.searchParam.keyword = null;
		            ctrl.searchParam.minAge = null;
		            ctrl.searchParam.maxAge = null;
		            ctrl.searchParam.minHeight = null;
		            ctrl.searchParam.maxHeight = null;
		            ctrl.page.number = 1;
		            ctrl.load();
		        }
		          
				
				ctrl.init = function(agencyCode, page, role, img){
					ctrl.agencyCode = agencyCode;
					ctrl.page = page;
					ctrl.role = role;
					ctrl.img = img;
				}

//				ctrl.sharefacebook = function(){
//					$window.open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/castlist/", "_blank" ) ;
//				}

				ctrl.pageChange = function(path){
					$window.location.pathname = path;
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
			}
		]);
})();