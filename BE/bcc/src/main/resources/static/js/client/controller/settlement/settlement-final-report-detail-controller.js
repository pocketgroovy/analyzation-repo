(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SettlementFinalReportDetailController',['$modal', '$scope', '$localStorage', '$window', '$timeout', 'settlementStatusValue', 'settlementResource', 'reportResource', 'bootstrapModal', 'errorHandler',
        function($modal, $scope, $localStorage, $window, $timeout, settlementStatusValue, settlementResource, reportResource, bootstrapModal, errorHandler) {
            var ctrl = this;
            ctrl.all = false;
            $scope.$storage = $localStorage;

            //ユーザーidと評価値を格納する
            var obj = {};

            //ローカルストレージをページに反映
            if($scope.$storage.settlementData != null){

            	if($scope.$storage.settlementData.job != null) {
            		ctrl.job = $scope.$storage.settlementData.job;
            		ctrl.settlementData = $scope.$storage.settlementData;
            	} else {
            		ctrl.job = $scope.$storage.settlementData.offer.job;
            		ctrl.settlementData = $scope.$storage.settlementData;
            	}
                $scope.$storage = $localStorage.$default({
                	settlementData: null
                });
            }

            //settlement-list-controllerから受け渡し
            ctrl.settlementStatusValue = settlementStatusValue;

            //ページの表示
            reportResource.getPage({
                jobId: ctrl.settlementData.id,
                number: 0,
                size: 20
            }, function (data) {
              ctrl.page = data;
              ctrl.page.number++;

              //キャストから決済完了報告のあった全件数と、そのうち未参加の件数を保持
              if(ctrl.page.content.length>0) {
	              ctrl.allCount = ctrl.page.content[0].allCount;
	              ctrl.absenceCount = ctrl.page.content[0].absenceCount;
              } else {
            	  ctrl.allCount=0;
            	  ctrl.absenceCount=0;
              }
            }, function (err) {
                errorHandler.handle(err);
            });

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                reportResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    jobId:ctrl.settlementData.id,
                    status:ctrl.status
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;

                    //チェック状態のリセット
                    ctrl.check = false;
                    ctrl.all = false;

                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            //チェックされた項目のidを格納する変数
            ctrl.settlementedCastList =[];

            //チェックボックスをクリックする度、配列へ追加や削除
            ctrl.clickCheckBox = function(report){
            	if(report.model.userId in ctrl.settlementedCastList){
                    //既に存在する時
            		delete ctrl.settlementedCastList[report.model.userId];
                }else{
                    //まだ存在していない時
                	ctrl.settlementedCastList[report.model.userId]=report;
                }
            }

            //一括チェックボタン
            ctrl.allCheckButton = function(){
                //一旦、配列を空にする
                ctrl.settlementedCastList = [];
                for(var i=0 ; i < ctrl.page.content.length; i++){
                	ctrl.settlementedCastList[ctrl.page.content[i].model.userId]=ctrl.page.content[i];
                };
            };

            //一括評価値の管理
            ctrl.CollectiveEvaluationDegree = null;

            //ページ内での、評価値一括変更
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

                        bootstrapModal.alert("評価の値を一括変更しました");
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
            ctrl.savaData = function(){
                //送信用modelIdリスト
                ctrl.ModelIdList = [];
                //送信用statusリスト
                ctrl.statusList = [];
                //送信用evaluationリスト
                ctrl.evaluationList = [];
                for(var i=0 ; i < ctrl.page.content.length; i++){
                	if(typeof ctrl.page.content[i].updateflag !== 'undefined' &&
                			ctrl.page.content[i].updateflag==1 && ctrl.page.content[i].isNonReport) {
                		ctrl.page.content[i].updateflag=0;
                        //modelIdを変数に入れる
                        ctrl.ModelIdList.push(ctrl.page.content[i].model.userId);
                        //全evaluationを格納
                        if(ctrl.page.content[i].evaluation===null) {
                        	ctrl.evaluationList.push(0);
                        } else {
                        	ctrl.evaluationList.push(ctrl.page.content[i].evaluation);
                        }
                        //statusが2なら2をpush。それ以外なら1をpush
                        if(ctrl.page.content[i].status == 2){
                            ctrl.statusList.push(2);
                        }else{
                            ctrl.statusList.push(1);
                        };
                	}
                };


                if(ctrl.ModelIdList.length>0) {
	                //データを送る modelIdはモデル全員、evaluationは各評価、statusは各モデルの参加/不参加
	                reportResource.post({jobId: ctrl.job.id, modelId: ctrl.ModelIdList, evaluation:ctrl.evaluationList, status: ctrl.statusList, orderId: ctrl.settlementData.id}, function (data) {
	                	bootstrapModal.alert("評価を保存しました").result.then(function() {
	                		$window.location.reload();
	                	});
	                } , function (err) {
	                    errorHandler.handle(err);
	                });
                };
            };

            // キャストフィルタ
            ctrl.castFilter = function (status) {
				ctrl.page.number = 1;
				ctrl.status=status;
				ctrl.load();
            }

			// 案件詳細モーダル
			ctrl.openJobDetail = function (job) {
					$modal.open({
							templateUrl: 'settlement_job_detail_modal',
							controller: 'SettlementJobDetailController as ctrl',
							size: 'lg',
							resolve: {
									job : function () {
									return angular.copy(job);
									}
							}
					});
			}

			// オファー詳細モーダル
			ctrl.openOfferDetail = function (offer) {
					$modal.open({
							templateUrl: 'settlement_offer_detail_modal',
							controller: 'SettlementOfferDetailController as ctrl',
							size: 'lg',
							resolve: {
									offer : function () {
											return angular.copy(offer);
									}
							}
					});
			}

            // キャスト評価モーダル
            ctrl.openSettlementEvaluation = function (modelId) {
                var reportValue;
                reportResource.getResource({
                    modelId: modelId,
                    jobId: ctrl.job.id
                }, function (data) {
                    reportValue = data;
                    $modal.open({
                        templateUrl: 'settlement_evaluation_detail_modal',
                        controller: 'SettlementEvaluationDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function () {
                                return angular.copy(ctrl.job);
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
    	}
    ]);
})();
