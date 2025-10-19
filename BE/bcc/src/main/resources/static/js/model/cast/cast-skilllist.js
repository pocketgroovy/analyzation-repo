(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSkilllistController',["$scope", "$window", "$modal", "errorHandler",
		function($scope, $window, $modal, errorHandler){
			var ctrl = this;

            ctrl.skill;
            ctrl.skillGenre;

            ctrl.init = function (list, registCnt, skillGenre, auth) {
                ctrl.skill = list;
                ctrl.skillGenre = skillGenre;
                ctrl.registCnt = registCnt;
                ctrl.auth = auth;
            }

            //ジャンル
            ctrl.whichGenreName = function (type) {
                for(var key in ctrl.skillGenre){
                    if (ctrl.skillGenre[key].id == type) {
                        return ctrl.skillGenre[key].name;
                    }
                }
            }

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};

            //編集画面遷移
			ctrl.changeEditPage = function (path, id) {
				$window.location.pathname = path + id;
			};

			//削除確認モーダルを開く
			ctrl.openRejectModal = function (encId) {
				$modal.open({
					templateUrl: 'cast_skill_reject_modal',
					controller: 'CastSkillRejectModalController as ctrl',
					size: 'lg',
                    resolve: {
                        encId : function () {
                            return encId;
                        }
                    }
				});
			};
	}]);
})();
