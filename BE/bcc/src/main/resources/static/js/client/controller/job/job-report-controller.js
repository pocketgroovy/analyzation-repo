(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobReportController',['$modal', '$scope', '$window', '$timeout', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'settlementStatusValue', 'settlementResource', 'reportResource', 'bootstrapModal', 'errorHandler', 'urlSmallService',
        function($modal, $scope, $window, $timeout, jobStatusDisplayValue, jobStatusGuideTextValue, settlementStatusValue, settlementResource, reportResource, bootstrapModal, errorHandler ,urlSmallService) {
            var ctrl = this;
            ctrl.all = false;
            ctrl.filterMode = 0;

            //【UIリニューアル】URLから選択中のタブを取得
            ctrl.tabCode = location.search.substring(5);

            //ユーザーidと評価値を格納する
            var obj = {};

            //【UIリニューアル】案件ステータス表示
            ctrl.addJobStatusText = function(job) {
                var statusArea = document.getElementById('jobStatus');
                var statusElem = angular.element(statusArea);

                if (job.jobType == 0) {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-head-project__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
                        // 取下げ / 否認
                        statusElem.attr('class', 'offer-head-project__status--gray');
                    } else {
                        // 進行中の募集
                        statusElem.attr('class', 'offer-head-project__status--green');
                    }
                } else {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-head-project__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 13 || job.jobStatusCode == 14 || job.jobStatusCode == 11) {
                        // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
                        statusElem.attr('class', 'offer-head-project__status--gray');
                    } else {
                        // 進行中の指名
                        statusElem.attr('class', 'offer-head-project__status--orange');
                    }
                }
                return jobStatusDisplayValue[job.jobStatusCode];
            }

            //【UIリニューアル】ガイドテキスト表示
            ctrl.addJobGuideText = function(job) {
                var guideText = jobStatusGuideTextValue[job.jobStatusCode];
                if (guideText.length > 0) {
                    ctrl.job.guideText = guideText;
                }
            }

            var now = new Date();
            //【UIリニューアル】ステータスバー表示
            ctrl.setStatusBarImg = function(job) {
                // 下書き / 事務局取下げ / 事務局否認 / 完了 / 不成立（キャスト） / 不成立（回答期限）
                if (job.jobStatusCode == 1 || job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11 || job.jobStatusCode == 13 || job.jobStatusCode == 14) {
                    return "status copy 10.png";
                } else {
                    if (job.jobType == 0) {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 8.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 6.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 4.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 2.png";
                        }
                    } else {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 17.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 15.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 13.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 11.png";
                        }
                    }
                }
            }
            
            
            
            //【UIリニューアル】チェックされた項目のidを格納する変数
            ctrl.settlementedCastList =[];

            //【UIリニューアル】チェックボックスをクリックする度、配列へ追加や削除
            ctrl.clickCheckBox = function(report){
                if(report.model.userId in ctrl.settlementedCastList){
                    //既に存在する時
                    delete ctrl.settlementedCastList[report.model.userId];
                }else{
                    //まだ存在していない時
                    ctrl.settlementedCastList[report.model.userId]=report;
                }
            }

            //【UIリニューアル】一括チェックボタン
            ctrl.allCheckButton = function(reportList){
                //一旦、配列を空にする
                ctrl.settlementedCastList = [];
                //check=trueの場合は、未評価のキャストをリストに格納
                ctrl.all = !ctrl.all;
                if (ctrl.all) {
                    for(var i = 0 ; i < reportList.length; i++){
                        if (reportList[i].isNonReport) {
                            ctrl.settlementedCastList[reportList[i].model.userId] = reportList[i];
                        }
                    }
                }
            };

            //【UIリニューアル】一括評価値の管理
            ctrl.CollectiveEvaluationDegree = null;

            //【UIリニューアル】ページ内での、評価値一括変更
            ctrl.sendToevaluation = function(){
                // //モデルのチェックボックスに、1つでもチェックがあるか確認
                if(ctrl.settlementedCastList.length > 0){

                    //評価の★が入力されているかを確認
                    if(ctrl.CollectiveEvaluationDegree !== null){
                            //モデルの評価値を変更する
                            Object.keys(ctrl.starNumber).forEach(function(key) {

                                if(key in ctrl.settlementedCastList){
                                    //一致があった場合、評価値を一括の値に変更
                                    this[key] = ctrl.CollectiveEvaluationDegree;
                                    ctrl.settlementedCastList[key].evaluation=ctrl.CollectiveEvaluationDegree;
                                    ctrl.settlementedCastList[key].updateflag=1;
                                    //チェックを外す
                                    ctrl.check = false;
                                };
                        }, ctrl.starNumber);

                        //変更後、全チェックボックスのチェックを外し、配列も空にする
                        //全チェックボタン
                        ctrl.all = false;

                        //配列を空に
                        ctrl.settlementedCastList = [];

                        bootstrapModal.alert("評価の値を一括変更しました。<br />「評価を確定する」ボタンから評価を確定・完了してください。");
                    }else{
                        bootstrapModal.alert("一括評価の値を指定してください");
                    };
                }else{
                    bootstrapModal.alert("チェックを入れてください");
                };
            };

            //クリックしたユーザーIdと評価の取得(『保存する』の際にサーバーへ送信予定)
            ctrl.setStarNumber = function(report){
                report.updateflag=1;
                report.evaluation=ctrl.starNumber[report.model.userId];
            };

            //参加・不参加のチェック。チェックなし：参加、チェックあり：不参加 にする。1:参加、2:不参加
            ctrl.participation = function(report){
                report.updateflag=1;
                report.status= report.status == 2 ? 1 : 2;
                if(report.status==2) {
                    report.evaluation=0;
                    ctrl.starNumber[report.model.userId]=0;
                } else {
                    report.evaluation=3;
                    ctrl.starNumber[report.model.userId]=3;
                }
            };

            //保存ボタンによるサーバーへの送信
            ctrl.savaData = function(job, reportList){
                //送信用modelIdリスト
                ctrl.ModelIdList = [];
                //送信用statusリスト
                ctrl.statusList = [];
                //送信用evaluationリスト
                ctrl.evaluationList = [];
                for(var i=0 ; i < reportList.length; i++){
                    if(typeof reportList[i].updateflag !== 'undefined' &&
                            reportList[i].updateflag==1 && reportList[i].isNonReport) {
                        reportList[i].updateflag=0;
                        //modelIdを変数に入れる
                        ctrl.ModelIdList.push(reportList[i].model.userId);
                        //全evaluationを格納
                        if(reportList[i].evaluation===null) {
                            ctrl.evaluationList.push(0);
                        } else {
                            ctrl.evaluationList.push(reportList[i].evaluation);
                        }
                        //statusが2なら2をpush。それ以外なら1をpush
                        if(reportList[i].status == 2){
                            ctrl.statusList.push(2);
                        }else{
                            ctrl.statusList.push(1);
                        };
                    }
                };

                if(ctrl.ModelIdList.length>0) {
                    //データを送る modelIdはモデル全員、evaluationは各評価、statusは各モデルの参加/不参加
                    reportResource.post({jobId: job.id, modelId: ctrl.ModelIdList, evaluation:ctrl.evaluationList, status: ctrl.statusList, orderId: 0}, function (data) {
                        bootstrapModal.alert("評価を保存しました").result.then(function() {
                            $window.location.reload();
                        });
                    } , function (err) {
                        errorHandler.handle(err);
                    });
                };
            };

            // リスト絞り込み
            ctrl.load = function (jobId) {
                reportResource.getList({
                    jobId:jobId,
                    status:ctrl.status
                }, function (data) {
                    ctrl.reportList = data;
                    //チェック状態のリセット
                    ctrl.check = false;
                    ctrl.all = false;
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // キャストフィルタ
            ctrl.castFilter = function (jobId, status) {
                ctrl.filterMode = status;
                ctrl.status = status;
                ctrl.load(jobId);
            }

            // キャスト評価モーダル
            ctrl.openReportModal = function (job, modelId) {
                var reportValue;
                reportResource.getResource({
                    modelId: modelId,
                    jobId: ctrl.job.id
                }, function (data) {
                    reportValue = data;
                    $modal.open({
                        templateUrl: 'job_report_modal',
                        controller: 'JobReportReviewController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function () {
                                return angular.copy(job);
                            },
                            report: function(){
                                return angular.copy(reportValue);
                            }
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }
        }
    ]);
})();
