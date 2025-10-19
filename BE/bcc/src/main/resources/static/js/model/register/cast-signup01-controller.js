(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSignUp01Controller', [ '$scope', "$http", "$window", '$q', 'profileRegist01Resource', 'errorHandler',
			function($scope, $http, $window, $q, profileRegist01Resource, errorHandler) {
				var ctrl = this;
				ctrl.invalid = false;

				ctrl.castGenreIds = {
						1 :  false,
						2 :  false,
						3 :  false,
						4 :  false,
						5 :  false,
						6 :  false,
						7 :  false,
						8 :  false,
						9 :  false,
						10 : false,
						11 : false,
						12 : false,
						13 : false
				};

				ctrl.selectCastGenre = function(index) {
					ctrl.castGenreIds[index] = !ctrl.castGenreIds[index];
				}

				// 保存
				ctrl.save = function(cast) {

					//キャストジャンルリスト
					var selectedCastGenreIds = [];
					for(var key in ctrl.castGenreIds){
						if(ctrl.castGenreIds[key])selectedCastGenreIds.push(key);
					}
					if (selectedCastGenreIds.length < 1) {
						ctrl.invalid = true;
					} else {
						cast.selectedCastGenreList = selectedCastGenreIds.join(',');
						profileRegist01Resource.regist({id: cast.id, castGenre: cast.selectedCastGenreList, sysId :cast.sysId},function (data) {
							var url = '/cast/public/profile/register/02/' + cast.id;
							if(cast.sysId){
								url += '?sys_id=' + cast.sysId;
							}
							$window.location.href = url ;
						}, function (err) {
							errorHandler.castUiHandle(err);
							console.log(err);
						});
					}
				}
	}]);
})();
