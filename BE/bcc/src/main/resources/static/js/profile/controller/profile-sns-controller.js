(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ProfileSnsController', [ '$scope','prefectureValue', 'hasMarriageValue', 'hasChildValue', '$window', '$timeout', 'bootstrapModal', 'castUtilService', 'modelLikeResource', 'errorHandler', '$modal', 'castGenreValue', 'birthplaceValue', '$sce', 'researchResource', 'breakpointValue',
			function($scope, prefectureValue, hasMarriageValue, hasChildValue, $window, $timeout, bootstrapModal, castUtilService, modelLikeResource, errorHandler, $modal, castGenreValue, birthplaceValue, $sce, researchResource, breakpointValue) {
				var ctrl = this;

				ctrl.prefectureValue = prefectureValue;
				ctrl.birthplaceValue = birthplaceValue;
				ctrl.hasMarriageValue = hasMarriageValue;
				ctrl.hasChildValue = hasChildValue;
				ctrl.blacklistFlag = false;

                //シェアリンク用URL生成
                ctrl.href = window.location.href;
                ctrl.shareFacebook = 'https://www.facebook.com/sharer/sharer.php?u=' + ctrl.href;
                ctrl.shareTwitter = 'https://twitter.com/share?url=' + ctrl.href;

                // デバイス判断
                $(window).on('ready load resize', function() {
                    var windowWidth = window.innerWidth;
                    if (windowWidth > breakpointValue.pc) {
                        // PCの処理
                        ctrl.device = 'pc';
                    } else {
                        // SPの処理
                        ctrl.device = 'sp';
                    }

                });

				// initialize
                ctrl.init = function(modelId, isLogin, isLikeModel) {
                    ctrl.modelId = modelId;
                    ctrl.isLogin = isLogin;
                    ctrl.isLikeModel = isLikeModel;
                }

                ctrl.setModel = function(model) {
                    ctrl.model = model;
                }

				// ログインモーダル表示
                ctrl.openLoginModal = function() {
                    $modal.open({
                        templateUrl: 'login_modal',
                        controller: 'ProfileController as ctrl',
                        size: 'lg'
                    });
                }

                // 依頼するボタンクリック
                ctrl.offerClick = function(profileCode, isLogin) {
                    if (isLogin) {
                        $timeout(function() {
                            $window.location.href = '/client/cast-offer?casts=' + profileCode;
                        },500);
                    } else {
                        $timeout(function() {
                            $window.location.pathname = '/client/login-form';
                        },500);
                    }
                }

                // お気に入りボタンクリック
                ctrl.modelLikeClick = function() {
                    if (ctrl.isLogin && ctrl.isLikeModel != null) {
                        var modelIds = [];
                        modelIds.push(ctrl.modelId);

                        // 登録済みなら「削除ステータス送信」、未登録なら「登録ステータス送信」
                        var status = ctrl.isLikeModel ? 0 : 1;

                        ctrl.addModelLike(modelIds, status);
                    } else {
                        $timeout(function() {
                            $window.location.pathname = '/client/login-form';
                        },500);
                    }
                }

                // お気に入りボタン処理
                ctrl.addModelLike = function (modelIds, statusValue) {
                    modelLikeResource.update({
                        modelIds: modelIds,
                        status: statusValue
                    }, function (data) {
                        if (statusValue == 1) {
                            bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
                        } else {
                            bootstrapModal.alert('お気に入りリストから削除しました').result.then(function () {});
                        }
                        ctrl.isLikeModel = data.content[0].status;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }

                // ブラックリストに関する説明モーダル
                ctrl.openBlacklistModal = function(){
                    $modal.open({
                        templateUrl: 'blacklist',
                        controller: 'BlacklistController as ctrl'
                    });
                }

                /**
                 * シェアするボタン
                 */
                ctrl.showShare = function(model) {
                    var model = ctrl.model;
                    $modal.open({
                        templateUrl: 'profile_profile_share_modal',
                        controller: 'ProfileShareController as ctrl',
                        size: 'lg',
                        resolve: {
                            model : function (){
                                return angular.copy(model);
                            }
                        }
                    });
                }

                ctrl.setFacebook = function() {
                    var facebookUrl = "https://www.facebook.com/plugins/like.php?href=https%3A%2F%2Fcloudcasting.jp%2Fprofile%2F" + ctrl.model.profileCode;
                    facebookUrl = facebookUrl + "&width=161&layout=button&action=like&size=small&show_faces=false&share=true&height=46&appId";
                    ctrl.facebookLink = $sce.trustAsResourceUrl(facebookUrl);
                }

                ctrl.contact = function (name, code) {
                    localStorage.setItem('contact_appointment_cast', name + " (" + code + ")");
                    $window.location.pathname = '/contact/';
                }
                
                ctrl.instagramLoaded = false;
                ctrl.twitterLoaded = false;

                ctrl.instagramDaily = null;
                ctrl.instagramWeekly = null;
                ctrl.instagramMonthly = null;

                ctrl.instagramDailyLoaded = false;
                ctrl.instagramWeeklyLoaded = false;
                ctrl.instagramMonthlyLoaded = false;

                ctrl.twitterDaily = null;
                ctrl.twitterWeekly = null;
                ctrl.twitterMonthly = null;

                ctrl.twitterDailyLoaded = false;
                ctrl.twitterWeeklyLoaded = false;
                ctrl.twitterMonthlyLoaded = false;

                /**
                 * グラフ初期化
                 *
                 * @param talentId
                 */
                ctrl.initGraph = function(talentId) {

                    ctrl.talentId = talentId;

                    researchResource.getTwitterDaily({
                        talentId: talentId
                    }, function (data) {

                        ctrl.twitterDailyLoaded = true;
                        ctrl.twitterDaily = data;
                        ctrl.twitterLoaded = true;
                        ctrl.twitterGraph = data;

                        var engagementMax = 15;
                        var engagementStep = 2.5;

                        // 日のグラフのデータセット
                        var twitterChartDay = {
                            labels: data.label,
                            datasets: [
                                {
                                    type: 'line',
                                    label: 'エンゲージメント率',
                                    data: data.engagementList,
                                    borderColor: "#fe6d4b",
                                    backgroundColor: "transparent",
                                    lineTension: 0.01,
                                    yAxisID: "y-axis-1"
                                },
                                {
                                    type: 'bar',
                                    label: 'フォロワー数',
                                    data: data.followerList,
                                    backgroundColor: "#51b8b9",
                                    yAxisID: "y-axis-2"
                                }
                            ]
                        };

                        var twitterChartDayOption = {
                            responsive: true,
                            scales: {
                                yAxes: [{
                                    id: "y-axis-1",   // Y軸のID
                                    type: "linear",   // linear固定
                                    position: "right", // どちら側に表示される軸か？
                                    gridLines: {
                                        display: false
                                    },
                                    ticks: {          // スケール
                                        max: engagementMax,
                                        min: 0,
                                        stepSize: engagementStep
                                    },
                                }, {
                                    id: "y-axis-2",
                                    type: "linear",
                                    position: "left",
                                    ticks: {
                                        max: data.max,
                                        min: 0,
                                        stepSize: data.step
                                    },
                                }],
                            }
                        };


                        //日のグラフ用
                        var ctx = document.getElementById('barchart-twitter-day').getContext('2d');
                        window.twitterBarDay = new Chart(ctx, {
                            type: 'bar',
                            data: twitterChartDay,
                            options: twitterChartDayOption
                        });

                    }, function (err) {
                        console.log(err);
                        errorHandler.handle(err);
                    });

                    // instagram
                    researchResource.getInstagramDaily({
                        talentId: talentId
                    }, function(data) {

                        ctrl.instagramDailyLoaded = true;
                        ctrl.instagramDaily = data;
                        ctrl.instagramLoaded = true;
                        ctrl.instagramGraph = data;

                        var engagementMax = 15;
                        var engagementStep = 2.5;

                        // 日のグラフのデータセット
                        var instagramChartDay = {
                            labels: data.label,
                            datasets: [
                                {
                                    type: 'line',
                                    label: 'エンゲージメント率',
                                    data: data.engagementList,
                                    borderColor: "#fe6d4b",
                                    backgroundColor: "transparent",
                                    lineTension: 0.01,
                                    yAxisID: "y-axis-1"
                                },
                                {
                                    type: 'bar',
                                    label: 'フォロワー数',
                                    data: data.followerList,
                                    backgroundColor: "#51b8b9",
                                    yAxisID: "y-axis-2"
                                }
                            ]
                        };

                        var instagramChartDayOption = {
                            responsive: true,
                            scales: {
                                yAxes: [{
                                    id: "y-axis-1",   // Y軸のID
                                    type: "linear",   // linear固定
                                    position: "right", // どちら側に表示される軸か？
                                    gridLines: {
                                        display: false
                                    },
                                    ticks: {          // スケール
                                        max: engagementMax,
                                        min: 0,
                                        stepSize: engagementStep
                                    },
                                }, {
                                    id: "y-axis-2",
                                    type: "linear",
                                    position: "left",
                                    ticks: {
                                        max: data.max,
                                        min: 0,
                                        stepSize: data.step
                                    },
                                }],
                            }
                        };

                        //日のグラフ用
                        var ctx = document.getElementById('barchart-instagram-day').getContext('2d');
                        window.instagramDay = new Chart(ctx, {
                            type: 'bar',
                            data: instagramChartDay,
                            options: instagramChartDayOption
                        });

                    }, function(err) {

                    });
                }

                /**
                 * インスタグラム用のグラフ読み込み
                 *
                 * @param scale
                 */
                ctrl.loadInstagramGraph = function(scale) {

                    ctrl.instagramLoaded = false;
                    ctrl.instagram.graphTime = scale;
                    var service = 'instagram';

                    if (scale == 1) {
                        if (ctrl.instagramMonthlyLoaded) {
                            ctrl.instagramGraph = ctrl.instagramMonthly;
                            ctrl.drawGraph(service, scale, ctrl.instagramMonthly);
                        } else {
                            researchResource.getInstagramMonthly({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.instagramLoaded = true;
                                ctrl.instagramMonthlyLoaded = ctrl.instagramLoaded;
                                ctrl.instagramGraph = data;
                                ctrl.instagramMonthly = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    } else if (scale == 2) {
                        if (ctrl.instagramWeeklyLoaded) {
                            ctrl.instagramGraph = ctrl.instagramWeekly;
                            ctrl.drawGraph(service, scale, ctrl.instagramWeekly);
                        } else {
                            researchResource.getInstagramWeekly({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.instagramLoaded = true;
                                ctrl.instagramWeeklyLoaded = ctrl.instagramLoaded;
                                ctrl.instagramGraph = data;
                                ctrl.instagramWeekly = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    } else if (scale == 3) {
                        if (ctrl.instagramDailyLoaded) {
                            ctrl.instagramGraph = ctrl.instagramDaily;
                            ctrl.drawGraph(service, scale, ctrl.instagramDaily);
                        } else {
                            researchResource.getInstagramDaily({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.instagramLoaded = true;
                                ctrl.instagramDailyLoaded = ctrl.instagramLoaded
                                ctrl.instagramGraph = data;
                                ctrl.instagramDaily = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    }
                }

                /**
                 * ツイッター用のグラフ読み込み
                 *
                 * @param scale
                 */
                ctrl.loadTwitterGraph = function(scale) {

                    ctrl.twitterLoaded = false;
                    ctrl.twitter.graphTime = scale;
                    var service = 'twitter';

                    if (scale == 1) {
                        if (ctrl.twitterMonthlyLoaded) {
                            ctrl.twitterGraph = ctrl.twitterMonthly;
                            ctrl.drawGraph(service, scale, ctrl.twitterMonthly);
                        } else {
                            researchResource.getTwitterMonthly({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.twitterLoaded = true;
                                ctrl.twitterMonthlyLoaded = ctrl.twitterLoaded;
                                ctrl.twitterGraph = data;
                                ctrl.twitterMonthly = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    } else if (scale == 2) {
                        if (ctrl.twitterWeeklyLoaded) {
                            ctrl.twitterGraph = ctrl.twitterWeekly;
                            ctrl.drawGraph(service, scale, ctrl.twitterWeekly);
                        } else {
                            researchResource.getTwitterWeekly({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.twitterLoaded = true;
                                ctrl.twitterWeeklyLoaded = ctrl.twitterLoaded;
                                ctrl.twitterGraph = data;
                                ctrl.twitterWeekly = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    } else if (scale == 3) {
                        if (ctrl.twitterDailyLoaded) {
                            ctrl.twitterGraph = ctrl.twitterDaily;
                            ctrl.drawGraph(service, scale, ctrl.twitterDaily);
                        } else {
                            researchResource.getTwitterDaily({
                                talentId: ctrl.talentId
                            }, function (data) {
                                ctrl.twitterLoaded = true;
                                ctrl.twitterDailyLoaded = ctrl.twitterLoaded;
                                ctrl.twitterGraph = data;
                                ctrl.twitterDaily = data;
                                ctrl.drawGraph(service, scale, data);
                            }, function (err) {
                                console.log(err);
                                errorHandler.handle(err);
                            });
                        }
                    }
                }

                /**
                 * グラフ描画
                 *
                 * @param service
                 * @param scale
                 * @param data
                 */
                ctrl.drawGraph = function(service, scale, data) {

                    var type = 'day';
                    if (scale == 1) {
                        type = 'month';
                    } else if (scale == 2) {
                        type = 'week';
                    } else if (scale == 3) {
                        type = 'day';
                    }

                    var engagementMax = 15;
                    var engagementStep = 2.5;

                    // グラフのデータセット
                    var chart = {
                        labels: data.label,
                        datasets: [
                            {
                                type: 'line',
                                label: 'エンゲージメント率',
                                data: data.engagementList,
                                borderColor: "#fe6d4b",
                                backgroundColor: "transparent",
                                lineTension: 0.01,
                                yAxisID: "y-axis-1"
                            },
                            {
                                type: 'bar',
                                label: 'フォロワー数',
                                data: data.followerList,
                                backgroundColor: "#51b8b9",
                                yAxisID: "y-axis-2"
                            }
                        ]
                    };

                    var option = {
                        responsive: true,
                        scales: {
                            yAxes: [{
                                id: "y-axis-1",   // Y軸のID
                                type: "linear",   // linear固定
                                position: "right", // どちら側に表示される軸か？
                                gridLines: {
                                    display: false
                                },
                                ticks: {          // スケール
                                    max: engagementMax,
                                    min: 0,
                                    stepSize: engagementStep
                                },
                            }, {
                                id: "y-axis-2",
                                type: "linear",
                                position: "left",
                                ticks: {
                                    max: data.max,
                                    min: 0,
                                    stepSize: data.step
                                },
                            }],
                        }
                    };

                    //日のグラフ用
                    var ctx = document.getElementById('barchart-' + service + '-' + type).getContext('2d');
                    window.graph = new Chart(ctx, {
                        type: 'bar',
                        data: chart,
                        options: option
                    });
                }

			} ])
			.config(function ($sceDelegateProvider) {
				$sceDelegateProvider.resourceUrlWhitelist([
				// youtubeのドメインからの読み込みを許可します。
				// * と ** の違いをしっかりと確認しておいてください。
				'https://www.youtube.com/**']);

			})
})();