(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('CastSkillRejectModalController',
		['$modalInstance', '$window', '$modal', 'skillResource', 'errorHandler', 'encId',
		function($modalInstance, $window, $modal, skillResource, errorHandler, encId) {
			var ctrl = this;

            ctrl.init = function () {
                ctrl.encId = encId;
            }

			//閉じる
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}

			//削除する
			ctrl.reject = function () {
				skillResource.reject({
					encId: ctrl.encId
				},
				function(data){
                    $modal.open({
                        templateUrl: 'cast_skill_complete_modal',
                        controller: 'CastSkillCompleteModalController as ctrl',
                        size: 'lg',
                        resolve: {
                            text : function() {
                                return angular.copy('削除しました。');
                            }
                        }
					});
                    $modalInstance.dismiss();
				}, function (err) {
                    errorHandler.castUiHandle(err);
					console.log(err);
				});
			};

		}
	]);
})();