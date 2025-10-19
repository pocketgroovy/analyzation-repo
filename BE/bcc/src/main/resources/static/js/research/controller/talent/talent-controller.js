(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('TalentController', ['$scope', '$window', 'researchResource',

		function($scope, $window, researchResource) {
			var ctrl = this;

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

			// 初期化
			ctrl.init = function(talentId) {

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



			// twitterのグラフ取得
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
                    //labels: ['1\u9031','2\u9031','3\u9031','4\u9031','5\u9031'],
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
		}
	])
})();