(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.controller('IndexController',
        ['$scope', '$modal', '$q', 'bootstrapModal', 'summaryResource',
            function($scope, $modal, $q, bootstrapModal, summaryResource) {

                const CAST_CHART_ID = 'castChart';
                const CAST_CLIENT_ID = 'clientChart';

                let ctrl = this;
                ctrl.userId;

                ctrl.castSummaryTypes = {
                    1: '新規登録数',
                    2: 'エントリー回数',
                    3: '決済された案件数(決済完了)',
                    4: '稼働予定の人数'
                };
                ctrl.castSummaryType = '1'; // default

                ctrl.clientTargetTypes = {
                    1: '新規登録数',
                    5: '募集オファー登録件数',
                    6: '指名オファー登録件数',
                    7: '決済した人数',
                    4: '稼働予定の人数'
                };
                ctrl.clientTargetType = '1'; // default



                /**
                 * イニシャライズ
                 *
                 * @param urlToRegisterCast
                 * @param urlToRegisterClient
                 * @param summaryDate
                 * @param userId
                 */
                ctrl.init = function(urlToRegisterCast, urlToRegisterClient, summaryDate, userId, summaryYear) {
                    ctrl.urlToRegisterCast = urlToRegisterCast;
                    ctrl.urlToRegisterClient = urlToRegisterClient;
                    ctrl.summaryDate = summaryDate;
                    ctrl.summaryYear = summaryYear;
                    ctrl.castSummaryDate = summaryDate[0];
                    ctrl.castSummaryYear = summaryYear[0];
                    ctrl.clientSummaryDate = summaryDate[0];
                    ctrl.clientSummaryYear = summaryYear[0];
                    ctrl.userId = userId;

                    // chart year
                    ctrl.year  = (new Date()).getFullYear();

                    // cast chart
                    ctrl.drawChart(ctrl.userId, 1, parseInt(ctrl.castSummaryType, 10), ctrl.castSummaryYear, CAST_CHART_ID, ctrl.castSummaryTypes[ctrl.castSummaryType]);

                    // client chart
                    ctrl.drawChart(ctrl.userId, 2, parseInt(ctrl.clientTargetType, 10), ctrl.clientSummaryYear, CAST_CLIENT_ID, ctrl.clientTargetTypes[ctrl.clientTargetType]);
                }

                /**
                 * キャストチャートの書き換え
                 */
                ctrl.changeCastChart = function() {
                    ctrl.drawChart(ctrl.userId, 1, parseInt(ctrl.castSummaryType, 10), ctrl.castSummaryYear, CAST_CHART_ID, ctrl.castSummaryTypes[ctrl.castSummaryType]);
                }

                /**
                 * クライアントチャートの書き換え
                 */
                ctrl.changeClientChart = function() {
                    ctrl.drawChart(ctrl.userId, 2, parseInt(ctrl.clientTargetType, 10), ctrl.clientSummaryYear, CAST_CLIENT_ID, ctrl.clientTargetTypes[ctrl.clientTargetType]);
                }

                /**
                 * キャスト用のチャートデータをサーバーから取得
                 *
                 * @param userId
                 * @param typeId
                 * @param targetId
                 * @param year
                 * @param chartId
                 * @param label
                 */
                ctrl.drawChart = function(userId, typeId, targetId, year, chartId, label) {

                    // request for chart
                    summaryResource.chartYear({userId: userId, typeId: typeId, targetId: targetId, year: year}, function(res) {
                        let data = [];
                        let max = 0;
                        for (let i = 0; i < 12; i++) {
                            data.push(0);
                        }

                        if (res.length > 0) {
                            for (let i = 0; i < res.length; i++) {
                                let currentMonth = new Date(res[i].date).getMonth();
                                data[currentMonth] = res[i].count;
                                if (max < res[i].count) {
                                    max = res[i].count;
                                }
                            }
                        }
                        // draw chart
                        ctrl.draw(chartId, label, data, max);
                    }, function(err) {

                    });
                }


                /**
                 * チャート描画
                 *
                 * @param id
                 * @param label
                 * @param data
                 * @param max
                 */
                ctrl.draw = function(id, label, data, max) {

                    // maxからメモリを算出
                    let yMax = 50;
                    switch(true){
                        case (max <= 50):
                            yMax = 50;
                            break;
                        case (50 < max) && (max < 100):
                            yMax = 100;
                            break;
                        case (100 <= max) && (max < 500):
                            yMax = 500;
                            break;
                        case (500 <= max) && (max < 1000):
                            yMax = 1000;
                            break;
                        case (1000 <= max):
                            yMax = 5000;
                            break;
                    }
                    let step = Math.floor(yMax / 10) <= 0 ? 1 : Math.floor(yMax / 10) ;
                    
                    // キャンバス取得
                    let ctx = ctrl.getCanvas(id);
                    if(ctx == null) return;

                    let chart = new Chart(ctx, {
                        type: 'bar',
                        data: {
                            labels: ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'],
                            datasets: [
                                {
                                    label: label,
                                    data: data,
                                    backgroundColor: "rgba(74,191,230,0.8)"
                                }
                            ]
                        },
                        options: {
                            title: {
                                display: false
                                // text: '新規登録数'
                            },
                            scales: {
                                yAxes: [{
                                    ticks: {
                                        //suggestedMax: 100,
                                        suggestedMax: yMax,
                                        suggestedMin: 0,
                                        stepSize: step,
                                        callback: function(value, index, values){
                                            /*
                                            console.log(value);
                                            console.log(index);
                                            console.log(values);
                                             */
                                            return value;
                                        }
                                    }
                                }]
                            },
                        }
                    });
                }

                /**
                 * キャンバス取得
                 *
                 * @param id
                 */
                ctrl.getCanvas = function(id) {
                    if(document.getElementById(id)){
                        // キャンバス削除
                        let ctx = document.getElementById(id);
                        let ctxParent = ctx.parentNode;
                        ctx.remove();
                        // キャンバス再作成
                        var canvas = document.createElement("canvas");
                        canvas.id = id;
                        ctxParent.insertBefore(canvas,ctxParent.firstChild);
                        return document.getElementById(id);
                    }else{
                        return null;
                    }
                }

                ctrl.getCastSummary = function() {
                    summaryResource.cast({showDate: ctrl.castSummaryDate}, function(data) {
                        ctrl.castSummary = data;
                        console.log(data);
                    }, function(err) {

                    });
                }

                ctrl.getClientSummary = function() {
                    summaryResource.client({showDate: ctrl.clientSummaryDate}, function(data) {
                        ctrl.clientSummary = data;
                    }, function(err) {

                    });
                }

                ctrl.openModal = function() {
                    $modal.open({
                        templateUrl: 'tag_edit',
                        controller: 'IndexController as ctrl',
                        size: 'lg'
                    });
                }

                /**
                 * キャスト登録用のQR表示
                 */
                ctrl.openCastQrModal = function() {
                    let title = "キャスト登録専用URL";
                    let qrCode = "<qr type-number=\"8\" correction-level=\"'M'\" size=\"200\" text=\"'" + ctrl.urlToRegisterCast + "'\" image=\"true\"></qr>";
                    bootstrapModal.qrCode(qrCode, title).result.then(function() {});
                }

                /**
                 * クライアント登録用のQR表示
                 */
                ctrl.openClientQrModal = function() {
                    let title = "クライアント登録専用URL";
                    let qrCode = "<qr type-number=\"8\" correction-level=\"'M'\" size=\"200\" text=\"'" + ctrl.urlToRegisterClient + "'\" image=\"true\"></qr>";
                    bootstrapModal.qrCode(qrCode, title).result.then(function() {});
                }

            }
        ]);
})();
