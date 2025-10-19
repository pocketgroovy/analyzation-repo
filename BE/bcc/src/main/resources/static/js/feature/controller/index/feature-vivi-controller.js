(function(){
	'use strict';
	// Growth Cloud メインアプリケーション作成
		var app = angular.module('BijinApp');
		app.controller('FeatureViviController', ['$scope', '$window', '$timeout', 'castCategoryGenreValue',
			function($scope, $window, $timeout, castCategoryGenreValue) {
				var ctrl = this;
				
				ctrl.init = function(casts, project, featureType, role, tags){
					ctrl.casts = casts;
					ctrl.project = project;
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

		        // 指名オファー依頼
		        ctrl.offerClickForVivi = function (project) {
                    $timeout(function() {
						$window.location.href = '/client/cast-offer?casts=' + project.profileCode;
					},500);
                }
			}
		]);
})();