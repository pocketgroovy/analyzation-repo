(function(){
    'use strict';
    var app = angular.module('BijinApp');
		app.controller('CastlistGenreIndexController', ['$scope', '$window', '$localStorage',
			function($scope, $window, $localStorage) {
				var ctrl = this;

                $localStorage.$reset();
                $scope.$storage = $localStorage.$default({
                    searchParam: null,
                    before: null,
                    checkValue: null
                });

                ctrl.init = function(castgenreList) {
                    ctrl.castgenreList = castgenreList;
                };

				ctrl.pageChange = function(path){
					$window.location.pathname = path;
				};

			}
		]);
})();