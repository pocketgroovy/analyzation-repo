(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobRefineController',["$scope", "$modal", "errorHandler", "$window", "$location", "castGenreValue", "regionValue",
		function($scope, $modal, errorHandler, $window, $location, castGenreValue, regionValue){
			var ctrl = this;
			ctrl.castGenreValue = castGenreValue;
			ctrl.regionValue = regionValue;

			ctrl.searchGenre = {};
			for (var key in castGenreValue) {
				ctrl.searchGenre[key] = false;
			}
			ctrl.searchRegion = {};
			for (var key in regionValue) {
				ctrl.searchRegion[key] = false;
			}

			//パラメータから選択中のキャストジャンルとお仕事希望エリアを取得
			var params = decodeURI(location.search.substring(1));
			if (params) {
				var param = params.split('&');

				if (param[0]) {
					var param0 = param[0].split('=');
					var genres = param0[1].split(',');
					for (var key in ctrl.searchGenre) {
						for (var i = 0; i < genres.length; i++) {
							if (key == genres[i]) {
								ctrl.searchGenre[key] = true;
							}
						}
					}
				}
				if (param[1]) {
					var region = param[1].split('=');
					var regions = region[1].split(',');
					for (var key in ctrl.searchRegion) {
						for (var i = 0; i < regions.length; i++) {
							if (key == regions[i]) {
								ctrl.searchRegion[key] = true;
							}
						}
					}
				}
			}

			//キャストジャンル選択
			ctrl.selectCastGenre = function(index) {
				ctrl.searchGenre[index] = !ctrl.searchGenre[index];
			}

			//お仕事エリア選択
			ctrl.selectRegion = function(index) {
				ctrl.searchRegion[index] = !ctrl.searchRegion[index];
				//すべてのエリア選択時は、ほかのチェックを外す
				if (index == 0) {
					for (var key in ctrl.searchRegion) {
						if (key != 0) {
							ctrl.searchRegion[key] = false;
						}
					}
				//すべてのエリア以外の選択時は、すべてのエリアチェックを外す
				} else {
					ctrl.searchRegion[0] = false;
				}
			}

			//検索
			ctrl.search = function() {
				var searchCastGenre = [];
				for (var key in ctrl.searchGenre) {
					if (ctrl.searchGenre[key]) {
						searchCastGenre.push(key);
					}
				}
				
				var searchRegion = [];
				for (var key in ctrl.searchRegion) {
					if (ctrl.searchRegion[key]) {
						searchRegion.push(key);
					}
				}

				$window.location.href = '/cast/job/search?genre=' + searchCastGenre + '&region=' + searchRegion;
			}

  }]);
})();
