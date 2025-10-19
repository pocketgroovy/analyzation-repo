(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSettingSkillsController',["$scope", "$http", "$window", "$modal", '_', "errorHandler", "skillResource",
		function($scope, $http, $window, $modal, _,  errorHandler, skillResource){
			var ctrl = this;

            ctrl.skill;
            ctrl.skillGenre;
            ctrl.pin = 0;
            ctrl.selectedGenre;

            ctrl.init = function (skill, skillGenre, regPin, auth) {
            	ctrl.skill = skill;
            	ctrl.skillGenre = skillGenre;
            	ctrl.regPin = regPin;
            	ctrl.auth = auth;

                if (ctrl.skill != null) {
                    ctrl.pin = ctrl.skill.pin;
                    ctrl.selectChange(ctrl.skill.skillGenreId);
                }
                ctrl.isNew = (ctrl.skill != null) ? 0 : 1;
            }

            //Pin:TOPに表示する
            ctrl.changePin = function() {
                ctrl.pin = (ctrl.pin==0) ? 1 : 0;
            }

            //書き方参考例
            ctrl.openHowtoWiteModal = function() {
                $modal.open({
                    templateUrl: 'cast_skill_how_to_write_modal',
                    controller: 'CastSkillHowtoWriteModalController as ctrl',
                    size: 'lg'
                });
            }

            //ジャンル
            ctrl.selectChange = function(id) {
                ctrl.selectedGenre = null;
                for(var key in ctrl.skillGenre){
                    if (ctrl.skillGenre[key].id == id) {
                        ctrl.selectedGenre = ctrl.skillGenre[key].name;
                    }
                }
            }

			// 保存
			ctrl.save = function(invalid, form, skill) {
                var pinFlag = 0;
                if (ctrl.regPin==2 && ctrl.pin==1) {
                    if (ctrl.isNew) {
                        pinFlag = 1;
                    }
                    if (!ctrl.isNew && skill.pin == 0) {
                        pinFlag = 1;
                    }
                }

				if (invalid || pinFlag==1) {
					ctrl.openAlertModal(form, pinFlag);
				} else {
                    skill.userId = ctrl.auth.userId;
                    skill.profileCode = ctrl.auth.profileCode;
                    skill.pin = ctrl.pin;

                    if (ctrl.isNew) {
                        skill.encId = "";
                    }

                    skillResource.update(skill,function (data) {
                        ctrl.openModal();
                    }, function (err) {
                        errorHandler.castUiHandle(err);
                        console.log(err);
                    });
				}
			}

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};

			// 入力エラーモーダルを開く
			ctrl.openAlertModal = function (form, pinFlag) {
				$modal.open({
					templateUrl: 'cast_skill_alert_modal',
					controller: 'CastSkillAlertModalController as ctrl',
					size: 'lg',
					resolve: {
						form : function() {
							return {
    							form: form,
    							pinFlag: pinFlag
							}
						}
					}
				});
			};

			// 完了モーダル
			ctrl.openModal = function () {
				$modal.open({
					templateUrl: 'cast_skill_complete_modal',
					controller: 'CastSkillCompleteModalController as ctrl',
					size: 'lg',
                    resolve: {
                        text : function() {
                            return angular.copy('スキル保存しました。');
                        }
                    }
				});
			};

	}]);
})();
