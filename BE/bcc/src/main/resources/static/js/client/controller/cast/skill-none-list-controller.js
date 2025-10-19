(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('SkillNoneListController', ['errorHandler', 'modelSearchResource', 'prefectureValue', 'evaluationValue', 'AppointmentNumberValue', '$window', '$rootScope', 'googleConversionConfig','modelLikeResource', 'bootstrapModal', '$timeout', 'breakpointValue', 'castGenreValue',
		function(errorHandler, modelSearchResource, prefectureValue, evaluationValue, AppointmentNumberValue, $window, $rootScope, googleConversionConfig, modelLikeResource, bootstrapModal, $timeout, breakpointValue, castGenreValue) {

			var ctrl = this;

            /**
			 * 初期化
             * @param page
             * @param selectedGenre
             * @param word
             */
			ctrl.init = function(selectedGenre, freeword) {
				ctrl.selectedGenre = selectedGenre;
				ctrl.freeword = freeword;

				// デバイス判断
                var windowWidth = window.innerWidth;
                ctrl.device = (windowWidth > breakpointValue.pc) ? 'pc' : 'sp';

                if (ctrl.device == 'sp') {
                    ctrl.listForm = 1;
                }
			}

            /**
             * 動的デバイス判断
             */
            $(window).on('load resize', function() {
                var windowWidth = window.innerWidth;
                if (windowWidth > breakpointValue.pc) {
                    // PCの処理
                    ctrl.device = 'pc';
                } else {
                    // SPの処理
                    ctrl.device = 'sp';
                    ctrl.listForm = 1;
                }
            });

            /**
             * フリーワードによるスキル検索
             * @param word
             */
            ctrl.searchByWord = function(word) {
                if (word === undefined) { word = ''; }
                ctrl.freeword = word;
                $window.location.href = '/client/cast/skill_list?word=' + ctrl.freeword;
            }

            /**
			 * ページング
             * @param page
             * @param size
             */
            ctrl.search = function() {

            	// wordが入っていた場合は、優先的にword
				if (ctrl.freeword) {
                    var path = '/client/cast/skill_list';
                    path += '?word=' + ctrl.freeword;
                    path += '&p=' + ctrl.page.number;
                    path += '&s=' + ctrl.page.size;
                    $window.location.href = path;
				} else if (ctrl.selectedGenre) {
					var path = '/client/cast/skill_list_by_genre_id';
					path += '?genreId=' + ctrl.selectedGenre;
					path += '&p=' + ctrl.page.number;
					path += '&s=' + ctrl.page.size;
					$window.location.href = path;
				}

			}
		}
	]);
})();
