(function(){
	'use strict';
	// Growth Cloud メインアプリケーション作成
    angular.module('BijinApp', []);
		var app = angular.module('BijinApp');
		app.controller('FeatureIndexController', ['$scope', '$window',
			function($scope, $window) {
				var ctrl = this;
				
				ctrl.init = function(casts, featureType, role, tags){
					ctrl.casts = casts;
					ctrl.featureType = featureType;
					ctrl.role = role;
					ctrl.tags = tags;
				}

				ctrl.sharefacebook = function(){
					$window.open( "https://www.facebook.com/sharer/sharer.php?u=https://cloudcasting.jp/feature/" + ctrl.featureType, "_blank" ) ;
				}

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