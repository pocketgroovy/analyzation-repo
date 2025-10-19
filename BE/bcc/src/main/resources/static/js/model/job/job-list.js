(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobListController',["$scope", "$modal", "errorHandler", "$window", "$location", "castOfferTypeValueResource", "prefectureValue", "jobListResource",
		function($scope, $modal, errorHandler, $window, $location, castOfferTypeValueResource, prefectureValue, jobListResource){
			var ctrl = this;

			// hblab add 01/04/2021
			var offerTypeValue = {};
			castOfferTypeValueResource.query({}, function (response) {
				for(var i = 0 ; i < response.length ; i++){
					offerTypeValue[response[i].value] = response[i].label;
				}
			});
			ctrl.showOptions = false;
			ctrl.options = [
				{key: '新着順', value: ''},
				{key: '締切日順', value: 'recruitment_end_datetime'},
				{key: '報酬金額順', value: 'reward_amount'}
			];
			ctrl.selectedOption = ctrl.options[0];

			ctrl.toggleOptions = function() {
				ctrl.showOptions = !ctrl.showOptions;
			};
			ctrl.selectOption = function(option) {
				ctrl.selectedOption = option;
				ctrl.showOptions = false;
				ctrl.sort(option.value);
			};
			// end hblab add 01/04/2021
			ctrl.offerTypeValue = offerTypeValue;

			ctrl.searchGenre = [""];
			ctrl.searchRegion = [""];

            // 検索対象（1:すべて、2: オーディションのみ
            ctrl.searchType = 1; // 初期値 1:すべて

			ctrl.init = function(castGenreList, regionList, defaultSearchType) {
				ctrl.searchGenre = castGenreList;
				ctrl.searchRegion = regionList;
				if (defaultSearchType != null) {
					ctrl.searchType = defaultSearchType;
				}
			};
			ctrl.formatDate = function (input) {
				const date = new Date(input);

				const year = date.getFullYear();
				const month = date.getMonth() + 1; // Months are zero-indexed in JS
				const day = date.getDate();

				// Get the day of the week in Japanese
				const daysOfWeek = ['日', '月', '火', '水', '木', '金', '土'];
				const dayOfWeek = daysOfWeek[date.getDay()];

				// Format the date in the desired Japanese format
				return '応募締切：' + year + '年' + month + '月' + day + '日' + '（' + dayOfWeek + '）' + 'まで';
			};

			ctrl.sort = {
					column : null
			};

			ctrl.formatMoney = function (money) {
				return money.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
			};

			// 稼働都道府県表示
			ctrl.getWorkPrefectures = function(workPrefectureId) {
				var prefectureList = workPrefectureId.split(',');
				var prefectures = "";
				var count = 0;
				for (var i = 0; i < prefectureList.length; i++) {
					if (Number(prefectureList[i]) == 1) {
						if (count == 0) {
							prefectures = prefectures + prefectureValue[i + 1];
						} else {
							return prefectures + ' 他';
						}
						count += 1;
					}
				}
				return prefectures;
			};
			ctrl.differenceInDays = function(date1, date2) {
				const oneDay = 86400000; // milliseconds in one day
				return Math.round((date1 - date2) / oneDay);
			};

			ctrl.differenceInHours = function(date1, date2) {
				const oneHour = 3600000; // milliseconds in one hour
				return Math.round((date1 - date2) / oneHour);
			};

			ctrl.countTime = function (deadline) {
				const now = new Date();
				const daysDifference = ctrl.differenceInDays(deadline, now);

				if (daysDifference > 30) {
					return null; // Hidden if more than 30 days
				} else if (daysDifference >= 1) {
					return `残り${daysDifference}日`;
				} else {
					const hoursDifference = ctrl.differenceInHours(deadline, now);
					return `残り${hoursDifference}時間`;
				}
			};

			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {
				jobListResource.getPage({
					number: ctrl.page.number - 1,
					size: ctrl.page.size,
					searchGenreColumn: ctrl.searchGenre,
					searchRegionColumn : ctrl.searchRegion,
					searchType: ctrl.searchType,
					sortColumn : ctrl.sort.column,
					order: null
				}, function (data) {
					ctrl.page = data;
					ctrl.page.number++;
					ctrl.getAdditionCss(ctrl.page.content);
				}, function (err) {
					errorHandler.castUiHandle(err);
				});
			};

			ctrl.getAdditionCss = function (jobs) {
				let additionCss = "";
				for (let i = 0; i < jobs.length; i ++) {
					let url = "/uploaded/job/" + jobs[i].jobId + "/" + jobs[i].mainImg + "?d=690";
					let style = "#container" + i + ":before {background-image: url(" + url + ")}";
					additionCss += style;
				}
				let style = "<style>" + additionCss + "</style>";
				angular.element("head").append(style);
			};

			ctrl.sort = function(sortColumn){
				ctrl.sort.column = sortColumn;
				ctrl.page.number = 1;
				ctrl.load();
			}

			ctrl.openJobRefine = function() {
				$window.location.href = '/cast/job/search/refine?genre=' + ctrl.searchGenre + '&region=' + ctrl.searchRegion + '&type=';
			}

			// 画面遷移
			ctrl.pageChange = function (path) {
				$window.location.pathname = path;
			};

			// 詳細画面
			ctrl.openDetailModal = function (job,auth) {
				$window.location.pathname = '/cast/job/' + job.jobId;
			};

            ctrl.searchByType = function(searchType) {
                ctrl.page.number = 1;
                ctrl.searchType = searchType;
                ctrl.load();
            }
  }]);
})();
