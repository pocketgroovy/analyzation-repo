(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('OfferEntryCastSelectController',
        ['$scope', '$modal', '$modalInstance', 'jobPrefectureUtil', 'offerType', 'job', 'offerEntryCastSelectResource', 'prefectureValue', 'castRecommendResource', 'urlSmallService', 
            function ($scope, $modal, $modalInstance, jobPrefectureUtil, offerType, job, offerEntryCastSelectResource, prefectureValue, castRecommendResource, urlSmallService) {
                let ctrl = this;
                ctrl.job = job;
                ctrl.nowDate = new Date().getTime();
                ctrl.sortColumn = 'registDate';
                ctrl.isActiveRecommend = true;

                offerEntryCastSelectResource.getListPage({
                    pageNumber: 1,
                    sortColumn: ctrl.sortColumn,
                    jobId: ctrl.job.id,
                    word: null
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    // errorHandler.handle(err);
                });

                ctrl.getListCastRecommend = function(){
                    castRecommendResource.getCastList({
                        jobId: ctrl.job.id,
                    }, function (data) {
                        ctrl.castRecommendDetail = data.cast;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                }

                ctrl.getListCastRecommend();


                ctrl.activeRecommend = function (id){
                    var result =  ctrl.castRecommendDetail.find(e => e.userId === id);
                    if(result){
                        ctrl.isActiveRecommend = false;
                    }else{
                        ctrl.isActiveRecommend = true;
                    }
                    return ctrl.isActiveRecommend;
                }

                // 検索
                ctrl.search = function () {
                    ctrl.page.number = 1;
                    ctrl.getPage();
                };

                // 並び替え
                ctrl.sort = function () {
                    ctrl.page.number = 1;
                    ctrl.getPage();
                };

                /**
                 * ページ切り替え
                */
                ctrl.changePagination = function () {
                    ctrl.getPage();
                }

                ctrl.getPage = function () {
                    offerEntryCastSelectResource.getListPage({
                        pageNumber: ctrl.page.number,
                        sortColumn: ctrl.sortColumn,
                        jobId: ctrl.job.id,
                        word: ctrl.word
                    }, function (data) {
                        ctrl.page = data;
                        ctrl.page.number++;
                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };

                // 稼働都道府県表示
                ctrl.getWorkPrefectures = function (workPrefectureId) {
                    var text = "";
                    if (workPrefectureId) {
                        text = jobPrefectureUtil.getWorkPrefecturesText(workPrefectureId);
                    };
                    return text;
                }

                // オファータイプラベル取得
                ctrl.getOfferTypeLabel = function (type) {
                    return offerType[type];
                }

                /**
                 * 与えられた都道府県IDに沿ったラベルを返却する。
                 *
                 * @param prefectureId
                 * @returns {*}
                 */
                ctrl.getPrefectureLabel = function (prefectureId) {
                    if (prefectureId == 0) {
                        return "-";
                    }
                    return prefectureValue[prefectureId];
                }

                /**
                 * 与えられた日時から年齢を返す。
                 * model.birthdateの値から計算し年齢を返却。
                 *
                 * @param date
                 * @returns {*}
                 */
                ctrl.getAge = function (date) {
                    let age = ctrl.calcAge(date);
                    return (age === null) ? '-' : age;
                }

                ctrl.calcAge = function (date) {

                    if (date) {
                        var birth = new Date(date); // ここに誕生日を書いてください
                        var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
                        var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
                        var d2 = ctrl.paddingZero(birth.getDate(), 2);

                        var today = new Date();
                        var y1 = ctrl.paddingZero(today.getFullYear(), 4);
                        var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
                        var d1 = ctrl.paddingZero(today.getDate(), 2);

                        return Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000);
                    } else {
                        return null
                    }
                }

                ctrl.paddingZero = function (num, digit) {
                    return ('0000' + num).slice(-1 * digit);
                }

                ctrl.entryLabel = function (cast) {
                    if (!cast.entryAbleProfileFlg) {
                        return "プロフィール情報不足"
                    } else {
                        return "エントリー済み"
                    }

                }

                ctrl.entry = function (cast) {
                    let modal = $modal.open({
                        templateUrl: 'modal_entryinput',
                        controller: 'OfferEntryInputController as ctrl',
                        size: 'max900',
                        resolve: {
                            obfuscatedJobId: function () {
                                return angular.copy(ctrl.job.jobToken);
                            },
                            cast: function () {
                                return angular.copy(cast);
                            },
                            offerTypeValue : function () {
                                return angular.copy(offerType);
                            }
                        }
                    });
                    modal.result.then(function () {

                    }, function () {
                        ctrl.getPage();
                    })
                }

                ctrl.suggestion = function (cast) {
                    let modal = $modal.open({
                        templateUrl: 'modal_entrycastsuggestion',
                        controller: 'OfferEntryCastSuggestionController as ctrl',
                        size: 'max900',
                        resolve: {
                            job: function () {
                                return angular.copy(ctrl.job);
                            },
                            cast: function () {
                                return angular.copy(cast);
                            },
                            offerTypeValue: function () {
                                return angular.copy(offerType);
                            },
                            callerScreen: function () {
                                return "entryCastSelect";
                            }
                        }
                    });
                    modal.result.then(function () {
                    }, function () {
                        ctrl.getPage();
                        ctrl.getListCastRecommend();
                    })  ;
                }

                // 提案確認モーダル
                ctrl.suggestionCheck = function (cast) {

                    castRecommendResource.get({jobId: ctrl.job.id, modelId: cast.userId}, function (castData) {
                        ctrl.castData = castData;
                        castRecommendResource.getCast({jobId: ctrl.job.id, modelId: cast.userId}, function (recommendData) {
                            ctrl.recommend = recommendData;
                            let modal = $modal.open({
                                templateUrl: 'modal_entrycastsuggestion_check',
                                controller: 'OfferEntryCastSuggestionCheckController as ctrl',
                                size: 'max900',
                                resolve: {
                                    job: function () {
                                        return angular.copy(ctrl.job);
                                    },
                                    cast: function () {
                                        return angular.copy(cast);
                                    },
                                    offerTypeValue: function () {
                                        return angular.copy(offerType);
                                    },
                                    castRecommend: function () {
                                        return angular.copy(ctrl.recommend);
                                    },
                                    castDetail: function () {
                                        return angular.copy(ctrl.castData);
                                    }
                                }
                            });
                            modal.result.then(function () {
                            }, function () {
                                ctrl.getPage();
                                ctrl.getListCastRecommend();
                            })  ;
                        });
                    });
                }

                ctrl.castEdit = function (userId) {
                    offerEntryCastSelectResource.getCastDetail({
                        id: userId
                    }, function (data) {

                        let modal = $modal.open({
                            templateUrl: 'cast_edit',
                            controller: 'CastEditController as ctrl',
                            size: 'max900',
                            resolve: {
                                cast: function () {
                                    return angular.copy(data.cast);
                                },
                                castGenre: function () {
                                    return angular.copy(data.castGenre);
                                },
                                skill: function () {
                                    return angular.copy(data.skill);
                                },
                                skillGenre: function () {
                                    return angular.copy(data.skillGenre);
                                },
                                callerScreen: function () {
                                    return "entryCastSelect";
                                },
                                extendWebsites : function () {
                                    return angular.copy(data.extendWebsites);
                                }
                            }
                        });
                        modal.result.then(function () {

                        }, function () {
                            ctrl.getPage();
                        })  

                    }, function (err) {
                        // errorHandler.handle(err);
                    });
                };

                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                };

                ctrl.changeUrlImageToIcon = function(url){
                    return urlSmallService.changeUrlImageToIcon(url);
                };

            }
        ]);
})();
