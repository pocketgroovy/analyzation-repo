(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('CastDetailController',
        ['$scope', '$modal', '$modalInstance', 'cast', 'castGenre', 'skill', 'skillGenre', 'prefectureValue', 'urlSmallService', 'extendWebsites', 'countryValue',
            function($scope, $modal, $modalInstance, cast, castGenre, skill, skillGenre, prefectureValue, urlSmallService, extendWebsites, countryValue) {

                let ctrl = this;
                ctrl.cast = cast;
                ctrl.skill = skill;
                ctrl.skillGenre = skillGenre;
                ctrl.extendWebsites = extendWebsites;
                ctrl.countryValue = countryValue;
                ctrl.prefectureValue = prefectureValue;

                //clear cache in cloudfront when change image
                if (ctrl.cast.bmsImageHash1 != null) {
                    ctrl.cast.bmsImageHash1 = ctrl.cast.bmsImageHash1 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image2 != null) {
                    ctrl.cast.image2 = ctrl.cast.image2 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image3 != null) {
                    ctrl.cast.image3 = ctrl.cast.image3 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.cast.image4 != null) {
                    ctrl.cast.image4 = ctrl.cast.image4 + "?v=" + Math.floor((Math.random() * 100) + 1);
                }

                /**
                 * お仕事希望ジャンルの表示
                 *
                 * @param castGenreIds
                 */
                ctrl.displayCastGenre = function(castGenreIds) {
                    let genreNames = [];
                    castGenre.forEach(function(genre) {
                        if (castGenreIds.indexOf(genre.id) > -1) {
                            genreNames.push(genre.name);
                        }
                    })
                    return genreNames.join(',');
                }

                /**
                 * お仕事履歴
                 */
                ctrl.showHistory = function() {

                    $modal.open({
                        templateUrl: 'cast_work_history',
                        controller: 'CastHistoryController as ctrl',
                        size: 'max900',
                        resolve: {
                            cast: function () {
                                return ctrl.cast;
                            }
                        }
                    });
                }

                /**
                 * 契約一覧
                 */
                ctrl.showContract = function() {
                    $modal.open({
                        templateUrl: 'cast_contract_list',
                        controller: 'CastContractController as ctrl',
                        size: 'max900',
                        resolve: {
                            cast: function () {
                                return ctrl.cast;
                            }
                        }
                    });
                }

                /**
                 * 編集
                 */
                ctrl.edit = function() {
                    $modal.open({
                        templateUrl: 'cast_edit',
                        controller: 'CastEditController as ctrl',
                        size: 'max900',
                        resolve: {
                            cast : function() {
                                return angular.copy(ctrl.cast);
                            },
                            castGenre : function() {
                                return angular.copy(ctrl.castGenre);
                            },
                            skill : function () {
                                return angular.copy(skill);
                            },
                            skillGenre : function() {
                                return angular.copy(ctrl.skillGenre);
                            },
                            callerScreen : function() {
                                return "castDetail";
                            },
                            extendWebsites : function () {
                                return angular.copy(extendWebsites);
                            }
                        }
                    });
                }

                ctrl.changeUrlImageToIcon = function (url) {
                    return urlSmallService.changeUrlImageToIcon(url);
                }

                /**
                 * close modal.
                 */
                ctrl.dismiss = function() {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();
